import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import request from '@/utils/request'

interface UserInfo {
  id?: number
  username?: string
  email?: string
  role?: string
  avatarUrl?: string
  [key: string]: any
}

export const useUserStore = defineStore('user', () => {
  // state
  const userInfo = ref<UserInfo | null>(null)
  const token = ref<string>('')
  const isAuthenticated = ref<boolean>(false)

  // getters
  const role = computed(() => {
    return userInfo.value?.role || ''
  })

  // actions
  const login = async (authToken: string, info: UserInfo, rememberMe: boolean = false) => {
    token.value = authToken
    userInfo.value = info
    isAuthenticated.value = true

    // 根据记住我选项决定存储方式
    if (rememberMe) {
      localStorage.setItem('token', authToken)
      localStorage.setItem('userInfo', JSON.stringify(info))
    } else {
      sessionStorage.setItem('token', authToken)
      sessionStorage.setItem('userInfo', JSON.stringify(info))
    }
  }

  const logout = () => {
    token.value = ''
    userInfo.value = null
    isAuthenticated.value = false

    // 清除所有存储
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    sessionStorage.removeItem('token')
    sessionStorage.removeItem('userInfo')
  }

  const getUserInfo = async () => {
    try {
      const response: any = await request.get('/auth/user/info')
      if (response.code === 200) {
        userInfo.value = response.data
        return response.data
      }
    } catch (error) {
      console.error('获取用户信息失败:', error)
      throw error
    }
  }

  // 初始化：从存储中恢复token和用户信息
  const initAuth = () => {
    const savedToken = localStorage.getItem('token') || sessionStorage.getItem('token')
    const savedUserInfo = localStorage.getItem('userInfo') || sessionStorage.getItem('userInfo')

    if (savedToken && savedUserInfo) {
      token.value = savedToken
      userInfo.value = JSON.parse(savedUserInfo)
      isAuthenticated.value = true
    }
  }

  // 初始化
  initAuth()

  return {
    // state
    userInfo,
    token,
    isAuthenticated,
    // getters
    role,
    // actions
    login,
    logout,
    getUserInfo,
    initAuth
  }
})

