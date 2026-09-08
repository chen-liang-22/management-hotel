import request from '@/utils/request'

export const createOrder = data => request.post('/order', data)
export const getOrderPage = params => request.get('/order/page', { params })
export const getOrder = id => request.get(`/order/${id}`)
export const getOrderByNo = orderNo => request.get(`/order/no/${orderNo}`)
export const confirmOrder = id => request.put(`/order/${id}/confirm`)
export const checkIn = (id, roomId) => request.put(`/order/${id}/checkin`, { roomId })
export const checkOut = id => request.put(`/order/${id}/checkout`)
export const cancelOrder = id => request.put(`/order/${id}/cancel`)
export const updateOrder = data => request.put('/order', data)
export const getTodayCheckInOrders = () => request.get('/order/today-checkin')
export const getTodayCheckOutOrders = () => request.get('/order/today-checkout')
export const getOrderStatistics = () => request.get('/order/statistics')
