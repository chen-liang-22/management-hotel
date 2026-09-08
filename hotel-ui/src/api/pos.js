import request from '@/utils/request'

export const createPosRecord = data => request.post('/pos', data)
export const getPosPage = params => request.get('/pos/page', { params })
export const getOrderPosRecords = id => request.get(`/pos/order/${id}`)
