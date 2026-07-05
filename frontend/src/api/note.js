import request from '@/utils/request'

export function publishNote(data) {
  return request.post('/notes', data)
}

export function updateNote(id, data) {
  return request.put(`/notes/${id}`, data)
}

export function pageNotes(params) {
  return request.get('/notes', { params })
}

export function getNoteDetail(id) {
  return request.get(`/notes/${id}`)
}

export function deleteNote(id) {
  return request.delete(`/notes/${id}`)
}
