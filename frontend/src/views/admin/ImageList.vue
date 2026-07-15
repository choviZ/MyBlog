<template>
  <n-card>
    <div class="flex items-center justify-between mb-4 flex-wrap gap-2">
      <h2 class="text-xl font-semibold">图片管理</h2>
      <div class="flex flex-wrap gap-2">
        <n-button
          size="small"
          :disabled="checkedKeys.length === 0 || downloading"
          :loading="downloading"
          @click="handleBatchDownload"
        >
          下载选中 ({{ checkedKeys.length }})
        </n-button>
        <n-button
          size="small"
          type="error"
          :disabled="checkedKeys.length === 0"
          @click="handleBatchDelete"
        >
          删除选中 ({{ checkedKeys.length }})
        </n-button>
      </div>
    </div>

    <div class="flex items-center mb-4 gap-3 flex-wrap">
      <n-radio-group v-model:value="filter" @update:value="handleFilterChange">
        <n-radio-button value="all">全部</n-radio-button>
        <n-radio-button value="orphan">未引用</n-radio-button>
        <n-radio-button value="used">已引用</n-radio-button>
      </n-radio-group>
      <n-input
        v-model:value="keyword"
        placeholder="按路径关键词搜索"
        clearable
        size="small"
        style="width: 100%; max-width: 240px"
        @update:value="handleKeywordChange"
      />
      <n-text depth="3" class="text-sm">共 {{ pagination.itemCount }} 张</n-text>
    </div>

    <n-data-table
      :columns="columns"
      :data="data"
      :pagination="pagination"
      :loading="loading"
      :bordered="false"
      :row-key="(row) => row.key"
      :checked-row-keys="checkedKeys"
      :max-height="600"
      scroll-x="800"
      remote
      @update:page="handlePageChange"
      @update:page-size="handlePageSizeChange"
      @update:checked-row-keys="handleCheckChange"
    />
  </n-card>
</template>

<script setup>
import { ref, onMounted, h } from 'vue'
import {
  NButton,
  NSpace,
  NTag,
  NImage,
  NText,
  useMessage,
  useDialog,
} from 'naive-ui'
import {
  pageImages,
  deleteImage,
  deleteImages,
  downloadImage,
  downloadImagesZip,
} from '@/api/image'

const message = useMessage()
const dialog = useDialog()

const data = ref([])
const loading = ref(false)
const downloading = ref(false)
const filter = ref('all')
const keyword = ref('')
const checkedKeys = ref([])

const pagination = ref({
  page: 1,
  pageSize: 20,
  itemCount: 0,
  showSizePicker: true,
  pageSizes: [20, 50, 100],
})

const columns = [
  { type: 'selection', width: 40 },
  {
    title: '缩略图',
    key: 'url',
    width: 80,
    render(row) {
      return h(NImage, {
        width: 50,
        height: 50,
        objectFit: 'cover',
        src: row.url,
        previewDisabled: false,
      })
    },
  },
  {
    title: '路径',
    key: 'key',
    width: 200,
    ellipsis: { tooltip: true },
    render(row) {
      return h(
        NText,
        { code: true, style: 'word-break: break-all; font-size: 12px' },
        { default: () => row.key },
      )
    },
  },
  {
    title: '大小',
    key: 'size',
    width: 80,
    render(row) {
      return formatSize(row.size)
    },
  },
  {
    title: '上传时间',
    key: 'lastModified',
    width: 160,
    render(row) {
      if (!row.lastModified) return '-'
      return new Date(row.lastModified).toLocaleString('zh-CN', { hour12: false })
    },
  },
  {
    title: '引用',
    key: 'referenced',
    width: 80,
    render(row) {
      return h(
        NTag,
        { size: 'small', type: row.referenced ? 'success' : 'warning', round: true },
        { default: () => (row.referenced ? '已引用' : '未引用') },
      )
    },
  },
  {
    title: '操作',
    key: 'actions',
    width: 130,
    render(row) {
      return h(NSpace, { size: 'small' }, {
        default: () => [
          h(
            NButton,
            {
              text: true,
              type: 'primary',
              size: 'small',
              loading: downloadingKey.value === row.key,
              onClick: () => handleDownload(row),
            },
            { default: () => '下载' },
          ),
          h(
            NButton,
            {
              text: true,
              type: 'error',
              size: 'small',
              disabled: row.referenced,
              onClick: () => handleDelete(row),
            },
            { default: () => '删除' },
          ),
        ],
      })
    },
  },
]

const downloadingKey = ref('')

async function fetchData() {
  loading.value = true
  try {
    const res = await pageImages({
      current: pagination.value.page,
      size: pagination.value.pageSize,
      filter: filter.value,
      keyword: keyword.value || undefined,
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

function handleFilterChange() {
  pagination.value.page = 1
  checkedKeys.value = []
  fetchData()
}

function handleKeywordChange() {
  pagination.value.page = 1
  checkedKeys.value = []
  fetchData()
}

function handleCheckChange(keys) {
  checkedKeys.value = keys
}

async function handleDownload(row) {
  downloadingKey.value = row.key
  try {
    const blob = await downloadImage(row.key)
    triggerBlobDownload(blob, basename(row.key))
  } catch (e) {
    message.error(await readBlobError(e))
  } finally {
    downloadingKey.value = ''
  }
}

async function handleBatchDownload() {
  if (checkedKeys.value.length === 0) return
  downloading.value = true
  try {
    const blob = await downloadImagesZip([...checkedKeys.value])
    triggerBlobDownload(blob, `images-${formatTimestamp(new Date())}.zip`)
    message.success('下载完成')
  } catch (e) {
    message.error(await readBlobError(e))
  } finally {
    downloading.value = false
  }
}

function handleDelete(row) {
  dialog.error({
    title: '确认删除',
    content: `确定要删除图片 ${row.key} 吗？此操作不可恢复。`,
    positiveText: '删除',
    negativeText: '取消',
    onPositiveClick: async () => {
      try {
        await deleteImage(row.key)
        message.success('删除成功')
        if (checkedKeys.value.includes(row.key)) {
          checkedKeys.value = checkedKeys.value.filter((k) => k !== row.key)
        }
        fetchData()
      } catch (e) {
        message.error(e.message || '删除失败')
      }
    },
  })
}

function handleBatchDelete() {
  if (checkedKeys.value.length === 0) return
  const keys = [...checkedKeys.value]
  dialog.error({
    title: '批量删除',
    content: `确定要删除选中的 ${keys.length} 张图片吗？此操作不可恢复。`,
    positiveText: '删除',
    negativeText: '取消',
    onPositiveClick: async () => {
      try {
        await deleteImages(keys)
        message.success('删除成功')
        checkedKeys.value = []
        fetchData()
      } catch (e) {
        message.error(e.message || '删除失败')
        fetchData()
      }
    },
  })
}

function triggerBlobDownload(blob, filename) {
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = filename
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
  URL.revokeObjectURL(url)
}

async function readBlobError(error) {
  try {
    if (error?.response?.data instanceof Blob) {
      const text = await error.response.data.text()
      const json = JSON.parse(text)
      return json.message || '操作失败'
    }
  } catch (_) {
    // ignore parse error
  }
  return error?.message || '操作失败'
}

function basename(key) {
  const idx = key.lastIndexOf('/')
  return idx >= 0 ? key.substring(idx + 1) : key
}

function formatTimestamp(d) {
  const pad = (n) => String(n).padStart(2, '0')
  return (
    d.getFullYear() +
    pad(d.getMonth() + 1) +
    pad(d.getDate()) +
    pad(d.getHours()) +
    pad(d.getMinutes()) +
    pad(d.getSeconds())
  )
}

function formatSize(bytes) {
  if (!bytes && bytes !== 0) return '-'
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  return (bytes / 1024 / 1024).toFixed(2) + ' MB'
}

onMounted(() => fetchData())
</script>
