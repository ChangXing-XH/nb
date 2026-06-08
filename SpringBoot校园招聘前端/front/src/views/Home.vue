<template>
  <div class="home-container">
    <!-- 欢迎面板 -->
    <el-card class="welcome-card" shadow="hover">
      <div class="welcome-content">
        <div class="welcome-text">
          <h2>欢迎回来，{{ userStore.userInfo?.username || '用户' }}！</h2>
          <p class="current-time">{{ currentTime }}</p>
        </div>
        <el-avatar :size="80" :src="avatarUrl">
          <el-icon><User /></el-icon>
        </el-avatar>
      </div>
    </el-card>

    <!-- 快捷入口卡片 -->
    <el-row :gutter="20" class="quick-actions">
      <!-- 学生快捷入口 -->
      <template v-if="userStore.role === 'student'">
        <el-col :span="12">
          <el-card shadow="hover" class="action-card" @click="goToJobs">
            <div class="card-content">
              <el-icon class="card-icon" :size="40" style="color: #FE9156"><Briefcase /></el-icon>
              <div class="card-info">
                <h3>热门岗位推荐</h3>
                <p>查看最新热门岗位</p>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card shadow="hover" class="action-card" @click="goToJobFair">
            <div class="card-content">
              <el-icon class="card-icon" :size="40" style="color: #FE9156"><Calendar /></el-icon>
              <div class="card-info">
                <h3>近期招聘会</h3>
                <p>查看即将举办的招聘会</p>
              </div>
            </div>
          </el-card>
        </el-col>
      </template>

      <!-- 企业快捷入口 -->
      <template v-else-if="userStore.role === 'company'">
        <el-col :span="12">
          <el-card shadow="hover" class="action-card" @click="goToResumes">
            <div class="card-content">
              <el-icon class="card-icon" :size="40" style="color: #FE9156"><DocumentCopy /></el-icon>
              <div class="card-info">
                <h3>待处理简历</h3>
                <p class="count-text">{{ pendingResumes }} 份待处理</p>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card shadow="hover" class="action-card" @click="goToNewApplications">
            <div class="card-content">
              <el-icon class="card-icon" :size="40" style="color: #FE9156"><Bell /></el-icon>
              <div class="card-info">
                <h3>新投递提醒</h3>
                <p class="count-text">{{ newApplications }} 份新投递</p>
              </div>
            </div>
          </el-card>
        </el-col>
      </template>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, onActivated, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { resolveAssetUrl } from '../utils/asset'
import { getCompanyApplicationSummary } from '../api/application'
import {
  User,
  Briefcase,
  Calendar,
  DocumentCopy,
  Bell
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const currentTime = ref('')
const avatarUrl = computed(() => resolveAssetUrl(userStore.userInfo?.avatarUrl))
const pendingResumes = ref(0)
const newApplications = ref(0)

let timeInterval: number | null = null

// 更新当前时间
const updateTime = () => {
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  const hours = String(now.getHours()).padStart(2, '0')
  const minutes = String(now.getMinutes()).padStart(2, '0')
  const seconds = String(now.getSeconds()).padStart(2, '0')
  
  currentTime.value = `${year}年${month}月${day}日 ${hours}:${minutes}:${seconds}`
}

// 加载企业端统计数据（仅统计待处理投递）
const loadData = async () => {
  if (userStore.role !== 'company') return
  try {
    const res: any = await getCompanyApplicationSummary()
    if (res.code === 200 && res.data) {
      pendingResumes.value = Number(res.data.pendingCount || 0)
      newApplications.value = Number(res.data.recentPendingCount || 0)
    }
  } catch {
    pendingResumes.value = 0
    newApplications.value = 0
  }
}

const goToJobs = () => {
  router.push('/jobs')
}

const goToJobFair = () => {
  router.push('/job-fair')
}

const goToResumes = () => {
  router.push('/received-resumes')
}

const goToNewApplications = () => {
  router.push('/received-resumes')
}

onMounted(() => {
  updateTime()
  timeInterval = window.setInterval(updateTime, 1000)
  loadData()
})

onActivated(() => {
  loadData()
})

onUnmounted(() => {
  if (timeInterval) {
    clearInterval(timeInterval)
  }
})
</script>

<style scoped>
.home-container {
  padding: 0;
}

.welcome-card {
  margin-bottom: 20px;
  border-radius: 12px;
  background: linear-gradient(135deg, rgba(254, 145, 86, 0.05) 0%, rgba(255, 107, 53, 0.05) 100%);
  border: 1px solid rgba(254, 145, 86, 0.2);
}

.welcome-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.welcome-text h2 {
  margin: 0 0 10px 0;
  color: #303133;
  font-size: 24px;
}

.current-time {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.quick-actions {
  margin-bottom: 20px;
}

.action-card {
  cursor: pointer;
  transition: all 0.3s;
  height: 120px;
}

.action-card {
  border-radius: 10px;
  border: 1px solid #E8E8E8;
}

.action-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 20px rgba(254, 145, 86, 0.2);
  border-color: #00d7c6;
}

.card-content {
  display: flex;
  align-items: center;
  height: 100%;
}

.card-icon {
  margin-right: 20px;
}

.card-info h3 {
  margin: 0 0 8px 0;
  color: #303133;
  font-size: 18px;
}

.card-info p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.count-text {
  color: #00d7c6 !important;
  font-weight: 600;
  font-size: 16px !important;
}

.card-header {
  font-weight: 600;
  color: #303133;
}
</style>
