<template>
  <div class="statistics-container">
    <el-card class="boss-card" shadow="never">
      <template #header>
        <div class="header">
          <div>
            <h2>数据统计</h2>
            <p>实时查看平台核心运营指标</p>
          </div>
          <el-button type="primary" text @click="loadStats">刷新数据</el-button>
        </div>
      </template>

      <el-row :gutter="20" class="stats-row" v-loading="loading">
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card card-student">
            <div class="stat-value">{{ stats.studentCount }}</div>
            <div class="stat-label">学生用户</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card card-company">
            <div class="stat-value">{{ stats.companyCount }}</div>
            <div class="stat-label">企业用户</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card card-job">
            <div class="stat-value">{{ stats.jobCount }}</div>
            <div class="stat-label">岗位数量</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card card-application">
            <div class="stat-value">{{ stats.applicationCount }}</div>
            <div class="stat-label">投递总数</div>
          </el-card>
        </el-col>
      </el-row>

      <div class="hint">如需图表展示，可引入 ECharts/Chart.js 渲染更多维度。</div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getStats } from '@/api/dashboard'

const loading = ref(false)
const stats = reactive({
  studentCount: 0,
  companyCount: 0,
  jobCount: 0,
  applicationCount: 0
})

const loadStats = async () => {
  loading.value = true
  try {
    const res: any = await getStats()
    const data = res.data || {}
    const base = data.stats || data
    stats.studentCount = base.studentCount || 0
    stats.companyCount = base.companyCount || 0
    stats.jobCount = base.jobCount || 0
    stats.applicationCount = base.applicationCount || 0
  } catch (e: any) {
    ElMessage.error(e.message || '获取统计数据失败')
  } finally {
    loading.value = false
  }
}

onMounted(loadStats)
</script>

<style scoped>
.statistics-container {
  padding: 0;
}
.boss-card {
  border-radius: 12px;
  border: 1px solid #eaeef5;
}
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.header h2 {
  margin: 0;
  font-size: 22px;
  color: #1f2d3d;
}
.header p {
  margin: 6px 0 0;
  font-size: 13px;
  color: #8a94a6;
}
.stats-row {
  margin-top: 10px;
}
.stat-card {
  text-align: center;
  padding: 20px 0;
  border-radius: 10px;
}
.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #303133;
}
.stat-label {
  margin-top: 8px;
  color: #909399;
}
.hint {
  margin-top: 12px;
  color: #909399;
}
.card-student {
  background: linear-gradient(135deg, rgba(103, 194, 58, 0.12), rgba(103, 194, 58, 0.02));
}
.card-company {
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.12), rgba(64, 158, 255, 0.02));
}
.card-job {
  background: linear-gradient(135deg, rgba(230, 162, 60, 0.12), rgba(230, 162, 60, 0.02));
}
.card-application {
  background: linear-gradient(135deg, rgba(245, 108, 108, 0.12), rgba(245, 108, 108, 0.02));
}
</style>

