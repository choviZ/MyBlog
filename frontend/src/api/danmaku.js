import request from '@/utils/request'

export function createDanmaku(data) {
  return request.post('/danmaku', data)
}

export function listLatestDanmaku(limit = 50) {
  return request.get('/danmaku', { params: { limit } })
}

export function pageDanmaku(params) {
  return request.get('/danmaku/page', { params })
}

export function deleteDanmaku(id) {
  return request.delete(`/danmaku/${id}`)
}
