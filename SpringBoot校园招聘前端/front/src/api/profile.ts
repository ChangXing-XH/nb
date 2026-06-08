import request from '@/utils/request'

export const uploadAvatar = (file: File) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/user/avatar', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export const updateProfile = (data: { name?: string; email?: string; phone?: string }) => {
  return request.put('/user/profile', data)
}



