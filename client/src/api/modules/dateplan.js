import request from '@/api/request'

export const datePlanApi = {
  list: (status) => request.get('/date-plans', { params: status != null ? { status } : {} }),
  create: (data) => request.post('/date-plans', data),
  update: (id, data) => request.put(`/date-plans/${id}`, data),
  delete: (id) => request.delete(`/date-plans/${id}`),
  complete: (id) => request.post(`/date-plans/${id}/complete`),
  cancel: (id) => request.post(`/date-plans/${id}/cancel`)
}
