<template>
  <div class="resumes-container">
    <el-card>
      <template #header>
        <h2>收到的简历</h2>
      </template>

      <!-- 简历列表 -->
      <el-table :data="applicationList" v-loading="loading" style="margin-top: 20px">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="job.title" label="岗位名称" />
        <el-table-column label="学生" width="180">
          <template #default="{ row }">
            {{ row.student?.name || row.student?.username || row.studentId || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applyTime" label="投递时间" width="180" />
        <el-table-column label="操作" width="250">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewResume(row)">查看简历</el-button>
            <el-button type="success" link @click="handleApprove(row)" v-if="row.status === 'pending'">通过</el-button>
            <el-button type="danger" link @click="handleReject(row)" v-if="row.status === 'pending'">拒绝</el-button>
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

    <el-dialog v-model="resumeDetailVisible" title="简历详情" width="860px">
      <el-descriptions :column="1" border v-if="currentApplication">
        <el-descriptions-item label="投递ID">{{ currentApplication.id }}</el-descriptions-item>
        <el-descriptions-item label="岗位名称">{{ currentApplication.job?.title || '-' }}</el-descriptions-item>
        <el-descriptions-item label="投递状态">{{ getStatusText(currentApplication.status || '-') }}</el-descriptions-item>
        <el-descriptions-item label="投递时间">{{ currentApplication.applyTime || '-' }}</el-descriptions-item>

        <el-descriptions-item label="学生姓名">{{ currentApplication.student?.name || '-' }}</el-descriptions-item>
        <el-descriptions-item label="学生账号">{{ currentApplication.student?.username || '-' }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ currentApplication.student?.email || '-' }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ currentApplication.student?.phone || '-' }}</el-descriptions-item>

        <el-descriptions-item label="学历">{{ currentApplication.resume?.education || '-' }}</el-descriptions-item>
        <el-descriptions-item label="学校">{{ currentApplication.resume?.school || '-' }}</el-descriptions-item>
        <el-descriptions-item label="专业">{{ currentApplication.resume?.major || '-' }}</el-descriptions-item>
        <el-descriptions-item label="技能">{{ currentApplication.resume?.skills || '-' }}</el-descriptions-item>
        <el-descriptions-item label="经历">{{ currentApplication.resume?.experience || '-' }}</el-descriptions-item>
        <el-descriptions-item label="自我介绍">{{ currentApplication.resume?.selfIntroduction || '-' }}</el-descriptions-item>
        <el-descriptions-item label="附件">
          <el-link
            v-if="currentApplication.resume?.attachmentUrl"
            :href="currentApplication.resume.attachmentUrl"
            target="_blank"
            type="primary"
          >
            查看简历附件
          </el-link>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="备注">{{ currentApplication.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-empty v-else description="暂无简历数据" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getReceivedResumes, updateApplicationStatus, type Application } from '../api/application'

const loading = ref(false)
const applicationList = ref<Application[]>([])
const resumeDetailVisible = ref(false)
const currentApplication = ref<Application | null>(null)

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

// 加载收到的简历列表
const loadApplications = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      pageSize: pagination.pageSize
    }

    const response: any = await getReceivedResumes(params)
    
    if (response.code === 200) {
      applicationList.value = response.data.records || []
      pagination.total = response.data.total || 0
    } else {
      ElMessage.error(response.message || '获取简历列表失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取简历列表失败')
  } finally {
    loading.value = false
  }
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

// 查看简历
const handleViewResume = (application: Application) => {
  currentApplication.value = application
  resumeDetailVisible.value = true
}

// 通过
const handleApprove = (row: Application) => {
  ElMessageBox.confirm('确定要通过该简历吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response: any = await updateApplicationStatus(row.id!, 'approved')
      if (response.code === 200) {
        ElMessage.success('操作成功')
        loadApplications()
      } else {
        ElMessage.error(response.message || '操作失败')
      }
    } catch (error: any) {
      ElMessage.error(error.message || '操作失败')
    }
  }).catch(() => {})
}

// 拒绝
const handleReject = (row: Application) => {
  ElMessageBox.prompt('请输入拒绝原因', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputType: 'textarea'
  }).then(async ({ value }) => {
    try {
      const response: any = await updateApplicationStatus(row.id!, 'rejected', value)
      if (response.code === 200) {
        ElMessage.success('操作成功')
        loadApplications()
      } else {
        ElMessage.error(response.message || '操作失败')
      }
    } catch (error: any) {
      ElMessage.error(error.message || '操作失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  loadApplications()
})
</script>

<style scoped>
.resumes-container {
  padding: 0;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>

