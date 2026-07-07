import request from '@/utils/request'

/**
 * 上报一条访客访问日志。
 * 优先用 navigator.sendBeacon：页面卸载也能发出且不阻塞主线程；
 * sendBeacon 不可用或入队失败时回退到 axios，失败静默——打点绝不影响访客。
 *
 * @param {{path:string, routeName?:string, articleId?:number, referer?:string, sessionId?:string}} payload
 */
export function recordVisit(payload) {
  if (navigator.sendBeacon) {
    const blob = new Blob([JSON.stringify(payload)], { type: 'application/json' })
    if (navigator.sendBeacon('/api/visitor-logs', blob)) return
  }
  request.post('/visitor-logs', payload).catch(() => {})
}

/** 管理端：分页查询访客日志（后端响应中 IP 已脱敏） */
export function pageVisitorLogs(params) {
  return request.get('/visitor-logs/page', { params })
}

/** 管理端：逻辑删除 endDate（含）之前的访客日志，返回受影响行数 */
export function deleteVisitorLogsBefore(endDate) {
  return request.delete('/visitor-logs', { params: { endDate } })
}
