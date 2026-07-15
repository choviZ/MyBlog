<template>
  <n-card title="分类管理">
    <template #header-extra>
      <n-button type="primary" @click="openModal(null)">新增分类</n-button>
    </template>
    <n-data-table
      :columns="columns"
      :data="data"
      :loading="loading"
      :bordered="false"
      :row-key="rowKey"
      scroll-x="500"
      default-expand-all
    />
  </n-card>

  <n-modal v-model:show="showModal" :mask-closable="false">
    <n-card style="max-width: 480px; width: calc(100vw - 32px);" :title="editingId ? '编辑分类' : '新增分类'" :bordered="false" size="huge" role="dialog" aria-modal="true">
      <n-form ref="formRef" :model="formData" label-placement="left" label-width="80">
        <n-form-item label="分类名称" path="name">
          <n-input v-model:value="formData.name" placeholder="请输入分类名称" />
        </n-form-item>
        <n-form-item label="父分类" path="parentId">
          <n-tree-select
            v-model:value="formData.parentId"
            :options="parentOptions"
            placeholder="无（顶级分类）"
            clearable
            key-field="id"
            label-field="name"
            children-field="children"
          />
        </n-form-item>
        <n-form-item label="排序" path="sortOrder">
          <n-input-number v-model:value="formData.sortOrder" :min="0" placeholder="越小越靠前" />
        </n-form-item>
      </n-form>
      <template #footer>
        <div class="flex justify-end gap-2">
          <n-button @click="showModal = false">取消</n-button>
          <n-button type="primary" @click="handleSubmit">确定</n-button>
        </div>
      </template>
    </n-card>
  </n-modal>
</template>

<script setup>
import { ref, onMounted, h, computed } from 'vue'
import { NButton, NSpace, NInputNumber, NTreeSelect, useMessage, useDialog } from 'naive-ui'
import { getCategoryTree, createCategory, updateCategory, deleteCategory } from '@/api/category'

const message = useMessage()
const dialog = useDialog()

const data = ref([])
const loading = ref(false)
const showModal = ref(false)
const editingId = ref(null)
const formRef = ref(null)
const formData = ref({ name: '', parentId: 0, sortOrder: 0 })

const rowKey = (row) => row.id

const columns = [
  { title: '分类名称', key: 'name', width: 180, ellipsis: { tooltip: true } },
  { title: '排序', key: 'sortOrder', width: 80 },
  {
    title: '操作',
    key: 'actions',
    width: 220,
    render(row) {
      return h(NSpace, null, {
        default: () => [
          h(NButton, { text: true, type: 'primary', size: 'small', onClick: (e) => { e?.stopPropagation?.(); openModal(row) } }, { default: () => '编辑' }),
          h(NButton, { text: true, type: 'info', size: 'small', onClick: (e) => { e?.stopPropagation?.(); openModal({ id: row.id, name: '' }) } }, { default: () => '添加子分类' }),
          h(NButton, { text: true, type: 'error', size: 'small', onClick: (e) => { e?.stopPropagation?.(); handleDelete(row) } }, { default: () => '删除' }),
        ],
      })
    },
  },
]

const parentOptions = computed(() => {
  if (!editingId.value) return data.value
  return filterSelf(data.value, editingId.value)
})

function filterSelf(nodes, excludeId) {
  return nodes
    .filter(n => n.id !== excludeId)
    .map(n => ({ ...n, children: n.children ? filterSelf(n.children, excludeId) : undefined }))
}

async function fetchData() {
  loading.value = true
  try {
    data.value = await getCategoryTree()
  } finally {
    loading.value = false
  }
}

function openModal(row) {
  if (row && row.id && row.name) {
    editingId.value = row.id
    formData.value = { name: row.name, parentId: row.parentId || 0, sortOrder: row.sortOrder || 0 }
  } else if (row && row.id) {
    editingId.value = null
    formData.value = { name: '', parentId: row.id, sortOrder: 0 }
  } else {
    editingId.value = null
    formData.value = { name: '', parentId: 0, sortOrder: 0 }
  }
  showModal.value = true
}

async function handleSubmit() {
  const payload = { ...formData.value, parentId: formData.value.parentId || 0 }
  if (editingId.value) {
    await updateCategory(editingId.value, payload)
    message.success('修改成功')
  } else {
    await createCategory(payload)
    message.success('创建成功')
  }
  showModal.value = false
  fetchData()
}

function handleDelete(row) {
  dialog.error({
    title: '确认删除',
    content: `确定要删除「${row.name}」吗？`,
    positiveText: '删除',
    negativeText: '取消',
    onPositiveClick: async () => {
      await deleteCategory(row.id)
      message.success('删除成功')
      fetchData()
    },
  })
}

onMounted(() => fetchData())
</script>
