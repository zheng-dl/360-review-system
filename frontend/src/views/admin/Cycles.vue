<template>
  <div class="cycles-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>评估周期管理</span>
          <el-button type="primary" @click="showDialog = true">创建周期</el-button>
        </div>
      </template>
      
      <el-table :data="cycles" v-loading="loading">
        <el-table-column prop="name" label="周期名称" />
        <el-table-column prop="description" label="描述" />
        <el-table-column prop="startDate" label="开始日期" />
        <el-table-column prop="endDate" label="结束日期" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="350">
          <template #default="{ row }">
            <el-button size="small" @click="viewDashboard(row.id)">仪表板</el-button>
            <el-button 
              v-if="row.status === 'DRAFT'" 
              size="small"
              @click="openEditDialog(row)"
            >
              编辑
            </el-button>
            <el-button 
              v-if="row.status === 'DRAFT'" 
              size="small" 
              type="success"
              @click="activateCycle(row.id)"
            >
              激活
            </el-button>
            <el-button 
              v-if="row.status === 'ACTIVE'" 
              size="small" 
              type="warning"
              @click="closeCycle(row.id)"
            >
              关闭
            </el-button>
            <el-button size="small" type="danger" @click="deleteCycle(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 创建/编辑周期对话框 -->
    <el-dialog v-model="showDialog" :title="isEditing ? '编辑评估周期' : '创建评估周期'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="周期名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" />
        </el-form-item>
        <el-form-item label="默认问卷">
          <el-select v-model="form.defaultQuestionnaireId" placeholder="选择默认问卷(可选)" clearable>
            <el-option
              v-for="q in questionnaires"
              :key="q.id"
              :label="q.name"
              :value="q.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker v-model="form.startDate" type="date" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker v-model="form.endDate" type="date" value-format="YYYY-MM-DD" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="isEditing ? handleUpdate() : handleCreate()">
          {{ isEditing ? '保存' : '创建' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { reviewApi } from '../../api/review'
import type { ReviewCycle, Questionnaire } from '../../types'

const router = useRouter()
const cycles = ref<ReviewCycle[]>([])
const questionnaires = ref<Questionnaire[]>([])
const loading = ref(false)
const showDialog = ref(false)
const isEditing = ref(false)
const editingId = ref('')

const form = ref<{
  name: string
  description: string
  startDate: string
  endDate: string
  status: 'DRAFT' | 'ACTIVE' | 'CLOSED'
  defaultQuestionnaireId: string
}>({
  name: '',
  description: '',
  startDate: '',
  endDate: '',
  status: 'DRAFT',
  defaultQuestionnaireId: ''
})

const loadCycles = async () => {
  loading.value = true
  try {
    [cycles.value, questionnaires.value] = await Promise.all([
      reviewApi.getCycles(),
      reviewApi.getQuestionnaires()
    ])
  } finally {
    loading.value = false
  }
}

const openEditDialog = (cycle: ReviewCycle) => {
  isEditing.value = true
  editingId.value = cycle.id
  form.value = {
    name: cycle.name,
    description: cycle.description,
    startDate: cycle.startDate,
    endDate: cycle.endDate,
    status: cycle.status,
    defaultQuestionnaireId: cycle.defaultQuestionnaireId || ''
  }
  showDialog.value = true
}

const handleCreate = async () => {
  try {
    await reviewApi.createCycle(form.value)
    ElMessage.success('创建成功')
    showDialog.value = false
    loadCycles()
    resetForm()
  } catch (error) {
    console.error('Create failed:', error)
  }
}

const handleUpdate = async () => {
  try {
    await reviewApi.updateCycle(editingId.value, form.value)
    ElMessage.success('更新成功')
    showDialog.value = false
    loadCycles()
    resetForm()
  } catch (error) {
    console.error('Update failed:', error)
  }
}

const resetForm = () => {
  isEditing.value = false
  editingId.value = ''
  form.value = { name: '', description: '', startDate: '', endDate: '', status: 'DRAFT', defaultQuestionnaireId: '' }
}

const activateCycle = async (id: string) => {
  try {
    await reviewApi.activateCycle(id)
    ElMessage.success('激活成功')
    loadCycles()
  } catch (error) {
    console.error('Activate failed:', error)
  }
}

const closeCycle = async (id: string) => {
  try {
    await reviewApi.closeCycle(id)
    ElMessage.success('关闭成功')
    loadCycles()
  } catch (error) {
    console.error('Close failed:', error)
  }
}

const deleteCycle = async (id: string) => {
  try {
    await ElMessageBox.confirm('确定要删除这个评估周期吗？', '警告', {
      type: 'warning'
    })
    await reviewApi.deleteCycle(id)
    ElMessage.success('删除成功')
    loadCycles()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Delete failed:', error)
    }
  }
}

const viewDashboard = (cycleId: string) => {
  router.push(`/admin/dashboard/${cycleId}`)
}

const getStatusType = (status: string) => {
  const types: Record<string, any> = {
    DRAFT: 'info',
    ACTIVE: 'success',
    CLOSED: 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status: string) => {
  const texts: Record<string, string> = {
    DRAFT: '草稿',
    ACTIVE: '进行中',
    CLOSED: '已关闭'
  }
  return texts[status] || status
}

onMounted(() => {
  loadCycles()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
