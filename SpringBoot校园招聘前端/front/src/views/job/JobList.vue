<template>
  <div class="job-list-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h2>岗位列表</h2>
          <el-button
            v-if="userStore.role === 'company' || userStore.role === 'admin'"
            type="primary"
            @click="handleCreate"
          >
            <el-icon><Plus /></el-icon>
            发布岗位
          </el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="岗位标题">
          <el-input
            v-model="searchForm.title"
            placeholder="请输入岗位标题"
            clearable
            @clear="handleSearch"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="工作地点">
          <el-input
            v-model="searchForm.location"
            placeholder="请输入工作地点"
            clearable
            @clear="handleSearch"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 岗位列表表格 -->
      <el-table
        v-loading="loading"
        :data="jobList"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="title" label="岗位标题" min-width="150" />
        <el-table-column prop="salaryRange" label="薪资范围" width="150" />
        <el-table-column prop="location" label="工作地点" width="120" />
        <el-table-column prop="requirements" label="岗位要求" min-width="200" show-overflow-tooltip />
        <el-table-column prop="companyName" label="公司名称" width="150" v-if="userStore.role !== 'company'" />
        <el-table-column prop="createTime" label="发布时间" width="180" />
        <el-table-column label="操作" :width="userStore.role === 'student' ? '150' : '180'" fixed="right">
          <template #default="scope">
            <el-button
              v-if="userStore.role === 'company' || userStore.role === 'admin'"
              type="primary"
              link
              size="small"
              @click="handleEdit(scope.row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="userStore.role === 'company' || userStore.role === 'admin'"
              type="danger"
              link
              size="small"
              @click="handleDelete(scope.row)"
            >
              删除
            </el-button>
            <el-button
              v-if="userStore.role === 'student'"
              type="primary"
              link
              size="small"
              @click="handleApply(scope.row)"
            >
              投递
            </el-button>
            <el-button
              type="info"
              link
              size="small"
              @click="handleView(scope.row)"
            >
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页组件 -->
      <div class="pagination-container">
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

    <ApplyModal
      v-model="applyModalVisible"
      :job-info="selectedJob"
      @success="handleApplySuccess"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { useUserStore } from '../../stores/user'
import { getAllJobs, getMyJobs, deleteJob, type Job } from '../../api/job'
import ApplyModal from './ApplyModal.vue'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const jobList = ref<Job[]>([])
const applyModalVisible = ref(false)
const selectedJob = ref<Job>({} as Job)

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
    // 企业：只管理自己发布的岗位；管理员：使用公共岗位列表（可按需后续扩展为“全量岗位管理”接口）
    if (userStore.role === 'company') {
      const res: any = await getMyJobs()
      if (res.code === 200) {
        const all: Job[] = res.data || []
        const filtered = all.filter(item => {
          const okTitle = !searchForm.title || (item.title || '').includes(searchForm.title)
          const okLoc = !searchForm.location || (item.location || '').includes(searchForm.location)
          return okTitle && okLoc
        })
        pagination.total = filtered.length
        const start = (pagination.page - 1) * pagination.pageSize
        jobList.value = filtered.slice(start, start + pagination.pageSize)
      } else {
        ElMessage.error(res.message || '获取岗位列表失败')
      }
    } else {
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

// 重置搜索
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

// 创建岗位
const handleCreate = () => {
  router.push('/job-form')
}

// 编辑岗位
const handleEdit = (row: Job) => {
  router.push({
    path: '/job-form',
    query: { id: row.id }
  })
}

// 删除岗位
const handleDelete = (row: Job) => {
  ElMessageBox.confirm(
    `确定要删除岗位"${row.title}"吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  )
    .then(async () => {
      try {
        const response: any = await deleteJob(row.id!)
        if (response.code === 200) {
          ElMessage.success('删除成功')
          loadJobList()
        } else {
          ElMessage.error(response.message || '删除失败')
        }
      } catch (error: any) {
        ElMessage.error(error.message || '删除失败')
      }
    })
    .catch(() => {})
}

// 查看详情
const handleView = (row: Job) => {
  router.push({
    path: '/job-detail',
    query: { id: row.id }
  })
}

// 投递岗位
const handleApply = (row: Job) => {
  selectedJob.value = row
  applyModalVisible.value = true
}

// 投递成功
const handleApplySuccess = () => {
  // 可以在这里刷新列表或显示提示
  ElMessage.success('投递成功！')
}

onMounted(() => {
  loadJobList()
})
</script>

<style scoped>
.job-list-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>

