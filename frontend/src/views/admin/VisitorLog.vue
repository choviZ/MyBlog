<template>
  <n-card>
    <div class="flex flex-col md:flex-row md:items-center justify-between mb-4 gap-3">
      <h2 class="text-xl font-semibold">访客日志</h2>
      <div class="flex flex-wrap gap-2">
        <n-input v-model:value="filters.ip" placeholder="IP（精确）" clearable style="width: 100%; max-width: 180px" />
        <n-input v-model:value="filters.path" placeholder="路径（模糊）" clearable style="width: 100%; max-width: 200px" />
        <n-input-number v-model:value="filters.articleId" placeholder="文章 id" clearable :show-button="false" style="width: 100%; max-width: 120px" />
        <n-date-picker v-model:value="dateRange" type="datetimerange" clearable style="width: 100%; max-width: 380px" />
        <n-button type="primary" @click="onSearch">查询</n-button>
        <n-button @click="onReset">重置</n-button>
        <n-button type="error" ghost @click="onClear">清理</n-button>
      </div>
    </div>

    <n-data-table
      :columns="columns"
      :data="data"
      :pagination="pagination"
      :loading="loading"
      :bordered="false"
      scroll-x="800"
      remote
      @update:page="handlePageChange"
      @update:page-size="handlePageSizeChange"
    />
  </n-card>
</template>

<script setup>
import { ref, onMounted, h } from 'vue'
import { useRouter } from 'vue-router'
import { NButton, NSpace, NTag, useMessage, useDialog } from 'naive-ui'
import { pageVisitorLogs, deleteVisitorLogsBefore } from '@/api/visitorLog'

const message = useMessage()
const dialog = useDialog()
const router = useRouter()

const columns = [
  {
    title: '时间',
    key: 'createTime',
    width: 160,
    render(row) {
      if (!row.createTime) return '-'
      return new Date(row.createTime).toLocaleString('zh-CN', { hour12: false })
    },
  },
  { title: 'IP', key: 'ip', width: 130 },
  {
    title: '路径',
    key: 'path',
    width: 140,
    ellipsis: { tooltip: true },
    render(row) {
      return h('span', { class: 'break-all' }, row.path)
    },
  },
  {
    title: '文章',
    key: 'articleId',
    width: 70,
    render(row) {
      if (!row.articleId) return '-'
      return h(
        NButton,
        { text: true, type: 'primary', size: 'small', onClick: () => openArticle(row.articleId) },
        { default: () => `#${row.articleId}` },
      )
    },
  },
  {
    title: '来源',
    key: 'referer',
    width: 160,
    ellipsis: { tooltip: true },
    render(row) {
      if (!row.referer) return '-'
      return h('span', { class: 'break-all', title: row.referer }, truncate(row.referer, 50))
    },
  },
  {
    title: '设备',
    key: 'userAgent',
    width: 130,
    render(row) {
      const info = parseUA(row.userAgent)
      if (!info) return '-'
      return h(NSpace, { size: 4 }, {
        default: () => [
          h(NTag, { size: 'tiny', round: true }, { default: () => info.os }),
          h(NTag, { size: 'tiny', round: true, type: 'info' }, { default: () => info.browser }),
        ],
      })
    },
  },
]

const data = ref([])
const loading = ref(false)

const filters = ref({ ip: '', path: '', articleId: null })
const dateRange = ref(null)

const pagination = ref({
  page: 1,
  pageSize: 10,
  itemCount: 0,
  showSizePicker: true,
  pageSizes: [10, 20, 50],
})

/**
 * 拉取分页数据。
 * 日期范围转 ISO 字符串传后端（Spring 可解析 ISO 8601 为 Date）；
 * 空筛选项置 undefined，axios 会自动从 query 中剔除。
 */
async function fetchData() {
  loading.value = true
  try {
    const params = {
      current: pagination.value.page,
      size: pagination.value.pageSize,
      ip: filters.value.ip || undefined,
      path: filters.value.path || undefined,
      articleId: filters.value.articleId || undefined,
      startDate: dateRange.value?.[0] ? new Date(dateRange.value[0]).toISOString() : undefined,
      endDate: dateRange.value?.[1] ? new Date(dateRange.value[1]).toISOString() : undefined,
    }
    const res = await pageVisitorLogs(params)
    data.value = res.records
    pagination.value.itemCount = res.total
  } finally {
    loading.value = false
  }
}

function handlePageChange(page) {
  pagination.value.page = page
  fetchData()
}

function handlePageSizeChange(pageSize) {
  pagination.value.pageSize = pageSize
  pagination.value.page = 1
  fetchData()
}

function onSearch() {
  pagination.value.page = 1
  fetchData()
}

function onReset() {
  filters.value = { ip: '', path: '', articleId: null }
  dateRange.value = null
  pagination.value.page = 1
  fetchData()
}

/**
 * 手动清理：以日期范围的"结束时间"作为截止点。
 * 必须先选结束时间，否则提示；确认后调后端逻辑删除（del_flag=1，不物理删）。
 */
function onClear() {
  const d = dateRange.value?.[1]
  if (!d) {
    message.warning('请先选择"结束时间"作为清理截止点')
    return
  }
  dialog.error({
    title: '确认清理',
    content: `将逻辑删除所选截止时间及之前的所有访客日志，是否继续？`,
    positiveText: '清理',
    negativeText: '取消',
    onPositiveClick: async () => {
      const endDate = new Date(d).toISOString()
      const count = await deleteVisitorLogsBefore(endDate)
      message.success(`已清理 ${count} 条`)
      fetchData()
    },
  })
}

function openArticle(articleId) {
  const url = router.resolve({ name: 'article-detail', params: { id: articleId } }).href
  window.open(url, '_blank')
}

function truncate(s, n) {
  return s.length > n ? s.slice(0, n) + '…' : s
}

/**
 * 从 UA 字符串粗略解析操作系统和浏览器。
 * 匹配顺序敏感：Edge 的 UA 同时含 "Chrome/"，必须先判 "Edg/"；
 * Chrome 的 UA 同时含 "Safari/"，必须先判 "Chrome/" 再判 "Safari/"。
 */
function parseUA(ua) {
  if (!ua) return null
  let os = '其他'
  if (/Windows NT 10/.test(ua)) os = 'Windows'
  else if (/Mac OS X/.test(ua)) os = 'macOS'
  else if (/Android/.test(ua)) os = 'Android'
  else if (/iPhone|iPad/.test(ua)) os = 'iOS'
  else if (/Linux/.test(ua)) os = 'Linux'

  let browser = '其他'
  if (/Edg\//.test(ua)) browser = 'Edge'
  else if (/Chrome\//.test(ua)) browser = 'Chrome'
  else if (/Firefox\//.test(ua)) browser = 'Firefox'
  else if (/Safari\//.test(ua)) browser = 'Safari'

  return { os, browser }
}

onMounted(() => fetchData())
</script>
