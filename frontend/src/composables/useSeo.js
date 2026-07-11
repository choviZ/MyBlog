/**
 * 轻量 SEO：设置页面 title / meta description / og 标签。
 * 在各页面 onMounted 或数据就绪后调用即可，直接操作 document head，无额外依赖。
 */
const SITE_NAME = 'vv9的小站'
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

export function useSeo({ title, description } = {}) {
  const fullTitle = title ? `${title} - ${SITE_NAME}` : SITE_NAME
  document.title = fullTitle
  const desc = description || DEFAULT_DESC
  setMeta('name', 'description', desc)
  setMeta('property', 'og:title', fullTitle)
  setMeta('property', 'og:description', desc)
  setMeta('property', 'og:site_name', SITE_NAME)
  setMeta('property', 'og:type', 'website')
}
