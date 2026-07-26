<template>
  <n-card>
    <n-data-table
      :columns="columns"
      :data="data"
      :pagination="pagination"
      :loading="loading"
      :bordered="false"
      scroll-x="850"
      remote
      @update:page="handlePageChange"
      @update:page-size="handlePageSizeChange"
    />
  </n-card>
</template>

<script setup>
import { ref, onMounted, h } from 'vue'
import { useRouter } from 'vue-router'
import { NImage, NTag, NButton, NSpace, useMessage, useDialog } from 'naive-ui'
import { pageArticles, deleteArticle, updateArticleStatus } from '@/api/article'

const message = useMessage()
const dialog = useDialog()
const router = useRouter()

const columns = [
  {
    title: '标题',
    key: 'title',
    width: 180,
    ellipsis: { tooltip: true },
    render(row) {
      return h(
        NButton,
        { text: true, type: 'primary', onClick: () => goDetail(row) },
        { default: () => row.title },
      )
    },
  },
  {
    title: '封面',
    key: 'coverUrl',
    width: 80,
    render(row) {
      if (!row.coverUrl) return '-'
      return h(NImage, { src: row.coverUrl, width: 60, height: 40, objectFit: 'cover', previewSrc: row.coverUrl })
    },
  },
  { title: '摘要', key: 'summary', width: 150, ellipsis: { tooltip: true } },
  { title: '分类', key: 'categoryId', width: 100 },
  {
    title: '发布时间',
    key: 'createTime',
    width: 160,
    render(row) {
      if (!row.createTime) return '-'
      return new Date(row.createTime).toLocaleString('zh-CN', { hour12: false })
    },
  },
  {
    title: '状态',
    key: 'status',
    width: 80,
    render(row) {
      return h(NTag, { type: row.status === 1 ? 'success' : 'warning', size: 'small' }, { default: () => row.status === 1 ? '已发布' : '草稿' })
    },
  },
  {
    title: '操作',
    key: 'actions',
    width: 150,
    render(row) {
      return h(NSpace, null, {
        default: () => [
          h(
            NButton,
            { text: true, type: 'primary', size: 'small', onClick: () => router.push({ name: 'admin-article-edit', params: { id: row.id } }) },
            { default: () => '编辑' },
          ),
          h(
            NButton,
            { text: true, type: row.status === 1 ? 'warning' : 'success', size: 'small', onClick: () => handleToggleStatus(row) },
            { default: () => row.status === 1 ? '转为草稿' : '发布' },
          ),
          h(
            NButton,
            { text: true, type: 'error', size: 'small', onClick: () => handleDelete(row) },
            { default: () => '删除' },
          ),
        ],
      })
    },
  },
]

const data = ref([])
const loading = ref(false)

const pagination = ref({
  page: 1,
  pageSize: 10,
  itemCount: 0,
  showSizePicker: true,
  pageSizes: [10, 20, 50],
})

async function fetchData() {
  loading.value = true
  try {
    const res = await pageArticles({
      current: pagination.value.page,
      size: pagination.value.pageSize,
    })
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

function handleToggleStatus(row) {
  const newStatus = row.status === 1 ? 0 : 1
  const label = newStatus === 1 ? '发布' : '转为草稿'
  dialog.warning({
    title: '确认操作',
    content: `确定要将「${row.title}」${label}吗？`,
    positiveText: '确定',
    negativeText: '取消',
    onPositiveClick: async () => {
      await updateArticleStatus(row.id, newStatus)
      message.success('操作成功')
      fetchData()
    },
  })
}

function handleDelete(row) {
  dialog.error({
    title: '确认删除',
    content: `确定要删除「${row.title}」吗？此操作不可恢复。`,
    positiveText: '删除',
    negativeText: '取消',
    onPositiveClick: async () => {
      await deleteArticle(row.id)
      message.success('删除成功')
      fetchData()
    },
  })
}

function goDetail(row) {
  const url = router.resolve({ name: 'article-detail', params: { id: row.id } }).href
  window.open(url, '_blank')
}

onMounted(() => fetchData())
</script>
