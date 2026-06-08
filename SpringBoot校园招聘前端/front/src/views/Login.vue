<template>
  <div class="login-container">
    <div class="page-title">
      <h1 class="brand-title">校园招聘管理系统</h1>
      <p class="brand-subtitle">让学生和企业在这里高效双向奔赴</p>
    </div>
    <div class="login-wrapper">
      <el-card class="login-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <h2>账号登录</h2>
          </div>
        </template>
      
      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        label-width="80px"
        @submit.prevent="handleLogin"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            clearable
            prefix-icon="User"
          />
        </el-form-item>
        
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            show-password
            prefix-icon="Lock"
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        
        <el-form-item>
          <div class="form-options">
            <el-checkbox v-model="loginForm.rememberMe">记住我</el-checkbox>
            <el-link type="primary" :underline="false" @click="handleForgotPassword">
              忘记密码？
            </el-link>
          </div>
        </el-form-item>
        
        <el-form-item>
          <el-button
            type="primary"
            :loading="loading"
            @click="handleLogin"
            style="width: 100%"
          >
            登录
          </el-button>
        </el-form-item>
        
        <el-form-item>
          <div class="register-link">
            <span>还没有账号？</span>
            <el-link type="primary" :underline="false" @click="goToRegister">
              立即注册
            </el-link>
          </div>
        </el-form-item>
      </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { useUserStore } from '../stores/user'
import request from '../utils/request'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref<FormInstance>()
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: '',
  rememberMe: false
})

const loginRules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const response: any = await request.post('/auth/login', {
          username: loginForm.username,
          password: loginForm.password
        })
        
        if (response.code === 200) {
          // 保存token和用户信息
          const token = response.data.token
          const userInfo = response.data.userInfo
          
          await userStore.login(token, userInfo, loginForm.rememberMe)
          
          ElMessage.success('登录成功')
          router.push('/home')
        } else {
          ElMessage.error(response.message || '登录失败')
        }
      } catch (error: any) {
        ElMessage.error(error.message || '登录失败，请检查网络连接')
      } finally {
        loading.value = false
      }
    }
  })
}

const handleForgotPassword = () => {
  ElMessage.info('忘记密码功能开发中...')
}

const goToRegister = () => {
  router.push('/register')
}
</script>

<style scoped>
.login-container {
  display: flex;
  flex-direction: column;
  justify-content: flex-start;
  align-items: center;
  min-height: 100vh;
  background:url('/src/assets/zp.jpg')no-repeat center center;
  padding: 32px 20px 20px;
  background-size: 100% 100%;
}

.page-title {
  text-align: center;
  color: #ffffff;
  margin-bottom: 28px;
}

.login-wrapper {
  width: 100%;
  max-width: 460px;
}

.brand-title {
  font-size: 40px;
  margin: 0 0 8px;
  letter-spacing: 2px;
}

.brand-subtitle {
  font-size: 18px;
  margin: 0;
  opacity: 0.9;
}

.login-card {
  width: 100%;
  border-radius: 12px;
  backdrop-filter: blur(2px);
}

.card-header {
  text-align: center;
}

.card-header h2 {
  margin: 0;
  color: #333;
  font-weight: 600;
}

.form-options {
  display: flex;
  justify-content: space-between;
  width: 100%;
}

.register-link {
  text-align: center;
  width: 100%;
  color: #606266;
  font-size: 14px;
}

.register-link span {
  margin-right: 8px;
}

@media (max-width: 768px) {
  .brand-title {
    font-size: 32px;
  }
  .brand-subtitle {
    font-size: 15px;
  }
}
</style>

