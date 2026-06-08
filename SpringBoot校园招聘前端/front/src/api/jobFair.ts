import request from '../utils/request'

export interface JobFairItem {
  id?: number
  name: string
  fairDate: string
  location: string
  capacity: number
  companyCount: number
  status: 'draft' | 'published'
}

export const getJobFairs = () => request.get('/job-fairs')
export const createJobFair = (data: JobFairItem) => request.post('/job-fairs', data)
export const updateJobFair = (id: number, data: JobFairItem) => request.put(`/job-fairs/${id}`, data)
export const deleteJobFair = (id: number) => request.delete(`/job-fairs/${id}`)
