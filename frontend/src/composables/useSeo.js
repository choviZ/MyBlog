/**
 * 轻量 SEO：设置页面 title / meta description / og 标签。
 * 在各页面 onMounted 或数据就绪后调用即可，直接操作 document head，无额外依赖。
 */
const DEFAULT_SITE_NAME = 'vv9的小站'
const DEFAULT_DESC = 'vv9的小站 - 白天写代码,晚上写点别的。'

function setMeta(attr, key, content) {
  let el = document.head.querySelector(`meta[${attr}="${key}"]`)
  if (!el) {
    el = document.createElement('meta')
    el.setAttribute(attr, key)
    document.head.appendChild(el)
  }
  el.setAttribute('content', content)
}

export function useSeo({ title, description, siteName } = {}) {
  const resolvedSiteName = siteName || DEFAULT_SITE_NAME
  const fullTitle = title ? `${title} - ${resolvedSiteName}` : resolvedSiteName
  document.title = fullTitle
  const desc = description || DEFAULT_DESC
  setMeta('name', 'description', desc)
  setMeta('property', 'og:title', fullTitle)
  setMeta('property', 'og:description', desc)
  setMeta('property', 'og:site_name', resolvedSiteName)
  setMeta('property', 'og:type', 'website')
}
