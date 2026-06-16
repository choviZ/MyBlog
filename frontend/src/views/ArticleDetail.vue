<template>
  <div class="max-w-3xl mx-auto p-8">
    <n-card class="rounded-2xl">
      <n-spin :show="loading">
        <template v-if="article">
          <h1 class="text-3xl font-bold mb-4">{{ article.title }}</h1>
          <div class="text-sm text-gray-500 mb-6 flex gap-4">
            <span>发布时间：{{ formatDate(article.createTime) }}</span>
            <span>浏览量：{{ article.viewCount }}</span>
          </div>
          <n-image v-if="article.coverUrl" :src="article.coverUrl" class="mb-6 rounded" object-fit="cover" />
          <p v-if="article.summary" class="text-gray-600 italic mb-6 border-l-4 pl-4">
            {{ article.summary }}
          </p>
          <MdPreview :model-value="article.content || ''" />
        </template>
      </n-spin>
    </n-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { NSpin, NImage } from 'naive-ui'
import { MdPreview } from 'md-editor-v3'
import 'md-editor-v3/lib/preview.css'
import { getArticleDetail } from '@/api/article'

const route = useRoute()
const article = ref(null)
const loading = ref(false)

function formatDate(d) {
  if (!d) return '-'
  return new Date(d).toLocaleString('zh-CN', { hour12: false })
}

onMounted(async () => {
  loading.value = true
  try {
    article.value = await getArticleDetail(route.params.id)
  } finally {
    loading.value = false
  }
})
</script>
