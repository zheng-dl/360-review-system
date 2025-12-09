<template>
  <div class="dashboard-page">
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header">
          <h3>{{ dashboard?.cycleName || '加载中...' }} - 仪表盘</h3>
          <el-button type="primary" @click="exportData" :disabled="!dashboard">导出数据</el-button>
        </div>
      </template>
      
      <div v-if="dashboard" class="dashboard-content animate__animated animate__fadeIn">
        <!-- 核心指标卡片 -->
        <el-row :gutter="24" class="mb-4">
          <el-col :span="6">
            <div class="stat-card gold-gradient">
              <div class="stat-icon"><el-icon><DataLine /></el-icon></div>
              <div class="stat-info">
                <span class="stat-label">平均评分</span>
                <el-statistic :value="dashboard.averageScore || 0" :precision="2" value-style="color: #fff; font-weight: bold">
                  <template #suffix>分</template>
                </el-statistic>
              </div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card white-bg">
              <div class="stat-icon secondary"><el-icon><Trophy /></el-icon></div>
              <div class="stat-info">
                <span class="stat-label">最高评分</span>
                <el-statistic :value="dashboard.maxScore || 0" :precision="2" value-style="font-weight: bold; color: var(--buffalo-black)">
                   <template #suffix>分</template>
                </el-statistic>
              </div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card white-bg">
              <div class="stat-icon secondary"><el-icon><Warning /></el-icon></div>
              <div class="stat-info">
                <span class="stat-label">最低评分</span>
                <el-statistic :value="dashboard.minScore || 0" :precision="2" value-style="font-weight: bold; color: var(--buffalo-black)">
                   <template #suffix>分</template>
                </el-statistic>
              </div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card dark-bg">
              <div class="stat-icon"><el-icon><UserFilled /></el-icon></div>
              <div class="stat-info">
                <span class="stat-label dark-label">总参评人数</span>
                <el-statistic :value="dashboard.totalReviewers || 0" value-style="color: #fff; font-weight: bold" />
              </div>
            </div>
          </el-col>
        </el-row>
        
        <el-row :gutter="24" class="mb-4">
          <el-col :span="6">
            <div class="mini-stat-card">
              <span class="mini-label">被评估者</span>
              <span class="mini-value">{{ dashboard.totalReviewees || 0 }}</span>
            </div>
          </el-col>
          <el-col :span="6">
             <div class="mini-stat-card">
              <span class="mini-label">已完成评估</span>
              <span class="mini-value">{{ dashboard.completedReviews || 0 }}</span>
            </div>
          </el-col>
          <el-col :span="6">
             <div class="mini-stat-card">
              <span class="mini-label">应完成评估</span>
              <span class="mini-value">{{ dashboard.totalReviews || 0 }}</span>
            </div>
          </el-col>
          <el-col :span="6">
             <div class="mini-stat-card highlight">
              <span class="mini-label">总体完成率</span>
              <span class="mini-value">{{ dashboard.completionRate ? dashboard.completionRate.toFixed(1) : 0 }}%</span>
            </div>
          </el-col>
        </el-row>
        
        <!-- 图表区域 -->
        <el-row :gutter="24" class="mb-4 chart-row">
          <el-col :span="12">
            <el-card shadow="hover" class="chart-card premium-card">
              <template #header>
                <div class="card-header-line">
                  <span>评分维度分布</span>
                  <el-tag size="small" effect="plain" type="info">Radar</el-tag>
                </div>
              </template>
              <div class="chart-container">
                <v-chart class="chart" :option="radarChartOption" autoresize />
              </div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card shadow="hover" class="chart-card premium-card">
              <template #header>
                 <div class="card-header-line">
                  <span>关系类型统计</span>
                  <el-tag size="small" effect="plain" type="info">Pie</el-tag>
                </div>
              </template>
              <div class="chart-container">
                <v-chart class="chart" :option="pieChartOption" autoresize />
              </div>
            </el-card>
          </el-col>
        </el-row>

        <el-row :gutter="24" class="mb-4 chart-row">
          <el-col :span="24">
            <el-card shadow="hover" class="chart-card premium-card">
              <template #header>
                 <div class="card-header-line">
                  <span>维度得分对比</span>
                  <el-tag size="small" effect="plain" type="info">Bar</el-tag>
                </div>
              </template>
              <div class="chart-container">
                <v-chart class="chart" :option="barChartOption" autoresize />
              </div>
            </el-card>
          </el-col>
        </el-row>
        
        <!-- 评分排行榜 -->
        <el-card shadow="hover" class="premium-card mt-4">
          <template #header>
            <div class="card-header-line">
              <span>🏆 被评估者排行榜</span>
            </div>
          </template>
          <el-table 
            :data="dashboard.revieweeStatuses" 
            :default-sort="{ prop: 'averageScore', order: 'descending' }"
            stripe
          >
            <el-table-column prop="rank" label="排名" width="80" align="center">
              <template #default="{ row }">
                <div class="rank-badge" :class="'rank-' + row.rank" v-if="row.rank <= 3">{{ row.rank }}</div>
                <div class="rank-number" v-else>{{ row.rank || '-' }}</div>
              </template>
            </el-table-column>
            <el-table-column prop="revieweeName" label="被评估者" width="150">
              <template #default="{ row }">
                 <span class="user-name">{{ row.revieweeName }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="averageScore" label="平均分" sortable width="150">
               <template #default="{ row }">
                 <span class="score-text" :class="{ 'high-score': row.averageScore >= 4.5 }">
                   {{ row.averageScore || '-' }}
                 </span>
               </template>
            </el-table-column>
            <el-table-column prop="totalReviewers" label="评估人数" width="120" align="center" />
            <el-table-column prop="completionRate" label="完成进度" min-width="200">
              <template #default="{ row }">
                <el-progress 
                  :percentage="row.completionRate" 
                  :color="getProgressColor(row.completionRate)"
                  :stroke-width="8"
                />
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </div>
      <el-empty v-else description="暂无数据" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, defineComponent } from 'vue'
import { useRoute } from 'vue-router'
import { reviewApi } from '../../api/review'
import type { DashboardData } from '../../types'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { PieChart, RadarChart, BarChart } from 'echarts/charts'
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent,
  RadarComponent
} from 'echarts/components'
import VChart from 'vue-echarts'
import { DataLine, Trophy, Warning, UserFilled } from '@element-plus/icons-vue'

use([
  CanvasRenderer,
  PieChart,
  RadarChart,
  BarChart,
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent,
  RadarComponent
])

const route = useRoute()
const cycleId = route.params.cycleId as string

const loading = ref(false)
const dashboard = ref<DashboardData | null>(null)

const loadDashboard = async () => {
  loading.value = true
  try {
    dashboard.value = await reviewApi.getDashboard(cycleId)
  } finally {
    loading.value = false
  }
}

const getProgressColor = (percentage: number) => {
  if (percentage < 30) return '#f56c6c'
  if (percentage < 70) return '#e6a23c'
  return '#67c23a'
}

// 图表配置 - 优化颜色和样式
const chartTextColor = '#666';

const radarChartOption = computed(() => {
  if (!dashboard.value?.dimensionStats) return {}
  
  const indicators = dashboard.value.dimensionStats.map(d => ({
    name: d.dimension,
    max: 5,
    color: chartTextColor
  }))
  
  const values = dashboard.value.dimensionStats.map(d => d.averageScore)
  
  return {
    tooltip: {},
    radar: {
      indicator: indicators,
      radius: '65%',
      splitArea: {
        areaStyle: {
          color: ['#F5F7FA', '#FFFFFF']
        }
      }
    },
    series: [
      {
        name: '维度均分',
        type: 'radar',
        data: [
          {
            value: values,
            name: '平均分',
            itemStyle: { color: '#C5974C' },
            areaStyle: { opacity: 0.3, color: '#C5974C' },
            lineStyle: { width: 3 }
          }
        ]
      }
    ]
  }
})

const pieChartOption = computed(() => {
  if (!dashboard.value?.relationshipStats) return {}
  
  const data = dashboard.value.relationshipStats.map(r => ({
    name: r.relationshipTypeName,
    value: r.count
  }))
  
  return {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      bottom: '0',
      textStyle: { color: chartTextColor }
    },
    series: [
      {
        name: '关系类型',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 8,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        data: data
      }
    ]
  }
})

const barChartOption = computed(() => {
  if (!dashboard.value?.dimensionStats) return {}

  const dimensions = dashboard.value.dimensionStats.map(d => d.dimension)
  const scores = dashboard.value.dimensionStats.map(d => d.averageScore)

  return {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'value',
      max: 5,
      splitLine: { lineStyle: { type: 'dashed' } }
    },
    yAxis: {
      type: 'category',
      data: dimensions,
      axisLabel: { color: chartTextColor }
    },
    series: [
      {
        name: '平均分',
        type: 'bar',
        data: scores,
        barWidth: '40%',
        itemStyle: {
          color: '#C5974C',
          borderRadius: [0, 4, 4, 0]
        },
        label: {
          show: true,
          position: 'right',
          fontWeight: 'bold'
        }
      }
    ]
  }
})

const exportData = () => {
  if (!dashboard.value) return
  
  // 创建CSV内容
  let csv = '排名,被评估者,平均分,评估者总数,已完成数,完成率\n'
  dashboard.value.revieweeStatuses.forEach(status => {
    csv += `${status.rank || ''},${status.revieweeName},${status.averageScore || ''},${status.totalReviewers},${status.completedReviewers},${status.completionRate}%\n`
  })
  
  // 创建下载链接
  const blob = new Blob(['\ufeff' + csv], { type: 'text/csv;charset=utf-8;' })
  const link = document.createElement('a')
  const url = URL.createObjectURL(blob)
  link.setAttribute('href', url)
  link.setAttribute('download', `${dashboard.value.cycleName}_统计报表.csv`)
  link.style.visibility = 'hidden'
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
}

onMounted(() => {
  loadDashboard()
})
</script>

<style scoped>
.dashboard-page {
  /* Negative margin to override el-main padding and apply specific dark background */
  margin: -20px;
  padding: 24px;
  background-color: #E0E3E8; /* Darker cool grey specifically for Dashboard */
  min-height: calc(100vh - 100px); /* Ensure full coverage */
}

/* Strengthen boundaries specifically for dashboard cards as requested */
:deep(.el-card) {
  border: 1px solid rgba(0, 0, 0, 0.08) !important; /* Softer, premium boundary */
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1) !important;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.card-header h3 {
  margin: 0;
  font-weight: 700;
  font-size: 20px;
  color: var(--buffalo-black);
}

.card-header-line {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  font-size: 16px;
  color: var(--buffalo-black);
}

/* Spacing Helpers */
.mb-4 {
  margin-bottom: 24px; /* Increased gutter */
}

.mt-4 {
  margin-top: 24px;
}

/* Stat Cards */
.stat-card {
  padding: 24px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  transition: transform 0.3s cubic-bezier(0.25, 0.8, 0.25, 1), box-shadow 0.3s;
  cursor: default;
  /* Enhance shadow for depth */
  box-shadow: 0 6px 16px rgba(0,0,0,0.06); 
  height: 100%; /* Uniform height */
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(0,0,0,0.12);
}

.gold-gradient {
  background: linear-gradient(135deg, #C5974C 0%, #E0B66B 100%);
  color: white;
}

.dark-bg {
  background: var(--buffalo-black);
  color: white;
}

.white-bg {
  background: white;
  color: var(--buffalo-black);
}

.stat-icon {
  font-size: 32px;
  opacity: 0.9;
  width: 56px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255,255,255,0.2);
  border-radius: 12px;
}

.stat-icon.secondary {
  background: rgba(197, 151, 76, 0.1);
  color: var(--buffalo-gold);
}

.stat-info {
  text-align: right;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.stat-label {
  display: block;
  font-size: 14px;
  opacity: 0.85;
  margin-bottom: 8px;
  font-weight: 500;
}

.dark-label {
  color: rgba(255,255,255,0.7);
}

/* Mini Stats */
.mini-stat-card {
  background: white;
  padding: 20px;
  border-radius: 12px;
  text-align: center;
  box-shadow: 0 4px 12px rgba(0,0,0,0.04);
  display: flex;
  flex-direction: column;
  transition: transform 0.3s;
}

.mini-stat-card:hover {
  transform: translateY(-2px);
}

.mini-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
  font-weight: 500;
}

.mini-value {
  font-size: 24px;
  font-weight: 800; /* Extra bold */
  color: var(--buffalo-black);
  font-family: 'Arial', sans-serif;
}

.highlight .mini-value {
  color: var(--buffalo-gold);
}

/* Charts */
.premium-card {
  border-radius: 12px;
  border: none;
  overflow: hidden; /* Contains children */
  box-shadow: 0 6px 16px rgba(0,0,0,0.06);
}

.chart-card {
  height: 450px; /* Slightly taller */
  display: flex;
  flex-direction: column;
}

/* Fix for Element Plus Card Body to allow flex growth */
:deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 20px;
  overflow: hidden; /* Vital for chart resizing without scrollbars */
  height: 100%;
}

.chart-container {
  flex: 1; /* Take remaining space */
  width: 100%;
  min-height: 0; /* Important for flex child overflow */
  position: relative;
}

.chart {
  height: 100%;
  width: 100%;
}

/* Rank Table */
.rank-badge {
  width: 28px;
  height: 28px;
  border-radius: 6px;
  color: white;
  display: flex;
  justify-content: center;
  align-items: center;
  margin: 0 auto;
  font-weight: bold;
  font-size: 14px;
  box-shadow: 0 2px 6px rgba(0,0,0,0.15);
}

.rank-number {
  font-weight: 700;
  color: #909399;
}

.rank-1 { background: linear-gradient(135deg, #FFD700, #FDB931); }
.rank-2 { background: linear-gradient(135deg, #E0E0E0, #BDBDBD); }
.rank-3 { background: linear-gradient(135deg, #CD7F32, #A0522D); }

.user-name {
  font-weight: 600;
  color: var(--buffalo-text-primary);
}

.score-text {
  font-weight: bold;
  font-family: 'Arial', sans-serif;
}

.high-score {
  color: var(--buffalo-gold);
}
</style>
