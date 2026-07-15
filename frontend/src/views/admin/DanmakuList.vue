<template>
  <n-card>
    <div class="flex flex-col md:flex-row md:items-center justify-between mb-4 gap-3">
      <h2 class="text-xl font-semibold">弹幕管理</h2>
      <div class="flex flex-wrap gap-2">
        <n-input v-model:value="filters.keyword" placeholder="内容（模糊）" clearable style="width: 100%; max-width: 200px" />
        <n-date-picker v-model:value="dateRange" type="datetimerange" clearable style="width: 100%; max-width: 380px" />
        <n-button type="primary" @click="onSearch">查询</n-button>
        <n-button @click="onReset">重置</n-button>
      </div>
    </div>

    <n-data-table
      :columns="columns"
      :data="data"
      :pagination="pagination"
      :loading="loading"
      :bordered="false"
      scroll-x="750"
      remote
      @update:page="handlePageChange"
      @update:page-size="handlePageSizeChange"
    />
  </n-card>
</template>

<script setup>
import { ref, onMounted, h } from 'vue'
import { NButton, NSpace, NTag, useMessage, useDialog } from 'naive-ui'
import { pageDanmaku, deleteDanmaku } from '@/api/danmaku'

const message = useMessage()
const dialog = useDialog()

const columns = [
  {
    title: '内容',
    key: 'content',
    width: 200,
    ellipsis: { tooltip: true },
    render(row) {
      return h('span', { class: 'break-all' }, row.content)
    },
  },
  {
    title: '发送者',
    key: 'authorName',
    width: 120,
    render(row) {
      const nodes = [h('span', null, row.authorName)]
      if (row.userId) {
        nodes.push(h(NTag, { size: 'tiny', type: 'primary', round: true, class: 'ml-2' }, { default: () => '博主' }))
      }
      return h('div', null, nodes)
    },
  },
  { title: 'IP', key: 'authorIp', width: 140 },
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

const filters = ref({ keyword: '' })
const dateRange = ref(null)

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
    const params = {
      current: pagination.value.page,
      size: pagination.value.pageSize,
      keyword: filters.value.keyword || undefined,
      startDate: dateRange.value?.[0] ? new Date(dateRange.value[0]).toISOString() : undefined,
      endDate: dateRange.value?.[1] ? new Date(dateRange.value[1]).toISOString() : undefined,
    }
    const res = await pageDanmaku(params)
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
  filters.value = { keyword: '' }
  dateRange.value = null
  pagination.value.page = 1
  fetchData()
}

function handleDelete(row) {
  dialog.error({
    title: '确认删除',
    content: '确定要删除这条弹幕吗？',
    positiveText: '删除',
    negativeText: '取消',
    onPositiveClick: async () => {
      await deleteDanmaku(row.id)
      message.success('删除成功')
      fetchData()
    },
  })
}

onMounted(() => fetchData())
</script>
