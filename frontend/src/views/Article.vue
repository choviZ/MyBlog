<template>
  <div class="max-w-5xl mx-auto px-6 py-8">
    <div class="flex flex-wrap gap-2 mb-8">
      <span
        v-for="item in categoryPills"
        :key="item.id ?? 'all'"
        class="px-4 py-1.5 rounded-full text-sm cursor-pointer transition border"
        :class="activeId === item.id
          ? 'bg-blue-500 text-white border-blue-500'
          : 'bg-white text-gray-600 border-gray-200 hover:border-blue-400 hover:text-blue-500'"
        @click="selectCategory(item.id)"
      >
        {{ item.name }}
      </span>
    </div>

    <n-spin :show="loading">
      <div v-if="articles.length === 0 && !loading" class="text-center text-gray-400 py-16">
        暂无文章
      </div>
      <div class="grid grid-cols-1 md:grid-cols-2 gap-5">
        <div
          v-for="article in articles"
          :key="article.id"
          class="bg-white rounded-xl border border-gray-100 hover:shadow-lg transition cursor-pointer overflow-hidden"
          @click="goDetail(article.id)"
        >
          <img
            v-if="article.coverUrl"
            :src="article.coverUrl"
            class="w-full h-44 object-cover"
          />
          <div class="p-5">
            <h3 class="text-lg font-semibold mb-2 line-clamp-1">{{ article.title }}</h3>
            <p v-if="article.summary" class="text-gray-500 text-sm mb-3 line-clamp-2">
              {{ article.summary }}
            </p>
            <div class="flex items-center justify-between text-xs text-gray-400">
              <span>{{ formatDate(article.createTime) }}</span>
              <span>浏览 {{ article.viewCount }}</span>
            </div>
          </div>
        </div>
      </div>

      <div v-if="total > pageSize" class="flex justify-center mt-8">
        <n-pagination
          v-model:page="currentPage"
          :page-size="pageSize"
          :item-count="total"
          @update:page="fetchArticles"
        />
      </div>
    </n-spin>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { NSpin, NPagination } from 'naive-ui'
import { pageArticles } from '@/api/article'
import { getCategoryList } from '@/api/category'

const router = useRouter()

const categories = ref([])
const articles = ref([])
const loading = ref(false)
const activeId = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const categoryPills = computed(() => [
  { id: null, name: '全部' },
  ...categories.value,
])

function formatDate(d) {
  if (!d) return '-'
  return new Date(d).toLocaleDateString('zh-CN')
}

async function fetchCategories() {
  categories.value = await getCategoryList()
}

async function fetchArticles() {
  loading.value = true
  try {
    const params = {
      current: currentPage.value,
      size: pageSize.value,
      status: 1,
    }
    if (activeId.value != null) params.categoryId = activeId.value
    const res = await pageArticles(params)
    articles.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

function selectCategory(id) {
  activeId.value = id
  currentPage.value = 1
  fetchArticles()
}

function goDetail(id) {
  router.push({ name: 'article-detail', params: { id } })
}

onMounted(async () => {
  await fetchCategories()
  await fetchArticles()
})
</script>

<style scoped>
.line-clamp-1 {
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.line-clamp-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
