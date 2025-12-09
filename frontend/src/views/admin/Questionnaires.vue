<template>
  <div class="questionnaires-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>问卷管理</span>
          <el-button type="primary" @click="openCreateDialog">创建问卷</el-button>
        </div>
      </template>
      
      <el-table :data="questionnaires" v-loading="loading">
        <el-table-column prop="name" label="问卷名称" />
        <el-table-column prop="description" label="描述" />
        <el-table-column label="问题数量">
          <template #default="{ row }">
            {{ row.questions?.length || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300">
          <template #default="{ row }">
            <el-button size="small" @click="viewQuestions(row)">
              查看问题
            </el-button>
            <el-button size="small" type="primary" @click="openAddQuestionDialog(row)">
              添加问题
            </el-button>
            <el-button size="small" type="danger" @click="deleteQuestionnaire(row.id)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 创建问卷对话框 -->
    <el-dialog v-model="showDialog" title="创建问卷" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="问卷名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="handleCreate">创建</el-button>
      </template>
    </el-dialog>
    
    <!-- 添加问题对话框 -->
    <el-dialog v-model="showQuestionDialog" title="添加问题" width="600px">
      <el-form :model="questionForm" label-width="120px">
        <el-form-item label="问题文本">
          <el-input v-model="questionForm.text" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="问题类型">
          <el-select v-model="questionForm.type" @change="handleTypeChange">
            <el-option label="评分题" value="RATING" />
            <el-option label="文本题" value="TEXT" />
            <el-option label="多选题" value="MULTIPLE_CHOICE" />
          </el-select>
        </el-form-item>
        <el-form-item label="评估维度">
          <el-input v-model="questionForm.dimension" placeholder="例如：沟通能力、领导力" />
        </el-form-item>
        <el-form-item label="是否必填">
          <el-switch v-model="questionForm.required" />
        </el-form-item>
        
        <!-- 评分题特有字段 -->
        <template v-if="questionForm.type === 'RATING'">
          <el-form-item label="最小分数">
            <el-input-number v-model="questionForm.minScore" :min="0" :max="10" />
          </el-form-item>
          <el-form-item label="最大分数">
            <el-input-number v-model="questionForm.maxScore" :min="1" :max="10" />
          </el-form-item>
        </template>
        
        <!-- 多选题特有字段 -->
        <template v-if="questionForm.type === 'MULTIPLE_CHOICE'">
          <el-form-item label="选项">
            <div v-for="(option, index) in questionForm.options" :key="index" style="margin-bottom: 10px;">
              <el-input v-model="questionForm.options[index]" style="width: 80%;">
                <template #append>
                  <el-button @click="removeOption(index)" :disabled="questionForm.options.length <= 1">
                    删除
                  </el-button>
                </template>
              </el-input>
            </div>
            <el-button @click="addOption" size="small">添加选项</el-button>
          </el-form-item>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="showQuestionDialog = false">取消</el-button>
        <el-button type="primary" @click="handleAddQuestion">添加</el-button>
      </template>
    </el-dialog>
    
    <!-- 查看问题列表对话框 -->
    <el-dialog v-model="showQuestionsListDialog" title="问题列表" width="1000px">
      <el-table :data="currentQuestions" v-loading="questionsLoading">
        <el-table-column prop="text" label="问题文本" min-width="250" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="90">
          <template #default="{ row }">
            {{ getQuestionTypeText(row.type) }}
          </template>
        </el-table-column>
        <el-table-column prop="dimension" label="维度" width="110" show-overflow-tooltip />
        <el-table-column label="评分范围" width="90">
          <template #default="{ row }">
            <span v-if="row.type === 'RATING'">
              {{ row.minScore }} - {{ row.maxScore }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="required" label="必填" width="70">
          <template #default="{ row }">
            <el-tag :type="row.required ? 'success' : 'info'" size="small">
              {{ row.required ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEditQuestionDialog(row)">
              编辑
            </el-button>
            <el-button size="small" type="danger" @click="deleteQuestion(row.id)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
    
    <!-- 编辑问题对话框 -->
    <el-dialog v-model="showEditQuestionDialog" title="编辑问题" width="600px">
      <el-form :model="editQuestionForm" label-width="120px">
        <el-form-item label="问题文本">
          <el-input v-model="editQuestionForm.text" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="问题类型">
          <el-select v-model="editQuestionForm.type" disabled>
            <el-option label="评分题" value="RATING" />
            <el-option label="文本题" value="TEXT" />
            <el-option label="多选题" value="MULTIPLE_CHOICE" />
          </el-select>
        </el-form-item>
        <el-form-item label="评估维度">
          <el-input v-model="editQuestionForm.dimension" />
        </el-form-item>
        <el-form-item label="是否必填">
          <el-switch v-model="editQuestionForm.required" />
        </el-form-item>
        
        <!-- 评分题特有字段 -->
        <template v-if="editQuestionForm.type === 'RATING'">
          <el-form-item label="最小分数">
            <el-input-number v-model="editQuestionForm.minScore" :min="0" :max="10" />
          </el-form-item>
          <el-form-item label="最大分数">
            <el-input-number v-model="editQuestionForm.maxScore" :min="1" :max="10" />
          </el-form-item>
        </template>
        
        <!-- 多选题特有字段 -->
        <template v-if="editQuestionForm.type === 'MULTIPLE_CHOICE'">
          <el-form-item label="选项">
            <div v-for="(option, index) in editQuestionForm.options" :key="index" style="margin-bottom: 10px;">
              <el-input v-model="editQuestionForm.options[index]" style="width: 80%;">
                <template #append>
                  <el-button @click="removeEditOption(index)" :disabled="editQuestionForm.options.length <= 1">
                    删除
                  </el-button>
                </template>
              </el-input>
            </div>
            <el-button @click="addEditOption" size="small">添加选项</el-button>
          </el-form-item>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="showEditQuestionDialog = false">取消</el-button>
        <el-button type="primary" @click="handleUpdateQuestion">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { reviewApi } from '../../api/review'
import type { Questionnaire } from '../../types'

const questionnaires = ref<Questionnaire[]>([])
const loading = ref(false)
const questionsLoading = ref(false)
const showDialog = ref(false)
const showQuestionDialog = ref(false)
const showQuestionsListDialog = ref(false)
const showEditQuestionDialog = ref(false)

const currentQuestionnaire = ref<Questionnaire | null>(null)
const currentQuestions = ref<any[]>([])

const form = ref({
  name: '',
  description: ''
})

const questionForm = ref({
  text: '',
  type: 'RATING',
  dimension: '',
  required: true,
  minScore: 1,
  maxScore: 5,
  options: ['']
})

const editQuestionForm = ref({
  id: '',
  text: '',
  type: 'RATING',
  dimension: '',
  required: true,
  minScore: 1,
  maxScore: 5,
  options: [''],
  orderNum: 1
})

const loadData = async () => {
  loading.value = true
  try {
    questionnaires.value = await reviewApi.getQuestionnaires()
  } finally {
    loading.value = false
  }
}

const openCreateDialog = () => {
  form.value = { name: '', description: '' }
  showDialog.value = true
}

const handleCreate = async () => {
  try {
    await reviewApi.createQuestionnaire(form.value)
    ElMessage.success('创建成功')
    showDialog.value = false
    loadData()
  } catch (error) {
    console.error('Create failed:', error)
  }
}

const deleteQuestionnaire = async (id: string) => {
  try {
    await ElMessageBox.confirm('确定要删除这个问卷吗？', '警告', { type: 'warning' })
    await reviewApi.deleteQuestionnaire(id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Delete failed:', error)
    }
  }
}

const openAddQuestionDialog = (questionnaire: Questionnaire) => {
  currentQuestionnaire.value = questionnaire
  questionForm.value = {
    text: '',
    type: 'RATING',
    dimension: '',
    required: true,
    minScore: 1,
    maxScore: 5,
    options: ['']
  }
  showQuestionDialog.value = true
}

const handleTypeChange = () => {
  if (questionForm.value.type === 'MULTIPLE_CHOICE' && questionForm.value.options.length === 0) {
    questionForm.value.options = ['']
  }
}

const addOption = () => {
  questionForm.value.options.push('')
}

const removeOption = (index: number) => {
  questionForm.value.options.splice(index, 1)
}

const handleAddQuestion = async () => {
  if (!currentQuestionnaire.value) return
  
  try {
    // 计算orderNum：使用当前显示的问题列表数量 + 1
    const currentQuestionCount = currentQuestions.value.length
    
    const data: any = {
      text: questionForm.value.text,
      type: questionForm.value.type,
      dimension: questionForm.value.dimension,
      required: questionForm.value.required,
      orderNum: currentQuestionCount + 1
    }
    
    if (questionForm.value.type === 'RATING') {
      data.minScore = questionForm.value.minScore
      data.maxScore = questionForm.value.maxScore
    } else if (questionForm.value.type === 'MULTIPLE_CHOICE') {
      data.options = questionForm.value.options.filter(opt => opt.trim() !== '')
    }
    
    await reviewApi.addQuestion(currentQuestionnaire.value.id, data)
    ElMessage.success('添加问题成功')
    showQuestionDialog.value = false
    
    // 重新加载当前问卷的问题列表
    await viewQuestions(currentQuestionnaire.value)
  } catch (error) {
    console.error('Add question failed:', error)
  }
}

const viewQuestions = async (questionnaire: Questionnaire) => {
  currentQuestionnaire.value = questionnaire
  questionsLoading.value = true
  showQuestionsListDialog.value = true
  
  try {
    const fullQuestionnaire = await reviewApi.getQuestionnaireById(questionnaire.id)
    currentQuestions.value = fullQuestionnaire.questions || []
  } catch (error) {
    console.error('Load questions failed:', error)
  } finally {
    questionsLoading.value = false
  }
}

const openEditQuestionDialog = (question: any) => {
  editQuestionForm.value = {
    id: question.id,
    text: question.text,
    type: question.type,
    dimension: question.dimension,
    required: question.required,
    minScore: question.minScore || 1,
    maxScore: question.maxScore || 5,
    options: question.options ? [...question.options] : [''],
    orderNum: question.orderNum
  }
  showEditQuestionDialog.value = true
}

const addEditOption = () => {
  editQuestionForm.value.options.push('')
}

const removeEditOption = (index: number) => {
  editQuestionForm.value.options.splice(index, 1)
}

const handleUpdateQuestion = async () => {
  try {
    const data: any = {
      text: editQuestionForm.value.text,
      type: editQuestionForm.value.type,
      dimension: editQuestionForm.value.dimension,
      required: editQuestionForm.value.required,
      orderNum: editQuestionForm.value.orderNum
    }
    
    if (editQuestionForm.value.type === 'RATING') {
      data.minScore = editQuestionForm.value.minScore
      data.maxScore = editQuestionForm.value.maxScore
    } else if (editQuestionForm.value.type === 'MULTIPLE_CHOICE') {
      data.options = editQuestionForm.value.options.filter(opt => opt.trim() !== '')
    }
    
    await reviewApi.updateQuestion(editQuestionForm.value.id, data)
    ElMessage.success('更新问题成功')
    showEditQuestionDialog.value = false
    viewQuestions(currentQuestionnaire.value!)
  } catch (error) {
    console.error('Update question failed:', error)
  }
}

const deleteQuestion = async (questionId: string) => {
  try {
    await ElMessageBox.confirm('确定要删除这个问题吗？', '警告', { type: 'warning' })
    await reviewApi.deleteQuestion(questionId)
    ElMessage.success('删除问题成功')
    viewQuestions(currentQuestionnaire.value!)
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Delete question failed:', error)
    }
  }
}

const getQuestionTypeText = (type: string) => {
  const texts: Record<string, string> = {
    RATING: '评分题',
    TEXT: '文本题',
    MULTIPLE_CHOICE: '多选题'
  }
  return texts[type] || type
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.questionnaires-page {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
