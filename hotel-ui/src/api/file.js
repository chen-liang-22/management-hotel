import request from '@/utils/request'

export const uploadFile = file => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/common/upload', formData, { headers: { 'Content-Type': 'multipart/form-data' } })
}

export const addImageByUrl = url => Promise.resolve({ code: 200, data: { url } })
