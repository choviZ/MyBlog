<template>
  <section class="mt-10">
    <h3 class="text-lg font-semibold text-slate-900 mb-4">评论 {{ total }}</h3>

    <CommentForm
      :article-id="articleId"
      :parent-id="0"
      class="mb-6"
      @success="onTopCommentSuccess"
    />

    <n-spin :show="loading">
      <div
        v-if="comments.length === 0 && !loading"
        class="text-center text-slate-400 py-12"
      >
        暂无评论，来说点什么吧
      </div>

      <div v-else class="space-y-5">
        <CommentItem
          v-for="c in comments"
          :key="c.id"
          :comment="c"
          :article-id="articleId"
          @replied="fetchComments"
        />
      </div>

      <div v-if="total > pageSize" class="flex justify-center mt-8">
        <n-pagination
          v-model:page="currentPage"
          :page-size="pageSize"
          :item-count="total"
          @update:page="fetchComments"
        />
      </div>
    </n-spin>
  </section>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { NSpin, NPagination } from 'naive-ui'
import { pageCommentsByArticle } from '@/api/comment'
import CommentForm from './CommentForm.vue'
import CommentItem from './CommentItem.vue'

const props = defineProps({
  articleId: { type: Number, required: true },
})

const comments = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

async function fetchComments() {
  loading.value = true
  try {
    const res = await pageCommentsByArticle(props.articleId, {
      current: currentPage.value,
      size: pageSize.value,
    })
    comments.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

function onTopCommentSuccess() {
  currentPage.value = 1
  fetchComments()
}

onMounted(fetchComments)
</script>
