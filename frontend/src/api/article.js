import request from '@/utils/request'

export function publishArticle(data) {
  return request.post('/articles', data)
}

export function getArticleDetail(id) {
  return request.get(`/articles/${id}`)
}

export function pageArticles(params) {
  return request.get('/articles', { params })
}

export function deleteArticle(id) {
  return request.delete(`/articles/${id}`)
}

export function updateArticle(id, data) {
  return request.put(`/articles/${id}`, data)
}

export function updateArticleStatus(id, status) {
  return request.patch(`/articles/${id}/status`, null, { params: { status } })
}
