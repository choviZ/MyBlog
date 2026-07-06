<template>
  <div class="comment-item">
    <div class="flex items-center gap-2 mb-1 text-sm flex-wrap">
      <span class="font-medium text-slate-700">{{ comment.authorName }}</span>
      <n-tag v-if="comment.userId" size="tiny" type="primary" round>博主</n-tag>
      <span v-if="comment.replyToName" class="text-slate-400 text-xs">
        回复 @{{ comment.replyToName }}
      </span>
      <span class="text-slate-400 text-xs ml-auto">{{ formatDate(comment.createTime) }}</span>
    </div>

    <div class="text-slate-800 text-sm whitespace-pre-wrap break-words">{{ comment.content }}</div>

    <div class="mt-1.5">
      <n-button text size="tiny" @click="toggleReply">{{ showReplyForm ? '取消' : '回复' }}</n-button>
    </div>

    <CommentForm
      v-if="showReplyForm"
      :article-id="articleId"
      :parent-id="topId"
      :reply-to-id="comment.id"
      :reply-to-name="comment.authorName"
      :auto-focus="true"
      class="mt-2"
      @success="onReplySuccess"
      @cancel="showReplyForm = false"
    />

    <div v-if="isTop && comment.replies?.length" class="mt-3 pl-4 border-l border-slate-100 space-y-3">
      <CommentItem
        v-for="r in comment.replies"
        :key="r.id"
        :comment="r"
        :article-id="articleId"
        :top-id="topId"
        @replied="$emit('replied')"
      />
      <div v-if="comment.replyCount > comment.replies.length" class="text-xs text-slate-400 pl-1">
        共 {{ comment.replyCount }} 条回复，当前显示前 {{ comment.replies.length }} 条
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { NButton, NTag } from 'naive-ui'
import CommentForm from './CommentForm.vue'

const props = defineProps({
  comment: { type: Object, required: true },
  articleId: { type: Number, required: true },
  topId: { type: Number, default: null },
})
const emit = defineEmits(['replied'])

const showReplyForm = ref(false)

const isTop = computed(() => Number(props.comment.parentId) === 0)
const topId = computed(() => {
  if (props.topId) return props.topId
  if (isTop.value) return props.comment.id
  return props.comment.parentId
})

function formatDate(d) {
  if (!d) return '-'
  return new Date(d).toLocaleString('zh-CN', { hour12: false })
}

function toggleReply() {
  showReplyForm.value = !showReplyForm.value
}

function onReplySuccess() {
  showReplyForm.value = false
  emit('replied')
}
</script>
