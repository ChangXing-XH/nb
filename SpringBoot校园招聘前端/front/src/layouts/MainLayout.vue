<template>
  <el-container class="main-layout">
    <!-- 顶部导航栏 - Boss直聘风格 -->
    <el-header class="header">
      <div class="header-content">
        <div class="header-left">
          <div class="logo">
            <span class="logo-text">校园招聘</span>
          </div>

        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand" trigger="click">
            <span class="user-dropdown">
              <el-avatar :size="36" :src="avatarUrl" class="user-avatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              <span class="username">{{ userStore.userInfo?.username || '用户' }}</span>
              <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  <span>个人中心</span>
                </el-dropdown-item>
                <el-dropdown-item command="settings">
                  <el-icon><Setting /></el-icon>
                  <span>设置</span>
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  <span>退出登录</span>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </el-header>

    <el-container>

      <el-aside :width="isCollapse ? '64px' : '220px'" class="sidebar">
        <div class="collapse-btn" @click="toggleCollapse">
          <el-icon><Expand v-if="isCollapse" /><Fold v-else /></el-icon>
        </div>
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          :collapse-transition="false"
          router
          class="sidebar-menu"
        >
          <!-- 学生菜单 -->
          <template v-if="userStore.role === 'student'">
            <el-menu-item index="/home">
              <el-icon><HomeFilled /></el-icon>
              <template #title>首页</template>
            </el-menu-item>
            <el-menu-item index="/jobs">
              <el-icon><Briefcase /></el-icon>
              <template #title>岗位列表</template>
            </el-menu-item>
            <el-menu-item index="/my-applications">
              <el-icon><Document /></el-icon>
              <template #title>我的投递</template>
            </el-menu-item>
            <el-menu-item index="/resume">
              <el-icon><Files /></el-icon>
              <template #title>简历管理</template>
            </el-menu-item>
            <el-menu-item index="/job-fair">
              <el-icon><Calendar /></el-icon>
              <template #title>招聘会</template>
            </el-menu-item>
          </template>

          <!-- 企业菜单 -->
          <template v-else-if="userStore.role === 'company'">
            <el-menu-item index="/home">
              <el-icon><HomeFilled /></el-icon>
              <template #title>首页</template>
            </el-menu-item>
            <el-menu-item index="/job-list">
              <el-icon><List /></el-icon>
              <template #title>岗位管理</template>
            </el-menu-item>
            <el-menu-item index="/job-form">
              <el-icon><Plus /></el-icon>
              <template #title>发布岗位</template>
            </el-menu-item>
            <el-menu-item index="/received-resumes">
              <el-icon><DocumentCopy /></el-icon>
              <template #title>收到的简历</template>
            </el-menu-item>
            <el-menu-item index="/company-candidates">
              <el-icon><UserFilled /></el-icon>
              <template #title>通过人员</template>
            </el-menu-item>
          </template>

          <!-- 管理员菜单 -->
          <template v-else-if="userStore.role === 'admin'">
            <el-menu-item index="/home">
              <el-icon><HomeFilled /></el-icon>
              <template #title>首页</template>
            </el-menu-item>
            <el-menu-item index="/job-list">
              <el-icon><List /></el-icon>
              <template #title>岗位管理</template>
            </el-menu-item>
            <el-menu-item index="/job-fair">
              <el-icon><Calendar /></el-icon>
              <template #title>招聘会管理</template>
            </el-menu-item>
            <el-menu-item index="/user-management">
              <el-icon><UserFilled /></el-icon>
              <template #title>用户管理</template>
            </el-menu-item>
            <el-menu-item index="/dashboard">
              <el-icon><DataAnalysis /></el-icon>
              <template #title>数据统计</template>
            </el-menu-item>
            <el-menu-item index="/system-settings">
              <el-icon><Setting /></el-icon>
              <template #title>系统设置</template>
            </el-menu-item>
          </template>
        </el-menu>
      </el-aside>

      <!-- 主内容区域 -->
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  User,
  ArrowDown,
  Setting,
  SwitchButton,
  HomeFilled,
  Briefcase,
  Document,
  Files,
  Plus,
  DocumentCopy,
  Calendar,
  UserFilled,
  DataAnalysis,
  Expand,
  Fold,
  List
} from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { resolveAssetUrl } from '../utils/asset'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const isCollapse = ref(false)
const avatarUrl = computed(() => resolveAssetUrl(userStore.userInfo?.avatarUrl))

const activeMenu = computed(() => route.path)

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const handleCommand = (command: string) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'settings':
      router.push('/system-settings')
      break
    case 'logout':
      handleLogout()
      break
  }
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(() => {
      userStore.logout()
      ElMessage.success('退出登录成功')
      router.push('/login')
    })
    .catch(() => {})
}
</script>

<style scoped>
.main-layout {
  height: 100vh;
  background-color: #FAFAFA;
}

/* Boss直聘风格头部 */
.header {
  background: linear-gradient(135deg, #FE9156 0%, #FF6B35 100%);
  color: white;
  padding: 0;
  box-shadow: 0 2px 8px rgba(254, 145, 86, 0.3);
  height: 64px !important;
  line-height: 64px;
  position: relative;
  z-index: 100;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  height: 100%;
  max-width: 100%;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.logo {
  width: 120px;
  height: 40px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-text {
  font-size: 18px;
  font-weight: 700;
  color: white;
  letter-spacing: 1px;
}

.system-title {
  margin: 0;
  font-size: 22px;
  font-weight: 600;
  color: white;
  letter-spacing: 1px;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-dropdown {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: white;
  gap: 8px;
  padding: 8px 12px;
  border-radius: 6px;
  transition: background-color 0.3s;
}

.user-dropdown:hover {
  background-color: rgba(255, 255, 255, 0.15);
}

.user-avatar {
  border: 2px solid rgba(255, 255, 255, 0.5);
}

.username {
  margin: 0 4px;
  font-size: 14px;
  font-weight: 500;
}

.dropdown-icon {
  font-size: 12px;
  transition: transform 0.3s;
}

.user-dropdown:hover .dropdown-icon {
  transform: rotate(180deg);
}

/* Boss直聘风格侧边栏 */
.sidebar {
  background-color: #FFFFFF;
  transition: width 0.3s;
  position: relative;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.05);
  border-right: 1px solid #E8E8E8;
}

.collapse-btn {
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: #7F8C8D;
  background-color: #FAFAFA;
  font-size: 18px;
  transition: all 0.3s;
  border-bottom: 1px solid #E8E8E8;
}

.collapse-btn:hover {
  background-color: #F0F0F0;
  color: #FE9156;
}

.sidebar-menu {
  border: none;
  background-color: #FFFFFF;
  height: calc(100vh - 112px);
  overflow-y: auto;
}

.sidebar-menu:not(.el-menu--collapse) {
  width: 220px;
}

.sidebar-menu .el-menu-item {
  color: #2C3E50;
  height: 52px;
  line-height: 52px;
  margin: 4px 12px;
  border-radius: 6px;
  transition: all 0.3s;
}

.sidebar-menu .el-menu-item:hover {
  background: linear-gradient(135deg, rgba(254, 145, 86, 0.1) 0%, rgba(255, 107, 53, 0.1) 100%);
  color: #FE9156;
}

.sidebar-menu .el-menu-item.is-active {
  background: linear-gradient(135deg, #FE9156 0%, #FF6B35 100%);
  color: white;
  font-weight: 500;
}

.sidebar-menu .el-menu-item.is-active .el-icon {
  color: white;
}

/* 主内容区域 */
.main-content {
  background-color: #FAFAFA;
  padding: 24px;
  overflow-y: auto;
  min-height: calc(100vh - 64px);
}

/* 自定义滚动条 */
.sidebar-menu::-webkit-scrollbar,
.main-content::-webkit-scrollbar {
  width: 6px;
}

.sidebar-menu::-webkit-scrollbar-track,
.main-content::-webkit-scrollbar-track {
  background: #F5F5F5;
}

.sidebar-menu::-webkit-scrollbar-thumb,
.main-content::-webkit-scrollbar-thumb {
  background: #D0D0D0;
  border-radius: 3px;
}

.sidebar-menu::-webkit-scrollbar-thumb:hover,
.main-content::-webkit-scrollbar-thumb:hover {
  background: #FE9156;
}
</style>
