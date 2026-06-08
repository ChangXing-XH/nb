import request from '../utils/request'

// 统计数据接口类型定义
export interface DashboardStats {
  studentCount: number
  companyCount: number
  jobCount: number
  applicationCount: number
}

export interface DailyApplicationData {
  date: string
  count: number
}

export interface IndustryDistribution {
  industry: string
  count: number
}

export interface CollegeEmploymentRate {
  college: string
  rate: number
}

export interface DashboardData {
  stats: DashboardStats
  dailyApplications: DailyApplicationData[]
  industryDistribution: IndustryDistribution[]
  collegeEmploymentRates: CollegeEmploymentRate[]
}

// 获取统计数据
export const getStats = (): Promise<any> => {
  return request.get('/dashboard/stats')
}

