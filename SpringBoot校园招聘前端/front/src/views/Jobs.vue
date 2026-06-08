<template>
  <div class="jobs-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h2>岗位列表</h2>
        </div>
      </template>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchForm.title"
          placeholder="搜索岗位名称"
          clearable
          style="width: 300px; margin-right: 10px"
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-input
          v-model="searchForm.location"
          placeholder="搜索工作地点"
          clearable
          style="width: 200px; margin-right: 10px"
          @keyup.enter="handleSearch"
        />
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>

      <!-- 岗位列表 -->
      <div class="job-list" v-loading="loading">
        <el-empty v-if="!loading && jobList.length === 0" description="暂无岗位信息" />
        <el-card
          v-for="job in jobList"
          :key="job.id"
          class="job-card"
          shadow="hover"
          @click="handleViewJob(job)"
        >
          <div class="job-content">
            <div class="job-header">
              <h3 class="job-title">{{ job.title }}</h3>
              <el-tag v-if="job.workType" type="info">{{ job.workType }}</el-tag>
            </div>
            <div class="job-info">
              <div class="info-item">
                <el-icon><Location /></el-icon>
                <span>{{ job.location }}</span>
              </div>
              <div class="info-item" v-if="job.salaryMin || job.salaryMax">
                <el-icon><Money /></el-icon>
                <span>
                  {{ job.salaryMin ? job.salaryMin + 'k' : '' }}
                  {{ job.salaryMin && job.salaryMax ? '-' : '' }}
                  {{ job.salaryMax ? job.salaryMax + 'k' : '' }}
                </span>
              </div>
            </div>
            <div class="job-desc" v-if="job.description">
              {{ job.description.substring(0, 100) }}{{ job.description.length > 100 ? '...' : '' }}
            </div>
            <div class="job-footer">
              <span class="job-time">{{ formatTime(job.createTime) }}</span>
              <el-button
                v-if="userStore.role === 'student'"
                type="primary"
                size="small"
                @click.stop="handleApply(job)"
              >
                立即投递
              </el-button>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 分页 -->
      <div class="pagination-container" v-if="pagination.total > 0">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 投递对话框 -->
    <ApplyModal v-model="applyModalVisible" :job-info="selectedJob" @success="loadJobList" />

    <el-dialog v-model="detailVisible" title="岗位详情" width="700px">
      <el-descriptions :column="1" border v-if="viewingJob">
        <el-descriptions-item label="岗位名称">{{ viewingJob.title }}</el-descriptions-item>
        <el-descriptions-item label="公司名称">{{ viewingJob.companyName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="工作地点">{{ viewingJob.location || '-' }}</el-descriptions-item>
        <el-descriptions-item label="薪资范围">{{ viewingJob.salaryRange || '面议' }}</el-descriptions-item>
        <el-descriptions-item label="岗位要求">{{ viewingJob.requirements || '-' }}</el-descriptions-item>
        <el-descriptions-item label="岗位描述">{{ viewingJob.description || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Location, Money } from '@element-plus/icons-vue'
import { getAllJobs, type Job } from '../api/job'
import { useUserStore } from '../stores/user'
import ApplyModal from './job/ApplyModal.vue'

const userStore = useUserStore()
const loading = ref(false)
const jobList = ref<Job[]>([])
const applyModalVisible = ref(false)
const selectedJob = ref<Job>({} as Job)
const detailVisible = ref(false)
const viewingJob = ref<Job | null>(null)

const searchForm = reactive({
  title: '',
  location: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

// 加载岗位列表
const loadJobList = async () => {
  loading.value = true
  try {
    const params: any = {
      page: pagination.page,
      pageSize: pagination.pageSize
    }
    
    if (searchForm.title) {
      params.title = searchForm.title
    }
    if (searchForm.location) {
      params.location = searchForm.location
    }

    const response: any = await getAllJobs(params)
    
    if (response.code === 200) {
      jobList.value = response.data.list || []
      pagination.total = response.data.total || 0
    } else {
      ElMessage.error(response.message || '获取岗位列表失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取岗位列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  loadJobList()
}

// 重置
const handleReset = () => {
  searchForm.title = ''
  searchForm.location = ''
  handleSearch()
}

// 分页大小改变
const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  pagination.page = 1
  loadJobList()
}

// 页码改变
const handlePageChange = (page: number) => {
  pagination.page = page
  loadJobList()
}

// 查看岗位详情
const handleViewJob = (job: Job) => {
  viewingJob.value = {
    ...job,
    salaryRange: job.salaryRange || formatSalary(job)
  }
  detailVisible.value = true
}

// 投递岗位
const handleApply = (jobItem: Job) => {
  if (userStore.role !== 'student') {
    ElMessage.warning('只有学生用户才能投递岗位')
    return
  }
  selectedJob.value = jobItem
  applyModalVisible.value = true
}

// 格式化时间
const formatTime = (time: string | undefined) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleDateString('zh-CN')
}

const formatSalary = (job: Job) => {
  if (job.salaryMin || job.salaryMax) {
    return `${job.salaryMin ?? ''}${job.salaryMin && job.salaryMax ? '-' : ''}${job.salaryMax ?? ''}k`
  }
  return '面议'
}

onMounted(() => {
  loadJobList()
})
</script>

<style scoped>
.jobs-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-bar {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.job-list {
  min-height: 400px;
}

.job-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.job-card {
  border-radius: 10px;
  border: 1px solid #E8E8E8;
  transition: all 0.3s;
}

.job-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 6px 20px rgba(254, 145, 86, 0.2);
  border-color: #00d7c6;
}

.job-content {
  padding: 10px 0;
}

.job-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.job-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #2C3E50;
  transition: color 0.3s;
}

.job-card:hover .job-title {
  color: #00d7c6;
}

.job-info {
  display: flex;
  gap: 20px;
  margin-bottom: 15px;
  color: #909399;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 5px;
}

.job-desc {
  color: #606266;
  line-height: 1.6;
  margin-bottom: 15px;
}

.job-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
}

.job-time {
  color: #909399;
  font-size: 14px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>

