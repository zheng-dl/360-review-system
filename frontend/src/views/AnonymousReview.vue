<template>
  <div class="anonymous-review">
    <!-- 加载中 -->
    <el-card v-if="loading" class="review-card">
      <div class="loading-container">
        <el-icon class="is-loading" :size="48"><Loading /></el-icon>
        <p>正在加载评估表单...</p>
      </div>
    </el-card>

    <!-- 提交成功 - 感谢页面 -->
    <el-card v-else-if="submitted" class="review-card success-card">
      <div class="result-container">
        <el-icon class="success-icon" :size="80"><CircleCheckFilled /></el-icon>
        <h1>感谢您的评价！</h1>
        <p class="success-message">您的反馈对我们非常重要，感谢您抽出宝贵时间参与360度评估。</p>
        <p class="success-sub">您的评价已成功提交，所有反馈将完全匿名处理。</p>
        <div class="close-hint">
          <el-icon><InfoFilled /></el-icon>
          <span>您可以安全地关闭此页面</span>
        </div>
      </div>
    </el-card>

    <!-- 令牌已使用或无效 -->
    <el-card v-else-if="tokenError" class="review-card error-card">
      <div class="result-container">
        <el-icon class="warning-icon" :size="80"><WarningFilled /></el-icon>
        <h1>{{ tokenError.title }}</h1>
        <p class="error-message">{{ tokenError.message }}</p>
        <div class="close-hint">
          <el-icon><InfoFilled /></el-icon>
          <span>如有疑问，请联系管理员</span>
        </div>
      </div>
    </el-card>

    <!-- 评估表单 -->
    <el-card v-else-if="questionnaire" class="review-card">
      <template #header>
        <h2>{{ questionnaire?.name }}</h2>
        <p>{{ questionnaire?.description }}</p>
      </template>
      
      <el-form :model="answers" ref="formRef">
        <div v-for="question in questionnaire.questions" :key="question.id" class="question-item">
          <div class="question-text">
            {{ question.orderNum }}. {{ question.text }}
            <span v-if="question.required" class="required">*</span>
          </div>
          
          <!-- 评分题 -->
          <el-form-item v-if="question.type === 'RATING'" :prop="question.id">
            <el-rate
              v-model="answers[question.id].scoreValue"
              :max="question.maxScore"
              show-score
            />
            <span class="score-range">
              ({{ question.minScore }} - {{ question.maxScore }}分)
            </span>
          </el-form-item>
          
          <!-- 文本题 -->
          <el-form-item v-else-if="question.type === 'TEXT'" :prop="question.id">
            <el-input
              v-model="answers[question.id].textValue"
              type="textarea"
              :rows="4"
              placeholder="请输入您的回答"
            />
          </el-form-item>
          
          <!-- 多选题 -->
          <el-form-item v-else-if="question.type === 'MULTIPLE_CHOICE'" :prop="question.id">
            <el-checkbox-group v-model="answers[question.id].multipleChoiceValues">
              <el-checkbox 
                v-for="(option, index) in question.options" 
                :key="index" 
                :label="option"
              >
                {{ option }}
              </el-checkbox>
            </el-checkbox-group>
          </el-form-item>
        </div>
      </el-form>
      
      <div class="submit-section">
        <el-button type="primary" size="large" @click="handleSubmit" :loading="submitting">
          提交评估
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Loading, CircleCheckFilled, WarningFilled, InfoFilled } from '@element-plus/icons-vue'
import { reviewApi } from '../api/review'
import type { Questionnaire, AnswerRequest } from '../types'

const route = useRoute()
const token = route.params.token as string

const loading = ref(false)
const submitting = ref(false)
const submitted = ref(false)
const questionnaire = ref<Questionnaire | null>(null)
const answers = reactive<Record<string, AnswerRequest>>({})
const tokenError = ref<{ title: string; message: string } | null>(null)

const loadQuestionnaire = async () => {
  loading.value = true
  try {
    questionnaire.value = await reviewApi.getReviewForm(token)
    
    // 初始化答案对象
    questionnaire.value.questions.forEach(q => {
      answers[q.id] = {
        questionId: q.id,
        textValue: '',
        scoreValue: undefined,
        multipleChoiceValues: []
      }
    })
  } catch (error: any) {
    // 根据错误类型显示不同的提示
    const errorData = error.response?.data
    const errorCode = errorData?.errorCode || ''
    const errorMessage = errorData?.message || ''
    
    if (errorCode === 'BUSINESS_003' || errorMessage.includes('already')) {
      tokenError.value = {
        title: '评估已完成',
        message: '您已经提交过此次评估，每个评估链接只能使用一次。'
      }
    } else if (errorCode === 'AUTH_002' || errorMessage.includes('expired') || errorMessage.includes('invalid')) {
      tokenError.value = {
        title: '链接已失效',
        message: '此评估链接已过期或无效，请联系管理员获取新的评估链接。'
      }
    } else {
      tokenError.value = {
        title: '无法加载评估',
        message: errorMessage || '无法加载评估表单，请稍后重试或联系管理员。'
      }
    }
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  if (!questionnaire.value) return
  
  // 验证必填项
  const requiredQuestions = questionnaire.value.questions.filter(q => q.required)
  for (const q of requiredQuestions) {
    const answer = answers[q.id]
    if (q.type === 'RATING' && !answer.scoreValue) {
      ElMessage.warning(`请完成必填题：${q.text}`)
      return
    }
    if (q.type === 'TEXT' && !answer.textValue) {
      ElMessage.warning(`请完成必填题：${q.text}`)
      return
    }
    if (q.type === 'MULTIPLE_CHOICE' && (!answer.multipleChoiceValues || answer.multipleChoiceValues.length === 0)) {
      ElMessage.warning(`请完成必填题：${q.text}`)
      return
    }
  }
  
  submitting.value = true
  try {
    const answerList = Object.values(answers).filter(a => 
      a.scoreValue !== undefined || a.textValue || (a.multipleChoiceValues && a.multipleChoiceValues.length > 0)
    )
    
    await reviewApi.submitReview(token, { answers: answerList })
    
    // 显示感谢页面
    submitted.value = true
    questionnaire.value = null
  } catch (error) {
    console.error('Submit failed:', error)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadQuestionnaire()
})
</script>

<style scoped>
.anonymous-review {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.review-card {
  max-width: 800px;
  width: 100%;
}

.review-card :deep(.el-card__header) {
  background-color: #f5f7fa;
}

.review-card h2 {
  margin: 0 0 10px 0;
  color: #303133;
}

.review-card p {
  margin: 0;
  color: #606266;
}

/* 加载状态 */
.loading-container {
  text-align: center;
  padding: 60px 20px;
}

.loading-container p {
  margin-top: 20px;
  font-size: 16px;
  color: #909399;
}

/* 结果页面（成功/错误）*/
.result-container {
  text-align: center;
  padding: 60px 40px;
}

.result-container h1 {
  margin: 24px 0 16px;
  font-size: 28px;
  font-weight: 600;
}

.success-card .result-container h1 {
  color: #67c23a;
}

.error-card .result-container h1 {
  color: #e6a23c;
}

.success-icon {
  color: #67c23a;
}

.warning-icon {
  color: #e6a23c;
}

.success-message,
.error-message {
  font-size: 16px;
  color: #606266;
  margin-bottom: 8px;
}

.success-sub {
  font-size: 14px;
  color: #909399;
}

.close-hint {
  margin-top: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #909399;
  font-size: 14px;
}

/* 问题样式 */
.question-item {
  margin-bottom: 30px;
  padding: 20px;
  background-color: #f9f9f9;
  border-radius: 4px;
}

.question-text {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 15px;
  color: #303133;
}

.required {
  color: #f56c6c;
  margin-left: 4px;
}

.score-range {
  margin-left: 10px;
  color: #909399;
  font-size: 14px;
}

.submit-section {
  text-align: center;
  margin-top: 30px;
}
</style>

