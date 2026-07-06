import request from '@/utils/request'

export function createComment(articleId, data) {
  return request.post(`/articles/${articleId}/comments`, data)
}

export function pageCommentsByArticle(articleId, params) {
  return request.get(`/articles/${articleId}/comments`, { params })
}

export function pageComments(params) {
  return request.get('/comments', { params })
}

export function deleteComment(id) {
  return request.delete(`/comments/${id}`)
}
