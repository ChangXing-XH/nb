<template>
  <div class="dashboard-container">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-cards">
      <el-col :span="6">
        <el-card class="stat-card student-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="40"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.studentCount }}</div>
              <div class="stat-label">学生数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card company-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="40"><OfficeBuilding /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.companyCount }}</div>
              <div class="stat-label">企业数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card job-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="40"><Briefcase /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.jobCount }}</div>
              <div class="stat-label">岗位数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card application-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="40"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.applicationCount }}</div>
              <div class="stat-label">投递数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="charts-row">
      <!-- 近30天每日投递量折线图 -->
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>近30天每日投递量</span>
            </div>
          </template>
          <div class="chart-container">
            <div v-if="loading" class="chart-loading">
              <el-skeleton :rows="6" animated />
            </div>
            <div v-else class="chart-body">
              <el-empty v-if="linePoints.length === 0" description="暂无数据" />
              <div v-else class="line-chart-wrap">
                <svg
                  class="line-svg"
                  viewBox="0 0 600 240"
                  preserveAspectRatio="none"
                >
                  <g>
                    <line
                      v-for="t in lineTicks"
                      :key="t.value"
                      :x1="linePaddingLeft"
                      :x2="linePlotWidth + linePaddingLeft"
                      :y1="t.y"
                      :y2="t.y"
                      class="line-grid"
                    />
                  </g>
                  <polyline
                    :points="linePolylinePoints"
                    class="line-polyline"
                  />
                  <circle
                    v-for="p in linePoints"
                    :key="p.index"
                    :cx="p.x"
                    :cy="p.y"
                    r="3"
                    class="line-circle"
                  />
                </svg>
                <div class="line-xlabels">
                  <span v-for="lab in lineXAxisLabels" :key="lab.key">{{ lab.label }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 岗位行业分布饼图 -->
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>类型分布</span>
            </div>
          </template>
          <div class="chart-container">
            <div v-if="loading" class="chart-loading">
              <el-skeleton :rows="6" animated />
            </div>
            <div v-else class="chart-body">
              <el-empty v-if="pieSegments.length === 0" description="暂无数据" />
              <div v-else class="pie-chart-wrap">
                <div class="pie-donut" :style="{ background: pieGradient }">
                  <div class="pie-hole" />
                </div>
                <div class="pie-legend">
                  <div v-for="(seg, idx) in pieSegments" :key="seg.industry" class="legend-item">
                    <span class="legend-color" :style="{ background: pieColors[idx % pieColors.length] }" />
                    <span class="legend-label">{{ seg.industry }}</span>
                    <span class="legend-count">{{ seg.count }} </span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 各学院就业率对比柱状图 -->
    <el-row :gutter="20" class="charts-row">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>各学院就业率对比</span>
            </div>
          </template>
          <div class="chart-container bar-chart">
            <div v-if="loading" class="chart-loading">
              <el-skeleton :rows="5" animated />
            </div>
            <div v-else class="chart-body">
              <el-empty v-if="collegeEmploymentRates.length === 0" description="暂无数据" />
              <div v-else class="bar-chart-data">
                <div
                  v-for="(item, index) in collegeEmploymentRates"
                  :key="index"
                  class="bar-item"
                >
                  <div class="bar-label">{{ item.college }}</div>
                  <div class="bar-wrapper">
                    <div
                      class="bar-fill"
                      :style="{ width: `${clampRate(item.rate)}%` }"
                    >
                      {{ clampRate(item.rate) }}%
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { User, OfficeBuilding, Briefcase, Document } from '@element-plus/icons-vue'
import { getStats, type DashboardStats, type DailyApplicationData, type IndustryDistribution, type CollegeEmploymentRate } from '../../api/dashboard'

const loading = ref(false)
const stats = reactive<DashboardStats>({
  studentCount: 0,
  companyCount: 0,
  jobCount: 0,
  applicationCount: 0
})

const dailyApplications = ref<DailyApplicationData[]>([])
const industryDistribution = ref<IndustryDistribution[]>([])
const collegeEmploymentRates = ref<CollegeEmploymentRate[]>([])

// 加载统计数据
const loadStats = async () => {
  loading.value = true
  try {
    const response: any = await getStats()
    if (response.code === 200) {
      const data = response.data
      
      // 更新统计数据
      if (data.stats) {
        Object.assign(stats, data.stats)
      }
      
      // 更新每日投递数据
      if (data.dailyApplications) {
        dailyApplications.value = data.dailyApplications
      }
      
      // 更新行业分布数据
      if (data.industryDistribution) {
        industryDistribution.value = data.industryDistribution
      }
      
      // 更新学院就业率数据
      if (data.collegeEmploymentRates) {
        collegeEmploymentRates.value = data.collegeEmploymentRates
      }
    }
    else {
      ElMessage.error(response.message || '获取统计数据失败')
      dailyApplications.value = []
      industryDistribution.value = []
      collegeEmploymentRates.value = []
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取统计数据失败')
    dailyApplications.value = []
    industryDistribution.value = []
    collegeEmploymentRates.value = []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadStats()
})

const clampRate = (rate: number) => {
  if (Number.isNaN(rate)) return 0
  return Math.min(100, Math.max(0, Math.round(rate)))
}

// 折线图（SVG）参数
const linePaddingLeft = 55
const linePaddingRight = 20
const linePaddingTop = 20
const linePaddingBottom = 35
const linePlotWidth = 600 - linePaddingLeft - linePaddingRight
const linePlotHeight = 240 - linePaddingTop - linePaddingBottom

const lineMax = computed(() => {
  const counts = dailyApplications.value.map(i => i.count || 0)
  const max = Math.max(...counts, 0)
  return max <= 0 ? 1 : max
})

const linePoints = computed(() => {
  const values = dailyApplications.value || []
  if (values.length === 0) return [] as Array<{ index: number; x: number; y: number; date: string; count: number }>

  const max = lineMax.value
  const n = values.length
  const stepX = n <= 1 ? 0 : linePlotWidth / (n - 1)

  return values.map((item, idx) => {
    const x = linePaddingLeft + idx * stepX
    const count = item.count || 0
    const y = linePaddingTop + linePlotHeight * (1 - count / max)
    return { index: idx, x, y, date: item.date, count }
  })
})

const linePolylinePoints = computed(() => {
  return linePoints.value.map(p => `${p.x},${p.y}`).join(' ')
})

const lineTicks = computed(() => {
  // 5条网格线
  const ticks = 5
  return Array.from({ length: ticks }, (_, i) => {
    const t = i / (ticks - 1)
    const y = linePaddingTop + linePlotHeight * t
    const value = Math.round(lineMax.value * (1 - t))
    return { value, y }
  })
})

const lineXAxisLabels = computed(() => {
  const values = dailyApplications.value || []
  if (values.length === 0) return [] as Array<{ key: string; label: string }>
  // 首、中、末三个标签即可（数据多时也不会拥挤）
  const first = values[0]
  const mid = values[Math.floor(values.length / 2)]
  const last = values[values.length - 1]

  const list = [
    { key: 'first', label: first?.date || '' },
    { key: 'mid', label: mid?.date || '' },
    { key: 'last', label: last?.date || '' }
  ]
  return list.filter(i => i.label)
})

// 饼图参数（使用 conic-gradient 渲染）
const pieColors = ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#909399', '#66b1ff', '#c069ff']

const pieSegments = computed(() => {
  return (industryDistribution.value || []).filter(i => (i.count || 0) > 0)
})

const pieGradient = computed(() => {
  const segs = pieSegments.value
  const total = segs.reduce((s, i) => s + (i.count || 0), 0)
  if (total <= 0) return 'transparent'

  let acc = 0
  const parts = segs.map((seg, idx) => {
    const start = (acc / total) * 100
    acc += (seg.count || 0)
    const end = (acc / total) * 100
    return `${pieColors[idx % pieColors.length]} ${start}% ${end}%`
  })

  return `conic-gradient(${parts.join(', ')})`
})
</script>

<style scoped>
.dashboard-container {
  padding: 0;
}

.stats-cards {
  margin-bottom: 20px;
}

.stat-card {
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.stat-icon {
  color: #409eff;
}

.student-card .stat-icon {
  color: #67c23a;
}

.company-card .stat-icon {
  color: #409eff;
}

.job-card .stat-icon {
  color: #e6a23c;
}

.application-card .stat-icon {
  color: #f56c6c;
}

.stat-info {
  text-align: right;
}

.stat-value {
  font-size: 32px;
  font-weight: 600;
  color: #303133;
  line-height: 1;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.charts-row {
  margin-bottom: 20px;
}

.card-header {
  font-weight: 600;
  color: #303133;
}

.chart-container {
  height: 300px;
  padding: 20px;
}

.bar-chart {
  height: 400px;
}

.chart-loading {
  height: 100%;
}

.chart-body {
  height: 100%;
}

.line-chart-wrap {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.line-svg {
  width: 100%;
  flex: 1;
}

.line-grid {
  stroke: #ebeef5;
  stroke-width: 1;
}

.line-polyline {
  fill: none;
  stroke: #409eff;
  stroke-width: 3;
}

.line-circle {
  fill: #ffffff;
  stroke: #409eff;
  stroke-width: 2;
}

.line-xlabels {
  display: flex;
  justify-content: space-between;
  color: #909399;
  font-size: 12px;
  padding: 10px 8px 0;
}

.pie-chart-wrap {
  height: 100%;
  display: flex;
  align-items: center;
  gap: 18px;
}

.pie-donut {
  width: 180px;
  height: 180px;
  border-radius: 50%;
  position: relative;
  flex: none;
}

.pie-hole {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 92px;
  height: 92px;
  transform: translate(-50%, -50%);
  background: #ffffff;
  border-radius: 50%;
  box-shadow: 0 0 0 8px #ffffff;
}

.pie-legend {
  flex: 1;
  overflow-y: auto;
  max-height: 240px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 0;
  border-bottom: 1px solid #ebeef5;
}

.legend-item:last-child {
  border-bottom: none;
}

.legend-color {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  flex: none;
}

.legend-label {
  color: #606266;
  font-size: 13px;
  flex: 1;
}

.legend-count {
  color: #409eff;
  font-weight: 600;
  font-size: 13px;
}

.bar-chart-data {
  width: 100%;
}

.bar-item {
  margin-bottom: 20px;
}

.bar-label {
  margin-bottom: 8px;
  color: #606266;
  font-size: 14px;
}

.bar-wrapper {
  width: 100%;
  height: 30px;
  background-color: #f5f7fa;
  border-radius: 4px;
  overflow: hidden;
  position: relative;
}

.bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #409eff 0%, #66b1ff 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding-right: 10px;
  font-weight: 600;
  transition: width 0.5s ease;
}
</style>

