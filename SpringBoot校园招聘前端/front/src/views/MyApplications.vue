<template>
  <div class="applications-container">
    <el-card>
      <template #header>
        <h2>我的投递</h2>
      </template>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchForm.status"
          placeholder="筛选状态"
          clearable
          style="width: 200px; margin-right: 10px"
        >
          <template #prepend>状态</template>
        </el-input>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>

      <!-- 投递列表 -->
      <el-table :data="applicationList" v-loading="loading" style="margin-top: 20px">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="job.title" label="岗位名称" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="投递时间" width="180">
          <template #default="{ row }">
            {{ row.applyTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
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

    <el-dialog v-model="detailVisible" title="投递详情" width="680px">
      <el-descriptions :column="1" border v-if="currentApplication">
        <el-descriptions-item label="投递ID">{{ currentApplication.id }}</el-descriptions-item>
        <el-descriptions-item label="岗位名称">{{ currentApplication.job?.title || '-' }}</el-descriptions-item>
        <el-descriptions-item label="投递状态">{{ getStatusText(currentApplication.status || '-') }}</el-descriptions-item>
        <el-descriptions-item label="投递时间">{{ currentApplication.applyTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="工作地点">{{ currentApplication.job?.location || '-' }}</el-descriptions-item>
        <el-descriptions-item label="岗位要求">{{ currentApplication.job?.requirements || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ currentApplication.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyApplications, type Application } from '../api/application'

const loading = ref(false)
const applicationList = ref<Application[]>([])
const detailVisible = ref(false)
const currentApplication = ref<Application | null>(null)

const searchForm = reactive({
  status: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

// 加载投递列表
const loadApplications = async () => {
  loading.value = true
  try {
    const params: any = {
      page: pagination.page,
      pageSize: pagination.pageSize
    }
    
    if (searchForm.status) {
      params.status = searchForm.status
    }

    const response: any = await getMyApplications(params)
    
    if (response.code === 200) {
      applicationList.value = response.data.records || []
      pagination.total = response.data.total || 0
    } else {
      ElMessage.error(response.message || '获取投递列表失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取投递列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  loadApplications()
}

// 重置
const handleReset = () => {
  searchForm.status = ''
  handleSearch()
}

// 分页大小改变
const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  pagination.page = 1
  loadApplications()
}

// 页码改变
const handlePageChange = (page: number) => {
  pagination.page = page
  loadApplications()
}

// 获取状态文本
const getStatusText = (status: string) => {
  const statusMap: Record<string, string> = {
    pending: '待处理',
    approved: '已通过',
    rejected: '已拒绝',
    interviewed: '已面试',
    offered: '已录用'
  }
  return statusMap[status] || status
}

// 获取状态类型
const getStatusType = (status: string) => {
  const typeMap: Record<string, string> = {
    pending: 'info',
    approved: 'success',
    rejected: 'danger',
    interviewed: 'warning',
    offered: 'success'
  }
  return typeMap[status] || 'info'
}

// 查看详情
const handleView = (application: Application) => {
  currentApplication.value = application
  detailVisible.value = true
}

onMounted(() => {
  loadApplications()
})
</script>

<style scoped>
.applications-container {
  padding: 0;
}

.search-bar {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>

