import request from '../utils/request'

// 岗位接口类型定义
export interface Job {
  id?: number
  title: string
  salaryMin?: number
  salaryMax?: number
  salaryRange?: string  // 前端显示用
  location: string
  requirements: string
  description?: string
  workType?: string
  companyId?: number
  companyName?: string
  status?: number  // 1-发布 0-下架
  createTime?: string
  updateTime?: string
}

export interface JobListParams {
  title?: string
  location?: string
  page?: number
  pageSize?: number
}

export interface JobListResponse {
  code: number
  data: {
    list: Job[]
    total: number
    page: number
    pageSize: number
  }
  message?: string
}

// 获取所有岗位列表
export const getAllJobs = (params?: JobListParams): Promise<JobListResponse> => {
  return request.get('/jobs', { params })
}

// 获取当前公司发布的岗位（企业端岗位管理用）
export const getMyJobs = (): Promise<any> => {
  return request.get('/jobs/my')
}

// 根据ID获取岗位详情
export const getJobById = (id: number): Promise<any> => {
  return request.get(`/jobs/${id}`)
}

// 创建岗位
export const createJob = (data: Job): Promise<any> => {
  return request.post('/jobs', data)
}

// 更新岗位
export const updateJob = (id: number, data: Job): Promise<any> => {
  return request.put(`/jobs/${id}`, data)
}

// 删除岗位
export const deleteJob = (id: number): Promise<any> => {
  return request.delete(`/jobs/${id}`)
}

