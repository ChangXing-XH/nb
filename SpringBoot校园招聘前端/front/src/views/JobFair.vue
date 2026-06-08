<template>
  <div class="job-fair-container">
    <el-card class="boss-card" shadow="never">
      <template #header>
        <div class="header">
          <div>
            <h2>招聘会管理</h2>
            <p>支持活动创建、发布状态管理与报名容量控制</p>
          </div>
          <el-button
            v-if="canManage"
            type="primary"
            class="btn-boss-primary"
            @click="openCreateDialog"
          >
            新建招聘会
          </el-button>
        </div>
      </template>

      <el-table :data="jobFairList" stripe border>
        <el-table-column prop="name" label="活动名称" min-width="180" />
        <el-table-column prop="fairDate" label="举办日期" width="140" />
        <el-table-column prop="location" label="地点" min-width="180" />
        <el-table-column prop="capacity" label="容量" width="100" />
        <el-table-column prop="companyCount" label="参会企业" width="110" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'published' ? 'success' : 'info'">
              {{ row.status === 'published' ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column v-if="canManage" label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="editItem(row)">编辑</el-button>
            <el-button link type="success" @click="toggleStatus(row)">
              {{ row.status === 'published' ? '下线' : '发布' }}
            </el-button>
            <el-popconfirm title="确认删除该招聘会吗？" @confirm="removeItem(row.id)">
              <template #reference>
                <el-button link type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑招聘会' : '新建招聘会'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="活动名称" prop="name">
          <el-input v-model="form.name" maxlength="60" />
        </el-form-item>
        <el-form-item label="举办日期" prop="fairDate">
          <el-date-picker v-model="form.fairDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="举办地点" prop="location">
          <el-input v-model="form.location" maxlength="100" />
        </el-form-item>
        <el-form-item label="容量" prop="capacity">
          <el-input-number v-model="form.capacity" :min="1" :max="20000" style="width: 100%" />
        </el-form-item>
        <el-form-item label="参会企业" prop="companyCount">
          <el-input-number v-model="form.companyCount" :min="0" :max="20000" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" class="btn-boss-primary" @click="saveItem">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { getJobFairs, createJobFair, updateJobFair, deleteJobFair, type JobFairItem } from '../api/jobFair'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const canManage = userStore.role === 'admin'
const formRef = ref<FormInstance>()
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const jobFairList = ref<JobFairItem[]>([])
const form = reactive({
  name: '',
  fairDate: '',
  location: '',
  capacity: 300,
  companyCount: 0,
  status: 'draft' as 'draft' | 'published'
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  fairDate: [{ required: true, message: '请选择举办日期', trigger: 'change' }],
  location: [{ required: true, message: '请输入举办地点', trigger: 'blur' }]
}

const loadList = async () => {
  try {
    const res: any = await getJobFairs()
    jobFairList.value = res.data || []
  } catch (e: any) {
    ElMessage.error(e.message || '获取招聘会列表失败')
  }
}

const resetForm = () => {
  form.name = ''
  form.fairDate = ''
  form.location = ''
  form.capacity = 300
  form.companyCount = 0
  form.status = 'draft'
}

const openCreateDialog = () => {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

const editItem = (item: JobFairItem) => {
  editingId.value = item.id || null
  form.name = item.name
  form.fairDate = item.fairDate
  form.location = item.location
  form.capacity = item.capacity
  form.companyCount = item.companyCount
  form.status = item.status
  dialogVisible.value = true
}

const saveItem = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  try {
    if (editingId.value) {
      await updateJobFair(editingId.value, { ...form })
      ElMessage.success('招聘会已更新')
    } else {
      await createJobFair({ ...form })
      ElMessage.success('招聘会已创建')
    }
    dialogVisible.value = false
    await loadList()
  } catch (e: any) {
    ElMessage.error(e.message || '保存失败')
  }
}

const toggleStatus = async (item: JobFairItem) => {
  if (!item.id) return
  try {
    const nextStatus = item.status === 'published' ? 'draft' : 'published'
    await updateJobFair(item.id, { ...item, status: nextStatus })
    ElMessage.success(nextStatus === 'published' ? '已发布' : '已下线')
    await loadList()
  } catch (e: any) {
    ElMessage.error(e.message || '状态更新失败')
  }
}

const removeItem = async (id: number) => {
  try {
    await deleteJobFair(id)
    ElMessage.success('删除成功')
    await loadList()
  } catch (e: any) {
    ElMessage.error(e.message || '删除失败')
  }
}

onMounted(loadList)
</script>

<style scoped>
.job-fair-container {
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
.btn-boss-primary {
  border-radius: 8px;
}
</style>

