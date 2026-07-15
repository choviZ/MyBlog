<template>
  <n-card>
    <div class="flex items-center justify-between mb-4">
      <h2 class="text-xl font-semibold">评论管理</h2>
    </div>

    <n-data-table
      :columns="columns"
      :data="data"
      :pagination="pagination"
      :loading="loading"
      :bordered="false"
      scroll-x="600"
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
import { pageComments, deleteComment } from '@/api/comment'

const message = useMessage()
const dialog = useDialog()
const router = useRouter()

const columns = [
  {
    title: '评论者',
    key: 'authorName',
    width: 100,
    render(row) {
      const nodes = [h('span', null, row.authorName)]
      if (row.userId) {
        nodes.push(h(NTag, { size: 'tiny', type: 'primary', round: true, class: 'ml-2' }, { default: () => '博主' }))
      }
      return h('div', null, nodes)
    },
  },
  {
    title: '内容',
    key: 'content',
    width: 160,
    ellipsis: { tooltip: true },
    render(row) {
      const text = (row.content || '').slice(0, 60)
      return h('span', null, text + (row.content?.length > 60 ? '…' : ''))
    },
  },
  {
    title: '文章',
    key: 'articleId',
    width: 70,
    render(row) {
      return h(
        NButton,
        { text: true, type: 'primary', size: 'small', onClick: () => openArticle(row.articleId) },
        { default: () => `#${row.articleId}` },
      )
    },
  },
  {
    title: '时间',
    key: 'createTime',
    width: 160,
    render(row) {
      if (!row.createTime) return '-'
      return new Date(row.createTime).toLocaleString('zh-CN', { hour12: false })
    },
  },
  {
    title: '操作',
    key: 'actions',
    width: 80,
    render(row) {
      return h(NSpace, null, {
        default: () => [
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
    const res = await pageComments({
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

function openArticle(articleId) {
  const url = router.resolve({ name: 'article-detail', params: { id: articleId } }).href
  window.open(url, '_blank')
}

function handleDelete(row) {
  dialog.error({
    title: '确认删除',
    content: row.parentId === 0
      ? '删除这条顶级评论将同时删除其下所有回复，是否继续？'
      : '确定要删除这条回复吗？',
    positiveText: '删除',
    negativeText: '取消',
    onPositiveClick: async () => {
      await deleteComment(row.id)
      message.success('删除成功')
      fetchData()
    },
  })
}

onMounted(() => fetchData())
</script>
