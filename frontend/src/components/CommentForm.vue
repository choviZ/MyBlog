<template>
  <div class="comment-form">
    <div v-if="replyToName" class="flex items-center justify-between mb-2 text-sm text-slate-500">
      <span>回复 @{{ replyToName }}</span>
      <n-button text size="tiny" @click="$emit('cancel')">取消</n-button>
    </div>

    <div v-if="!isLoggedIn" class="flex gap-2 mb-2">
      <n-input
        v-model:value="form.authorName"
        placeholder="昵称 *"
        size="small"
        class="flex-1"
      />
      <n-input
        v-model:value="form.authorEmail"
        placeholder="邮箱（选填）"
        size="small"
        class="flex-1"
      />
    </div>

    <n-input
      v-model:value="form.content"
      type="textarea"
      :autosize="{ minRows: 2, maxRows: 6 }"
      :placeholder="replyToName ? `回复 @${replyToName}...` : '写下你的评论...'"
      ref="contentInput"
    />

    <div class="flex justify-end mt-2">
      <n-button
        type="primary"
        size="small"
        :loading="submitting"
        :disabled="!canSubmit"
        @click="submit"
      >
        {{ replyToName ? '回复' : '发表' }}
      </n-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, nextTick, onMounted } from 'vue'
import { useMessage } from 'naive-ui'
import { useUserStore } from '@/stores/user'
import { createComment } from '@/api/comment'

const props = defineProps({
  articleId: { type: Number, required: true },
  parentId: { type: Number, default: 0 },
  replyToId: { type: Number, default: null },
  replyToName: { type: String, default: null },
  autoFocus: { type: Boolean, default: false },
})
const emit = defineEmits(['success', 'cancel'])

const userStore = useUserStore()
const message = useMessage()
const submitting = ref(false)
const contentInput = ref(null)

const isLoggedIn = computed(() => !!userStore.token)

const form = ref({
  content: '',
  authorName: '',
  authorEmail: '',
})

onMounted(async () => {
  if (props.autoFocus) {
    await nextTick()
    contentInput.value?.focus()
  }
})

const canSubmit = computed(() => {
  const contentOk = form.value.content.trim().length > 0
  const nameOk = isLoggedIn.value || form.value.authorName.trim().length > 0
  return contentOk && nameOk
})

async function submit() {
  if (!canSubmit.value) return
  submitting.value = true
  try {
    const payload = {
      content: form.value.content.trim(),
      authorName: isLoggedIn.value ? '博主' : form.value.authorName.trim(),
      authorEmail: form.value.authorEmail?.trim() || null,
      parentId: props.parentId || 0,
      replyToId: props.replyToId,
    }
    await createComment(props.articleId, payload)
    message.success(isLoggedIn.value ? '已发布' : '评论已发布')
    form.value.content = ''
    emit('success')
  } finally {
    submitting.value = false
  }
}
</script>
