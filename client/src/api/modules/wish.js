import request from '@/api/request'

export const wishApi = {
  list: (status) => request.get('/wishes', { params: status != null ? { status } : {} }),
  create: (data) => request.post('/wishes', data),
  update: (id, data) => request.put(`/wishes/${id}`, data),
  delete: (id) => request.delete(`/wishes/${id}`),
  complete: (id, data) => request.post(`/wishes/${id}/complete`, data)
}
