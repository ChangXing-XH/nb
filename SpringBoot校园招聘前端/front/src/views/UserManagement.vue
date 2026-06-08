<template>
  <div class="user-management-container">
    <el-card class="boss-card" shadow="never">
      <template #header>
        <div class="header">
          <div class="title-wrap">
            <h2>用户管理</h2>
            <p>管理员可进行用户查询、创建、角色调整和删除操作</p>
          </div>
          <div class="filters">
            <el-select v-model="filters.role" placeholder="按角色筛选" clearable style="width: 140px" @change="loadUsers">
              <el-option label="学生" value="student" />
              <el-option label="企业" value="company" />
              <el-option label="管理员" value="admin" />
            </el-select>
            <el-input
              v-model="filters.keyword"
              placeholder="用户名/姓名/邮箱"
              clearable
              style="width: 200px"
              @keyup.enter="loadUsers"
            >
              <template #append>
                <el-button @click="loadUsers">查询</el-button>
              </template>
            </el-input>
            <el-button type="primary" class="btn-boss-primary" @click="openCreateDialog">
              新建用户
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="users" v-loading="loading" stripe border class="boss-table">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="140" />
        <el-table-column prop="name" label="姓名" width="140" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="phone" label="电话" width="140" />
        <el-table-column prop="role" label="角色" width="140">
          <template #default="{ row }">
            <el-tag :type="roleTagType(row.role)">{{ roleLabel(row.role) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-select
              v-model="row.role"
              placeholder="选择角色"
              style="width: 140px; margin-right: 8px"
              @change="handleRoleChange(row, $event)"
            >
              <el-option label="学生" value="student" />
              <el-option label="企业" value="company" />
              <el-option label="管理员" value="admin" />
            </el-select>
            <el-popconfirm
              title="确认删除该用户吗？将同时删除其关联的岗位/简历/投递记录"
              @confirm="handleDelete(row)"
            >
              <template #reference>
                <el-button type="danger" link :disabled="isCurrentUser(row)">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <div class="footer">
        <span>共 {{ total }} 条</span>
        <el-button type="primary" text @click="loadUsers">刷新</el-button>
      </div>
    </el-card>

    <el-dialog v-model="createDialogVisible" title="新建用户" width="520px" destroy-on-close>
      <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-width="90px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="createForm.username" maxlength="30" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="createForm.password" type="password" show-password maxlength="50" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="createForm.name" maxlength="30" placeholder="可选，默认同用户名" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="createForm.role" style="width: 100%">
            <el-option label="学生" value="student" />
            <el-option label="企业" value="company" />
            <el-option label="管理员" value="admin" />
          </el-select>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="createForm.email" maxlength="100" placeholder="可选" />
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="createForm.phone" maxlength="20" placeholder="可选" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="createLoading" class="btn-boss-primary" @click="handleCreateUser">
          确认创建
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { fetchUsers, createUser, updateUserRole, deleteUser, type UserItem } from '@/api/admin'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const loading = ref(false)
const users = ref<UserItem[]>([])
const total = ref(0)
const createDialogVisible = ref(false)
const createLoading = ref(false)
const createFormRef = ref<FormInstance>()
const filters = reactive({
  role: '',
  keyword: ''
})
const createForm = reactive({
  username: '',
  password: '',
  name: '',
  role: 'student' as 'student' | 'company' | 'admin',
  email: '',
  phone: ''
})
const createRules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

const roleLabel = (role: string) => {
  const map: Record<string, string> = {
    student: '学生',
    company: '企业',
    admin: '管理员'
  }
  return map[role] || role
}

const roleTagType = (role: string) => {
  const map: Record<string, string> = {
    admin: 'danger',
    company: 'warning',
    student: 'success'
  }
  return map[role] || 'info'
}

const loadUsers = async () => {
  loading.value = true
  try {
    const res: any = await fetchUsers({
      role: filters.role,
      keyword: filters.keyword
    })
    users.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e: any) {
    ElMessage.error(e.message || '获取用户列表失败')
  } finally {
    loading.value = false
  }
}

const handleChangeRole = async (row: UserItem, role: string) => {
  try {
    await updateUserRole(row.id, role)
    ElMessage.success('角色更新成功')
    loadUsers()
  } catch (e: any) {
    ElMessage.error(e.message || '更新失败')
    loadUsers()
  }
}

const handleRoleChange = (row: UserItem, role: string) => {
  handleChangeRole(row, role)
}

const resetCreateForm = () => {
  createForm.username = ''
  createForm.password = ''
  createForm.name = ''
  createForm.role = 'student'
  createForm.email = ''
  createForm.phone = ''
}

const openCreateDialog = () => {
  resetCreateForm()
  createDialogVisible.value = true
}

const handleCreateUser = async () => {
  if (!createFormRef.value) return
  const valid = await createFormRef.value.validate().catch(() => false)
  if (!valid) return

  createLoading.value = true
  try {
    await createUser({
      username: createForm.username.trim(),
      password: createForm.password,
      role: createForm.role,
      name: createForm.name.trim() || undefined,
      email: createForm.email.trim() || undefined,
      phone: createForm.phone.trim() || undefined
    })
    ElMessage.success('用户创建成功')
    createDialogVisible.value = false
    loadUsers()
  } catch (e: any) {
    ElMessage.error(e.message || '创建失败')
  } finally {
    createLoading.value = false
  }
}

const isCurrentUser = (row: UserItem) => {
  const currentId = userStore.userInfo?.id
  return currentId != null && Number(currentId) === Number(row.id)
}

const handleDelete = async (row: UserItem) => {
  if (isCurrentUser(row)) {
    ElMessage.warning('不能删除当前登录账号')
    return
  }
  try {
    await deleteUser(row.id)
    ElMessage.success('删除成功')
    loadUsers()
  } catch (e: any) {
    ElMessage.error(e.message || '删除失败')
  }
}

onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
.user-management-container {
  padding: 0;
}
.boss-card {
  border-radius: 12px;
  border: 1px solid #eaeef5;
}
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}
.title-wrap h2 {
  margin: 0;
  font-size: 22px;
  color: #1f2d3d;
}
.title-wrap p {
  margin: 6px 0 0;
  color: #8a94a6;
  font-size: 13px;
}
.filters {
  display: flex;
  gap: 12px;
  align-items: center;
}
.boss-table :deep(.el-table__header th) {
  background: #f7f9fc;
  color: #3d4a5d;
}
.footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  color: #909399;
}
.btn-boss-primary {
  border-radius: 8px;
}
</style>

