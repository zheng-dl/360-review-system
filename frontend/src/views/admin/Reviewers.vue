<template>
  <div class="reviewers-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>评估关系管理</span>
        </div>
      </template>
      
      <el-alert
        title="功能说明"
        type="info"
        :closable="false"
        style="margin-bottom: 20px"
      >
        选择评估周期后，可以为每个用户配置问卷并管理评估者。添加完评估者后点击"统一发送邮件"。
      </el-alert>
      
      <!-- 顶部操作栏 -->
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px">
        <el-form :inline="true" style="margin: 0">
          <el-form-item label="评估周期" style="margin-bottom: 0">
            <el-select 
              v-model="selectedCycleId" 
              placeholder="请选择评估周期" 
              @change="handleCycleChange"
              style="width: 300px"
            >
              <el-option
                v-for="cycle in cycles"
                :key="cycle.id"
                :label="`${cycle.name} (${cycle.startDate} ~ ${cycle.endDate})`"
                :value="cycle.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item style="margin-bottom: 0">
            <el-button @click="loadUsers" :loading="loading">刷新</el-button>
          </el-form-item>
        </el-form>
        
        <el-button 
          v-if="selectedCycleId"
          type="success" 
          size="large"
          @click="sendAllEmails"
          :loading="sendingAll"
        >
          📧 统一发送邮件
        </el-button>
      </div>
      
      <!-- 用户列表 - 全宽 -->
      <el-table :data="users" v-loading="loading" v-if="selectedCycleId" style="width: 100%">
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column label="问卷" min-width="200">
          <template #default="{ row }">
            <el-select 
              v-model="row.questionnaireId" 
              placeholder="选择问卷"
              :disabled="!row.participationId"
              @change="(val: string) => updateQuestionnaire(row, val)"
              size="small"
              style="width: 100%"
            >
              <el-option 
                :label="row.questionnaireId ? '跟随周期默认' : `跟随周期默认 (${row.questionnaireName || '无'})`" 
                :value="null" 
              />
              <el-option
                v-for="q in questionnaires"
                :key="q.id"
                :label="q.name"
                :value="q.id"
              />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="评估者" min-width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.reviewerCount > 0 ? 'success' : 'info'">
              {{ row.reviewerCount || 0 }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="120">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="openManageDialog(row)">
              管理评估者
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-empty v-else description="请先选择评估周期" />
    </el-card>

    <!-- 管理评估者对话框 -->
    <el-dialog v-model="showManageDialog" :title="'管理评估者 - ' + currentUser?.username" width="800px">
      <!-- 当前评估者列表 -->
      <div style="margin-bottom: 20px">
        <h4 style="margin-bottom: 10px">当前评估者</h4>
        <el-table :data="currentReviewers" v-loading="reviewersLoading" max-height="300">
          <el-table-column prop="reviewerEmail" label="邮箱" min-width="180" />
          <el-table-column label="关系类型" width="100">
            <template #default="{ row }">
              {{ getRelationshipText(row.relationshipType) }}
            </template>
          </el-table-column>
          <el-table-column label="评估状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.isUsed ? 'success' : 'info'" size="small">
                {{ row.isUsed ? '已完成' : '未完成' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="邮件状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.emailSent ? 'success' : 'warning'" size="small">
                {{ row.emailSent ? '已发送' : '未发送' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150">
            <template #default="{ row }">
              <el-button 
                v-if="!row.emailSent && !row.isUsed" 
                size="small" 
                type="danger" 
                @click="removeReviewer(row.id)"
              >
                删除
              </el-button>
              <span v-else style="color: #999; font-size: 12px">
                {{ row.isUsed ? '已完成' : '已发送' }}
              </span>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="currentReviewers.length === 0 && !reviewersLoading" description="暂无评估者" />
      </div>
      
      <!-- 添加评估者 -->
      <el-divider />
      <h4 style="margin-bottom: 10px">添加评估者</h4>
      <el-form :inline="true" :model="addForm">
        <el-form-item label="邮箱">
          <el-input v-model="addForm.reviewerEmail" placeholder="评估者邮箱" style="width: 200px" />
        </el-form-item>
        <el-form-item label="关系">
          <el-select v-model="addForm.relationshipType" placeholder="关系类型" style="width: 120px">
            <el-option label="上级" value="SUPERVISOR" />
            <el-option label="同事" value="PEER" />
            <el-option label="下属" value="SUBORDINATE" />
            <el-option label="自评" value="SELF" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleAddReviewer">添加</el-button>
        </el-form-item>
      </el-form>
      <p style="color: #999; font-size: 12px; margin-top: 10px">
        💡 添加完所有评估者后，关闭弹窗点击"统一发送邮件"按钮发送邀请
      </p>
      
      <template #footer>
        <el-button @click="showManageDialog = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { reviewApi } from '../../api/review'
import type { ReviewCycle, Questionnaire, ReviewToken } from '../../types'

interface UserParticipation {
  participationId: string | null
  userId: string
  username: string
  email: string
  questionnaireId: string | null
  questionnaireName: string | null
  reviewerCount: number
}

// ReviewToken imported from types


const cycles = ref<ReviewCycle[]>([])
const questionnaires = ref<Questionnaire[]>([])
const users = ref<UserParticipation[]>([])
const currentReviewers = ref<ReviewToken[]>([])
const loading = ref(false)
const reviewersLoading = ref(false)
const sendingAll = ref(false)
const showManageDialog = ref(false)
const selectedCycleId = ref('')
const currentUser = ref<UserParticipation | null>(null)

const addForm = ref({
  reviewerEmail: '',
  relationshipType: ''
})

const loadCycles = async () => {
  cycles.value = await reviewApi.getCycles()
}

const loadQuestionnaires = async () => {
  questionnaires.value = await reviewApi.getQuestionnaires()
}

const handleCycleChange = () => {
  loadUsers()
}

const loadUsers = async () => {
  if (!selectedCycleId.value) return
  
  loading.value = true
  try {
    users.value = await reviewApi.getUsersWithParticipation(selectedCycleId.value)
  } catch (error) {
    console.error('Load users failed:', error)
  } finally {
    loading.value = false
  }
}

const updateQuestionnaire = async (user: UserParticipation, questionnaireId: string | null) => {
  if (!user.participationId) {
    ElMessage.warning('请先为该用户添加评估者以创建参与记录')
    return
  }
  
  try {
    await reviewApi.updateParticipationQuestionnaire(user.participationId, questionnaireId)
    ElMessage.success('问卷配置已更新')
    await loadUsers() // Reload to update displayed names
  } catch (error: any) {
    console.error('Update questionnaire failed:', error)
    if (error.response?.data?.code === 'BUSINESS_CANNOT_CHANGE_QUESTIONNAIRE_AFTER_SEND') {
      ElMessage.error('无法修改问卷：已发送邀请邮件')
    } else {
      ElMessage.error('更新失败')
    }
    // Revert change by reloading
    await loadUsers()
  }
}

const openManageDialog = async (user: UserParticipation) => {
  currentUser.value = user
  showManageDialog.value = true
  await loadReviewers()
}

const loadReviewers = async () => {
  if (!currentUser.value || !selectedCycleId.value) return
  
  reviewersLoading.value = true
  try {
    currentReviewers.value = await reviewApi.getReviewers(currentUser.value.userId, selectedCycleId.value)
  } catch (error) {
    console.error('Load reviewers failed:', error)
    currentReviewers.value = []
  } finally {
    reviewersLoading.value = false
  }
}

const handleAddReviewer = async () => {
  if (!currentUser.value || !selectedCycleId.value) return
  
  if (!addForm.value.reviewerEmail || !addForm.value.relationshipType) {
    ElMessage.warning('请填写评估者邮箱和关系类型')
    return
  }
  
  try {
    await reviewApi.addReviewer(
      currentUser.value.userId,
      selectedCycleId.value,
      {
        reviewerEmail: addForm.value.reviewerEmail,
        relationshipType: addForm.value.relationshipType,
        sendEmail: false  // 不立即发送，统一发送
      }
    )
    ElMessage.success('添加成功')
    addForm.value = { reviewerEmail: '', relationshipType: '' }
    await loadReviewers()
    await loadUsers()
  } catch (error) {
    console.error('Add failed:', error)
  }
}

const sendAllEmails = async () => {
  if (!selectedCycleId.value) return
  
  try {
    await ElMessageBox.confirm('确定要发送所有未发送的评估邀请邮件吗？', '确认', { type: 'info' })
    
    sendingAll.value = true
    const result = await reviewApi.sendAllPendingEmails(selectedCycleId.value)
    
    if (result.total === 0) {
      ElMessage.info('没有需要发送的邮件')
    } else if (result.failed === 0) {
      ElMessage.success(`成功发送 ${result.success} 封邮件`)
    } else {
      ElMessage.warning(`发送完成：成功 ${result.success}，失败 ${result.failed}`)
    }
    
    await loadUsers()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Send all failed:', error)
      ElMessage.error('发送失败')
    }
  } finally {
    sendingAll.value = false
  }
}

const removeReviewer = async (tokenId: string) => {
  try {
    await ElMessageBox.confirm('确定要删除这个评估关系吗？', '警告', { type: 'warning' })
    await reviewApi.removeReviewer(tokenId)
    ElMessage.success('删除成功')
    await loadReviewers()
    await loadUsers()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Remove failed:', error)
    }
  }
}

const getRelationshipText = (type: string) => {
  const texts: Record<string, string> = {
    SUPERVISOR: '上级',
    PEER: '同事',
    SUBORDINATE: '下属',
    SELF: '自评'
  }
  return texts[type] || type
}

onMounted(() => {
  loadCycles()
  loadQuestionnaires()
})
</script>

<style scoped>
.reviewers-page {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
