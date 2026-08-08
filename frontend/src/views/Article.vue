<template>
  <div class="relative min-h-screen">
    <div class="max-w-4xl mx-auto px-6 pt-12 pb-16">
      <div class="mb-10">
        <h1 class="text-3xl md:text-4xl font-semibold tracking-tight text-slate-900">文章</h1>
        <p class="mt-2 text-slate-500">浏览所有公开发布的内容</p>
      </div>

      <div
        class="sticky top-4 z-20 mb-10 -mx-2 px-2 py-3 rounded-2xl bg-white/60 backdrop-blur-xl border border-white/50 shadow-sm"
      >
        <div class="flex gap-2 overflow-x-auto hide-scrollbar">
          <span
            v-for="item in categoryPills"
            :key="item.id ?? 'all'"
            class="shrink-0 px-4 py-1.5 rounded-full text-sm cursor-pointer transition-all duration-300 border"
            :class="activeId === item.id
              ? 'bg-slate-900 text-white border-slate-900 shadow-sm'
              : 'bg-white/70 text-slate-600 border-slate-100 hover:border-slate-300 hover:text-slate-900'"
            @click="selectCategory(item.id)"
          >
            {{ item.name }}
          </span>
        </div>
      </div>

      <n-spin :show="loading">
        <div
          v-if="articles.length === 0 && !loading"
          class="text-center text-slate-400 py-24"
        >
          暂无文章
        </div>

        <div class="bg-white rounded-2xl border border-slate-100 shadow-sm overflow-hidden article-list">
          <div
            v-for="article in articles"
            :key="article.id"
            class="article-item group flex gap-5 px-6 py-5 cursor-pointer transition-colors duration-200 hover:bg-slate-50/70"
            @click="goDetail(article.id)"
          >
            <div class="flex-1 min-w-0 flex flex-col">
              <h3 class="text-lg font-semibold text-slate-900 mb-2 line-clamp-1 group-hover:text-primary-600 transition-colors">
                {{ article.title }}
              </h3>
              <p
                v-if="article.summary"
                class="text-slate-500 text-sm leading-relaxed mb-4 line-clamp-2"
              >
                {{ article.summary }}
              </p>
              <div class="mt-auto flex items-center gap-4 text-xs text-slate-400">
                <span>{{ formatDate(article.createTime) }}</span>
                <span class="inline-flex items-center gap-1">
                  <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                  </svg>
                  {{ article.viewCount }}
                </span>
              </div>
            </div>

            <div
              v-if="article.coverUrl"
              class="shrink-0 w-40 h-28 rounded-lg overflow-hidden bg-slate-100"
            >
              <img
                :src="article.coverUrl"
                class="w-full h-full object-cover transition-transform duration-500 group-hover:scale-[1.04]"
              />
            </div>
          </div>
        </div>

        <div v-if="total > pageSize" class="flex justify-center mt-12">
          <n-pagination
            v-model:page="currentPage"
            :page-size="pageSize"
            :item-count="total"
            @update:page="fetchArticles"
          />
        </div>
      </n-spin>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { NSpin, NPagination } from 'naive-ui'
import { pageArticles } from '@/api/article'
import { getCategoryList } from '@/api/category'
import { useSeo } from '@/composables/useSeo'

useSeo({ title: '文章', description: '浏览所有公开发布的内容' })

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
.hide-scrollbar {
  scrollbar-width: none;
  -ms-overflow-style: none;
}
.hide-scrollbar::-webkit-scrollbar {
  display: none;
}
.article-list .article-item + .article-item {
  border-top: 1px solid #e5e7eb;
}
</style>
