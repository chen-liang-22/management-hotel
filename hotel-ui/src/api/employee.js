import request from '@/utils/request'

export const getEmployeePage = params => request.get('/employee/page', { params })
