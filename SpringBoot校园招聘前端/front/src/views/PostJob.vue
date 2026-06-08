<template>
  <div class="post-job-container">
    <el-card class="boss-card" shadow="never">
      <template #header>
        <div class="header">
          <div>
            <h2>岗位运营中心</h2>
            <p>企业级岗位发布与投递转化总览</p>
          </div>
          <div class="header-actions">
            <el-button @click="goToJobList">岗位管理</el-button>
            <el-button type="primary" class="btn-boss-primary" @click="goToJobForm">发布新岗位</el-button>
          </div>
        </div>
      </template>

      <el-row :gutter="16" class="kpi-row">
        <el-col :span="6"><el-statistic title="岗位总数" :value="stats.totalJobs" /></el-col>
        <el-col :span="6"><el-statistic title="本周新增" :value="stats.weeklyNewJobs" /></el-col>
        <el-col :span="6"><el-statistic title="收到投递" :value="stats.totalApplications" /></el-col>
        <el-col :span="6"><el-statistic title="待处理简历" :value="stats.pendingApplications" /></el-col>
      </el-row>

      <el-divider />

      <div class="table-title">最近发布岗位</div>
      <el-table :data="recentJobs" v-loading="loading" stripe border>
        <el-table-column prop="title" label="岗位名称" min-width="180" />
        <el-table-column prop="location" label="工作地点" width="140" />
        <el-table-column prop="salaryRange" label="薪资范围" width="130" />
        <el-table-column prop="workType" label="工作类型" width="120" />
        <el-table-column prop="createTime" label="发布时间" width="180" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getAllJobs, type Job } from '@/api/job'
import { getReceivedResumes } from '@/api/application'

const router = useRouter()
const loading = ref(false)
const recentJobs = ref<Job[]>([])
const stats = reactive({
  totalJobs: 0,
  weeklyNewJobs: 0,
  totalApplications: 0,
  pendingApplications: 0
})

const formatSalary = (job: Job) => {
  if (job.salaryMin || job.salaryMax) {
    return `${job.salaryMin ?? ''}${job.salaryMin && job.salaryMax ? '-' : ''}${job.salaryMax ?? ''}k`
  }
  return job.salaryRange || '面议'
}

const within7Days = (time?: string) => {
  if (!time) return false
  const created = new Date(time).getTime()
  const now = Date.now()
  return now - created <= 7 * 24 * 60 * 60 * 1000
}

const loadDashboard = async () => {
  loading.value = true
  try {
    const [jobRes, applyRes] = await Promise.all([
      getAllJobs({ page: 1, pageSize: 100 }),
      getReceivedResumes({ page: 1, pageSize: 200 })
    ])

    const jobs: Job[] = jobRes?.data?.list || []
    const apps: any[] = applyRes?.data?.records || []

    stats.totalJobs = jobs.length
    stats.weeklyNewJobs = jobs.filter(item => within7Days(item.createTime)).length
    stats.totalApplications = apps.length
    stats.pendingApplications = apps.filter(item => item.status === 'pending').length

    recentJobs.value = jobs.slice(0, 8).map(item => ({
      ...item,
      salaryRange: formatSalary(item)
    }))
  } catch (e: any) {
    ElMessage.error(e.message || '加载岗位运营数据失败')
  } finally {
    loading.value = false
  }
}

const goToJobForm = () => {
  router.push('/job-form')
}

const goToJobList = () => {
  router.push('/job-list')
}

onMounted(loadDashboard)
</script>

<style scoped>
.post-job-container {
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
  color: #8a94a6;
  font-size: 13px;
}
.header-actions {
  display: flex;
  gap: 10px;
}
.kpi-row {
  margin-bottom: 10px;
}
.table-title {
  margin: 6px 0 12px;
  font-size: 15px;
  font-weight: 600;
  color: #3d4a5d;
}
.btn-boss-primary {
  border-radius: 8px;
}
</style>

