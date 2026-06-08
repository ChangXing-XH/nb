import request from '@/utils/request'

export interface UserItem {
  id: number
  username: string
  name?: string
  email?: string
  phone?: string
  role: 'student' | 'company' | 'admin'
  createTime?: string
}

export interface UserListResponse {
  list: UserItem[]
  total: number
}

export interface CreateUserPayload {
  username: string
  password: string
  role: 'student' | 'company' | 'admin'
  name?: string
  email?: string
  phone?: string
}

export const fetchUsers = (params: { role?: string; keyword?: string }) => {
  return request.get('/admin/users', { params })
}

export const createUser = (data: CreateUserPayload) => {
  return request.post('/admin/users', data)
}

export const updateUserRole = (id: number, role: string) => {
  return request.put(`/admin/users/${id}/role`, null, { params: { role } })
}

export const deleteUser = (id: number) => {
  return request.delete(`/admin/users/${id}`)
}




