import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'

// 扩展路由meta类型
declare module 'vue-router' {
  interface RouteMeta {
    title?: string
    requiresAuth?: boolean
    requiresRole?: 'admin' | 'company' | 'student' | Array<'admin' | 'company' | 'student'>
  }
}

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: {
      title: '登录',
      requiresAuth: false
    }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: {
      title: '注册',
      requiresAuth: false
    }
  },
  {
    path: '/',
    component: () => import('../layouts/MainLayout.vue'),
    redirect: '/home',
    meta: {
      requiresAuth: true
    },
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('../views/Home.vue'),
        meta: {
          title: '首页'
        }
      },
      {
        path: 'jobs',
        name: 'Jobs',
        component: () => import('../views/Jobs.vue'),
        meta: {
          title: '岗位列表'
        }
      },
      {
        path: 'job-list',
        name: 'JobList',
        component: () => import('../views/job/JobList.vue'),
        meta: {
          title: '岗位管理',
          requiresRole: ['company', 'admin']
        }
      },
      {
        path: 'job-form',
        name: 'JobForm',
        component: () => import('../views/job/JobForm.vue'),
        meta: {
          title: '发布岗位',
          requiresRole: ['company', 'admin']
        }
      },
      {
        path: 'my-applications',
        name: 'MyApplications',
        component: () => import('../views/MyApplications.vue'),
        meta: {
          title: '我的投递'
        }
      },
      {
        path: 'resume',
        name: 'Resume',
        component: () => import('../views/Resume.vue'),
        meta: {
          title: '简历管理'
        }
      },
      {
        path: 'resume-edit',
        name: 'ResumeEdit',
        component: () => import('../views/resume/ResumeEdit.vue'),
        meta: {
          title: '编辑简历'
        }
      },
      {
        path: 'post-job',
        name: 'PostJob',
        component: () => import('../views/PostJob.vue'),
        meta: {
          title: '发布岗位'
        }
      },
      {
        path: 'received-resumes',
        name: 'ReceivedResumes',
        component: () => import('../views/ReceivedResumes.vue'),
        meta: {
          title: '收到的简历',
          requiresRole: 'company'
        }
      },
      {
        path: 'company-candidates',
        name: 'CompanyCandidates',
        component: () => import('../views/CompanyCandidates.vue'),
        meta: {
          title: '通过人员',
          requiresRole: 'company'
        }
      },
      {
        path: 'job-fair',
        name: 'JobFair',
        component: () => import('../views/JobFair.vue'),
        meta: {
          title: '招聘会'
        }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('../views/Profile.vue'),
        meta: {
          title: '个人中心'
        }
      },
      {
        path: 'user-management',
        name: 'UserManagement',
        component: () => import('../views/UserManagement.vue'),
        meta: {
          title: '用户管理',
          requiresRole: 'admin'
        }
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('../views/Statistics.vue'),
        meta: {
          title: '数据统计',
          requiresRole: 'admin'
        }
      },
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/admin/Dashboard.vue'),
        meta: {
          title: '数据统计',
          requiresAuth: true,
          requiresRole: 'admin'
        }
      },
      {
        path: 'system-settings',
        name: 'SystemSettings',
        component: () => import('../views/SystemSettings.vue'),
        meta: {
          title: '系统设置'
        }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, _from, next) => {
  const userStore = useUserStore()
  
  // 设置页面标题
  if (to.meta.title) {
    document.title = `${to.meta.title} - 校园招聘系统`
  }
  
  // 检查是否需要认证
  if (to.meta.requiresAuth) {
    if (userStore.isAuthenticated) {
      // 检查是否需要特定角色
      if (to.meta.requiresRole) {
        const allowedRoles = Array.isArray(to.meta.requiresRole) ? to.meta.requiresRole : [to.meta.requiresRole]
        if (allowedRoles.includes(userStore.role as 'admin' | 'company' | 'student')) {
          // 角色匹配，允许访问
          next()
        } else {
          // 角色不匹配，拒绝访问
          ElMessage.error('您没有权限访问此页面')
          next('/home')
        }
      } else {
        // 只需要认证，不需要特定角色
        next()
      }
    } else {
      // 未登录，重定向到登录页
      ElMessage.warning('请先登录')
      next({
        path: '/login',
        query: { redirect: to.fullPath }
      })
    }
  } else {
    // 不需要认证的页面，直接访问
    // 如果已登录用户访问登录/注册页，重定向到首页
    if ((to.path === '/login' || to.path === '/register') && userStore.isAuthenticated) {
      next('/home')
    } else {
      next()
    }
  }
})

export default router

