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
