<template>
  <div class="comment-form">
    <div v-if="replyToName" class="flex items-center justify-between mb-2 text-sm text-slate-500">
      <span>回复 @{{ replyToName }}</span>
      <n-button text size="tiny" @click="$emit('cancel')">取消</n-button>
    </div>

    <n-input
      v-model:value="form.content"
      type="textarea"
      :autosize="{ minRows: 2, maxRows: 6 }"
      :placeholder="replyToName ? `回复 @${replyToName}...` : '写下你的评论...'"
      ref="contentInput"
    />

    <div class="flex items-center justify-between mt-2">
      <span v-if="!isLoggedIn" class="text-xs text-slate-400">访客模式，昵称将自动生成</span>
      <span v-else class="text-xs text-slate-400">博主身份</span>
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
})

onMounted(async () => {
  if (props.autoFocus) {
    await nextTick()
    contentInput.value?.focus()
  }
})

const canSubmit = computed(() => form.value.content.trim().length > 0)

async function submit() {
  if (!canSubmit.value) return
  submitting.value = true
  try {
    const payload = {
      content: form.value.content.trim(),
      parentId: props.parentId || 0,
      replyToId: props.replyToId,
    }
    await createComment(props.articleId, payload)
    message.success('评论已发布')
    form.value.content = ''
    emit('success')
  } finally {
    submitting.value = false
  }
}
</script>
