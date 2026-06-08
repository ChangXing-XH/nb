 <template>
  <div class="profile-container">
    <el-card>
      <template #header>
        <div class="header">
          <h2>个人中心</h2>
          <span class="role-tag">{{ roleLabel }}</span>
        </div>
      </template>

      <el-row :gutter="24">
        <el-col :span="6">
          <div class="avatar-block">
            <el-avatar :size="96" :src="profileAvatarUrl">
              {{ userStore.userInfo?.username?.[0] ||  '用' }}
            </el-avatar>
            <el-upload
              class="avatar-uploader"
              :show-file-list="false"
              :auto-upload="false"
              :before-upload="beforeAvatarUpload"
              @change="onSelectFile"
            >
              <el-button size="small" type="primary">更换头像</el-button>
            </el-upload>
            <p class="avatar-tip">支持 jpg / png / jpeg，≤ 2MB</p>
          </div>
        </el-col>
        <el-col :span="18">
          <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules" label-width="90px">
            <el-form-item label="用户名">
              <el-input :model-value="userStore.userInfo?.username || ''" disabled />
            </el-form-item>
            <el-form-item label="姓名" prop="name">
              <el-input v-model="profileForm.name" placeholder="请输入姓名" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="电话" prop="phone">
              <el-input v-model="profileForm.phone" placeholder="请输入电话" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="handleSaveProfile">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage, type FormInstance, type FormRules, type UploadFile } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { uploadAvatar, updateProfile } from '@/api/profile'
import { resolveAssetUrl } from '@/utils/asset'

const userStore = useUserStore()
const profileFormRef = ref<FormInstance>()
const saving = ref(false)
const profileForm = reactive({
  name: '',
  email: '',
  phone: ''
})
const profileRules: FormRules = {
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

watch(
  () => userStore.userInfo,
  (info) => {
    profileForm.name = info?.name || ''
    profileForm.email = info?.email || ''
    profileForm.phone = info?.phone || ''
  },
  { immediate: true, deep: true }
)

const roleLabel = computed(() => {
  const role = userStore.role
  if (role === 'student') return '学生'
  if (role === 'company') return '企业'
  if (role === 'admin') return '管理员'
  return '用户'
})
const profileAvatarUrl = computed(() => resolveAssetUrl(userStore.userInfo?.avatarUrl))

const beforeAvatarUpload = (file: File) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB')
    return false
  }
  return true
}

const onSelectFile = async (upload: { raw: File } | UploadFile) => {
  const raw = (upload as any).raw as File
  if (!beforeAvatarUpload(raw)) return
  try {
    const res: any = await uploadAvatar(raw)
    const url = res.data?.avatarUrl
    if (url) {
      // 更新 Pinia 中的用户信息（setup store 已解包 ref，可直接赋值）
      userStore.userInfo = {
        ...(userStore.userInfo || {}),
        avatarUrl: url
      }
      // 同步存储
      const saved = localStorage.getItem('userInfo') || sessionStorage.getItem('userInfo')
      if (saved) {
        const obj = JSON.parse(saved)
        obj.avatarUrl = url
        if (localStorage.getItem('userInfo')) {
          localStorage.setItem('userInfo', JSON.stringify(obj))
        } else {
          sessionStorage.setItem('userInfo', JSON.stringify(obj))
        }
      }
      ElMessage.success('头像更新成功')
    } else {
      ElMessage.error('头像上传成功但未返回URL')
    }
  } catch (e: any) {
    ElMessage.error(e.message || '头像上传失败')
  }
}

const handleSaveProfile = async () => {
  if (!profileFormRef.value) return
  const valid = await profileFormRef.value.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    const res: any = await updateProfile({
      name: profileForm.name || undefined,
      email: profileForm.email || undefined,
      phone: profileForm.phone || undefined
    })
    const info = res.data
    userStore.userInfo = {
      ...(userStore.userInfo || {}),
      ...info
    }
    if (localStorage.getItem('userInfo')) {
      localStorage.setItem('userInfo', JSON.stringify(userStore.userInfo))
    } else if (sessionStorage.getItem('userInfo')) {
      sessionStorage.setItem('userInfo', JSON.stringify(userStore.userInfo))
    }
    ElMessage.success('个人信息更新成功')
  } catch (e: any) {
    ElMessage.error(e.message || '个人信息更新失败')
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.profile-container {
  padding: 0;
}
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.role-tag {
  font-size: 13px;
  color: #909399;
}
.avatar-block {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}
.avatar-uploader {
  margin-top: 8px;
}
.avatar-tip {
  font-size: 12px;
  color: #909399;
}
</style>


