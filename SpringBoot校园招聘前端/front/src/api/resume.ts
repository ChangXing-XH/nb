import request from '../utils/request'

// 简历接口类型定义
export interface Resume {
  id?: number
  studentId?: number
  name?: string
  gender?: string
  birthDate?: string
  phone?: string
  email?: string
  education?: string
  school?: string
  major?: string
  graduationDate?: string
  experience?: string
  skills?: string
  selfIntroduction?: string
  attachmentUrl?: string
  internship?: string  // 兼容旧字段
  pdfUrl?: string  // 兼容旧字段
  createTime?: string
  updateTime?: string
}

// 获取我的简历
export const getMyResume = (): Promise<any> => {
  return request.get('/resume')
}

// 保存简历（创建或更新）
export const saveResume = (data: Resume): Promise<any> => {
  if (data.id) {
    // 更新
    return request.put('/resume', data)
  } else {
    // 创建
    return request.post('/resume', data)
  }
}

// 上传简历PDF（已废弃，使用el-upload直接上传）
export const uploadResume = (file: File): Promise<any> => {
  const formData = new FormData()
  formData.append('file', file)
  
  return request.post('/resume/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

