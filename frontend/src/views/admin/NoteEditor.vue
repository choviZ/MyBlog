<template>
  <div class="note-editor">
    <n-input
      v-model:value="form.content"
      type="textarea"
      :autosize="{ minRows: 3, maxRows: 8 }"
      placeholder="三言两语记一下..."
    />

    <n-upload
      v-model:file-list="fileList"
      list-type="image-card"
      :max="9"
      accept="image/*"
      :custom-request="handleUpload"
    />

    <div class="flex justify-end mt-3">
      <n-button
        type="primary"
        :loading="submitting"
        :disabled="!form.content?.trim()"
        @click="handleSubmit"
      >
        {{ note ? '保存' : '发布' }}
      </n-button>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useMessage } from 'naive-ui'
import { uploadFile } from '@/api/file'
import { publishNote, updateNote } from '@/api/note'

const props = defineProps({
  note: { type: Object, default: null },
})
const emit = defineEmits(['success'])

const message = useMessage()
const submitting = ref(false)
const form = ref({ content: '', images: [] })
const fileList = ref([])

watch(
  () => props.note,
  (n) => {
    if (n) {
      form.value.content = n.content || ''
      form.value.images = [...(n.images || [])]
      fileList.value = (n.images || []).map((url, i) => ({
        id: `${i}-${url}`,
        name: `image-${i + 1}`,
        status: 'finished',
        url,
      }))
    }
  },
  { immediate: true },
)

async function handleUpload({ file, onFinish, onError }) {
  try {
    const res = await uploadFile(file.file)
    file.url = res.url
    onFinish()
  } catch (e) {
    message.error(`图片「${file.name}」上传失败`)
    onError()
  }
}

async function handleSubmit() {
  if (!form.value.content?.trim()) {
    message.warning('正文不能为空')
    return
  }
  const images = fileList.value.map((f) => f.url).filter(Boolean)
  if (images.length > 9) {
    message.warning('图片数量不能超过 9 张')
    return
  }
  submitting.value = true
  try {
    const payload = { content: form.value.content.trim(), images }
    if (props.note?.id) {
      await updateNote(props.note.id, payload)
      message.success('已保存')
    } else {
      await publishNote(payload)
      message.success('已发布')
      form.value.content = ''
      form.value.images = []
      fileList.value = []
    }
    emit('success')
  } finally {
    submitting.value = false
  }
}
</script>
