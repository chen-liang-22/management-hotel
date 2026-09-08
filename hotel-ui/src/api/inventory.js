import request from '@/utils/request'

export const getItemPage = params => request.get('/inventory/page', { params })
export const getAllItems = () => request.get('/inventory/list')
export const getLowStockItems = () => request.get('/inventory/low-stock')
export const getItem = id => request.get(`/inventory/${id}`)
export const addItem = data => request.post('/inventory', data)
export const updateItem = data => request.put('/inventory', data)
export const deleteItem = id => request.delete(`/inventory/${id}`)
export const stockIn = data => request.post('/inventory/stock-in', data)
export const stockOut = data => request.post('/inventory/stock-out', data)
export const getRecordPage = params => request.get('/inventory/record/page', { params })
