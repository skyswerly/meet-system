import request from '@/api/request'

export const timelineApi = {
  getTimeline: () => request.get('/timeline')
}
