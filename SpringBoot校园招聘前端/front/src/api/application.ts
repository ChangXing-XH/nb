import request from '../utils/request'

// 投递接口类型定义
export interface Application {
  id?: number
  jobId: number
  resumeId?: number
  studentId?: number
  status?: string
  applyTime?: string
  reviewTime?: string
  remark?: string
  createTime?: string
  updateTime?: string
  job?: any
  resume?: any
  student?: any
}

// 投递岗位
export const applyJob = (jobId: number, resumeId?: number): Promise<any> => {
  return request.post('/applications', {
    jobId,
    resumeId
  })
}

// 获取我的投递列表
export const getMyApplications = (params?: {
  page?: number
  pageSize?: number
  status?: string
}): Promise<any> => {
  return request.get('/applications/my', { params })
}

// 企业首页统计
export const getCompanyApplicationSummary = () => {
  return request.get('/applications/company-summary')
}

// 获取收到的简历列表（公司）
export const getReceivedResumes = (params?: {
  page?: number
  pageSize?: number
  jobId?: number
  status?: string
}): Promise<any> => {
  return request.get('/applications/received', { params })
}

// 更新投递状态
export const updateApplicationStatus = (
  id: number,
  status: string,
  remark?: string
): Promise<any> => {
  return request.put(`/applications/${id}/status`, {
    status,
    remark
  })
}

