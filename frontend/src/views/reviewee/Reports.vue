<template>
  <div class="reports-page">
    <el-card>
      <template #header>
        <span>我的评估报告</span>
      </template>
      
      <el-alert
        title="选择评估周期查看您的反馈报告"
        type="info"
        :closable="false"
        style="margin-bottom: 20px"
      />
      
      <el-select v-model="selectedCycleId" placeholder="选择评估周期" @change="loadReport">
        <el-option
          v-for="cycle in cycles"
          :key="cycle.id"
          :label="cycle.name"
          :value="cycle.id"
        />
      </el-select>
      
      <div v-if="report" v-loading="loading" style="margin-top: 30px">
        <h3>{{ report.cycleName }}</h3>
        
        <el-divider />
        
        <h4>总体评分</h4>
        <el-row :gutter="20">
          <el-col :span="8" v-for="score in report.overallScores" :key="score.dimension">
            <el-card shadow="hover">
              <el-statistic 
                :title="score.dimension" 
                :value="score.averageScore" 
                :precision="2"
              />
              <div style="margin-top: 10px; color: #909399; font-size: 12px">
                基于 {{ score.count }} 个评价
              </div>
            </el-card>
          </el-col>
        </el-row>
        
        <el-divider />
        
        <h4>按关系类型分组</h4>
        <el-collapse>
          <el-collapse-item 
            v-for="(data, type) in report.byRelationship" 
            :key="type"
            :title="`${getRelationshipText(type)} (${data.count}人)`"
          >
            <div v-if="data.shouldHide">
              <el-alert
                title="为保护匿名性，少于3人的反馈不显示详细数据"
                type="warning"
                :closable="false"
              />
            </div>
            <div v-else>
              <h5>维度评分</h5>
              <el-row :gutter="20">
                <el-col :span="8" v-for="score in data.dimensionScores" :key="score.dimension">
                  <el-statistic 
                    :title="score.dimension" 
                    :value="score.averageScore" 
                    :precision="2"
                  />
                </el-col>
              </el-row>
              
              <h5 style="margin-top: 20px">文字反馈</h5>
              <el-card v-for="(feedback, index) in data.textFeedback" :key="index" style="margin-bottom: 10px">
                {{ feedback }}
              </el-card>
            </div>
          </el-collapse-item>
        </el-collapse>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { reviewApi } from '../../api/review'
import type { ReviewCycle, AggregatedResults } from '../../types'

const cycles = ref<ReviewCycle[]>([])
const selectedCycleId = ref('')
const loading = ref(false)
const report = ref<AggregatedResults | null>(null)

const loadCycles = async () => {
  cycles.value = await reviewApi.getCycles()
}

const loadReport = async () => {
  if (!selectedCycleId.value) return
  
  loading.value = true
  try {
    report.value = await reviewApi.getRevieweeReport(selectedCycleId.value)
  } catch (error) {
    ElMessage.error('暂无报告数据')
  } finally {
    loading.value = false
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
})
</script>
