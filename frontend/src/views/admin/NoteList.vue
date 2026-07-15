<template>
  <div>
    <n-card>
      <div class="flex items-center justify-between mb-4">
        <h2 class="text-xl font-semibold">小计管理</h2>
        <n-button type="primary" @click="openCreate">写一条</n-button>
      </div>

      <n-data-table
        :columns="columns"
        :data="data"
        :pagination="pagination"
        :loading="loading"
        :bordered="false"
        scroll-x="650"
        remote
        @update:page="handlePageChange"
        @update:page-size="handlePageSizeChange"
      />
    </n-card>

    <n-modal
      v-model:show="modalVisible"
      preset="card"
      :title="editingNote ? '编辑小计' : '写一条小计'"
      style="max-width: 640px; width: calc(100vw - 32px)"
    >
      <NoteEditor
        :note="editingNote"
        @success="handleEditorSuccess"
      />
    </n-modal>
  </div>
</template>

<script setup>
import { ref, onMounted, h } from 'vue'
import { NButton, NSpace, NImage, useMessage, useDialog } from 'naive-ui'
import { pageNotes, deleteNote } from '@/api/note'
import NoteEditor from './NoteEditor.vue'

const message = useMessage()
const dialog = useDialog()

const data = ref([])
const loading = ref(false)
const modalVisible = ref(false)
const editingNote = ref(null)

const columns = [
  {
    title: '内容',
    key: 'content',
    width: 250,
    ellipsis: { tooltip: true },
    render(row) {
      const text = (row.content || '').replace(/[#*`>\-\[\]!]/g, '').slice(0, 60)
      return h('span', null, text + (row.content?.length > 60 ? '…' : ''))
    },
  },
  {
    title: '图片',
    key: 'images',
    width: 80,
    render(row) {
      const count = row.images?.length || 0
      if (count === 0) return '0'
      const first = row.images[0]
      return h(NImage, { src: first, width: 50, height: 50, objectFit: 'cover', previewSrc: first })
    },
  },
  {
    title: '创建时间',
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
    width: 120,
    render(row) {
      return h(NSpace, null, {
        default: () => [
          h(
            NButton,
            { text: true, type: 'primary', size: 'small', onClick: () => openEdit(row) },
            { default: () => '编辑' },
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
    const res = await pageNotes({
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

function openCreate() {
  editingNote.value = null
  modalVisible.value = true
}

function openEdit(row) {
  editingNote.value = row
  modalVisible.value = true
}

function handleEditorSuccess() {
  modalVisible.value = false
  fetchData()
}

function handleDelete(row) {
  dialog.error({
    title: '确认删除',
    content: '确定要删除这条小计吗？此操作不可恢复。',
    positiveText: '删除',
    negativeText: '取消',
    onPositiveClick: async () => {
      await deleteNote(row.id)
      message.success('删除成功')
      fetchData()
    },
  })
}

onMounted(() => fetchData())
</script>
