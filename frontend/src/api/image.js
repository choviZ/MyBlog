import request from '@/utils/request'

export function pageImages(params) {
  return request.get('/admin/images', { params })
}

export function deleteImage(key) {
  return request.delete('/admin/images', { params: { key } })
}

export function deleteImages(keys) {
  return request.delete('/admin/images/batch', { data: { keys } })
}

export function downloadImage(key) {
  return request.get('/admin/images/download', {
    params: { key },
    responseType: 'blob',
  })
}

export function downloadImagesZip(keys) {
  return request.post('/admin/images/download-zip', { keys }, {
    responseType: 'blob',
  })
}
