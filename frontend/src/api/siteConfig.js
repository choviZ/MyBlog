import request from '@/utils/request'

export function getSiteConfig() {
  return request.get('/site-config')
}

export function updateSiteConfig(data) {
  return request.put('/site-config', data)
}
