import request from '@/utils/request'

export const createTask = data => request.post('/cleaning', data)
export const getTaskPage = params => request.get('/cleaning/page', { params })
export const getMyTasks = () => request.get('/cleaning/my')
export const getPendingTasks = () => request.get('/cleaning/pending')
export const assignTask = (id, data) => request.put(`/cleaning/${id}/assign`, data)
export const startTask = id => request.put(`/cleaning/${id}/start`)
export const completeTask = id => request.put(`/cleaning/${id}/complete`)
