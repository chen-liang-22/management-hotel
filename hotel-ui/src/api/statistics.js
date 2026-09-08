import request from '@/utils/request'

export const getDashboardStats = () => request.get('/statistics/dashboard')
export const getRevenueChart = params => request.get('/statistics/revenue-chart', { params })
export const getRoomStatusStats = () => request.get('/statistics/room-status')
