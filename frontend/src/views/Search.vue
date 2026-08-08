<template>
  <div class="relative min-h-screen">
    <div class="max-w-4xl mx-auto px-6 pt-12 pb-16">
      <!-- 标题 + 搜索框 -->
      <div class="mb-10">
        <h1 class="text-3xl md:text-4xl font-semibold tracking-tight text-slate-900 mb-6">搜索</h1>
        <div class="flex items-center gap-2 bg-white/70 backdrop-blur-md rounded-full shadow-sm pl-6 pr-2 py-2 hover:shadow-md focus-within:shadow-md transition-all">
          <svg class="w-4 h-4 text-slate-400 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
          </svg>
          <input
            :value="keyword"
            @input="onInput($event.target.value)"
            type="text"
            placeholder="输入关键词搜索文章和小记..."
            class="flex-1 bg-transparent border-0 outline-none focus:outline-none text-base text-slate-700 placeholder-slate-400 min-w-0"
          />
          <button
            type="button"
            :disabled="!keyword.trim()"
            @click="commitSearch"
            class="shrink-0 px-5 py-2 rounded-full text-sm font-medium text-white bg-slate-800 hover:bg-slate-700 disabled:opacity-40 disabled:cursor-not-allowed transition-colors"
          >
            搜索
          </button>
        </div>
      </div>

      <!-- 空查询 -->
      <div v-if="!q" class="text-center text-slate-400 py-24">输入关键词开始搜索</div>

      <n-spin v-else :show="loading">
        <!-- 文章 section -->
        <section class="mb-12">
          <h2 class="text-lg font-semibold text-slate-900 mb-4">
            文章
            <span class="text-slate-400 text-sm font-normal">({{ articleTotal }})</span>
          </h2>
          <div
            v-if="articles.length === 0 && !loading"
            class="text-center text-slate-400 py-12"
          >
            没有匹配的文章
          </div>
          <div
            v-if="articles.length > 0"
            class="bg-white rounded-2xl border border-slate-100 shadow-sm overflow-hidden divide-y divide-slate-100"
          >
            <div
              v-for="article in articles"
              :key="article.id"
              class="group flex gap-5 px-6 py-5 cursor-pointer transition-colors duration-200 hover:bg-slate-50/70"
              @click="goArticle(article.id)"
            >
              <div class="flex-1 min-w-0 flex flex-col">
                <h3
                  class="text-lg font-semibold text-slate-900 mb-2 line-clamp-1 group-hover:text-primary-600 transition-colors"
                  v-html="highlight(article.title, q)"
                />
                <p
                  v-if="article.summary"
                  class="text-slate-500 text-sm leading-relaxed mb-4 line-clamp-2"
                  v-html="highlight(article.summary, q)"
                />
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
          <div v-if="articleTotal > articlePageSize" class="flex justify-center mt-6">
            <n-pagination
              v-model:page="articlePage"
              :page-size="articlePageSize"
              :item-count="articleTotal"
              @update:page="fetchArticles"
            />
          </div>
        </section>

        <!-- 小记 section -->
        <section>
          <h2 class="text-lg font-semibold text-slate-900 mb-4">
            小记
            <span class="text-slate-400 text-sm font-normal">({{ noteTotal }})</span>
          </h2>
          <div
            v-if="notes.length === 0 && !loading"
            class="text-center text-slate-400 py-12"
          >
            没有匹配的小记
          </div>
          <div
            v-if="notes.length > 0"
            class="bg-white rounded-2xl border border-slate-100 shadow-sm overflow-hidden divide-y divide-slate-100"
          >
            <div
              v-for="note in notes"
              :key="note.id"
              class="px-6 py-5"
            >
              <p
                class="text-slate-600 text-sm leading-relaxed line-clamp-2"
                v-html="highlight(note.content, q)"
              />
              <div class="mt-2 text-xs text-slate-400">{{ formatDate(note.createTime) }}</div>
            </div>
          </div>
          <div v-if="noteTotal > notePageSize" class="flex justify-center mt-6">
            <n-pagination
              v-model:page="notePage"
              :page-size="notePageSize"
              :item-count="noteTotal"
              @update:page="fetchNotes"
            />
          </div>
        </section>
      </n-spin>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, computed, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { NSpin, NPagination } from 'naive-ui'
import { pageArticles } from '@/api/article'
import { pageNotes } from '@/api/note'
import { useSeo } from '@/composables/useSeo'

useSeo({ title: '搜索', description: '搜索文章和小记' })

const route = useRoute()
const router = useRouter()

const keyword = ref(route.query.q || '')
const q = computed(() => (route.query.q || '').trim())

const loading = ref(false)
const articles = ref([])
const notes = ref([])
const articleTotal = ref(0)
const noteTotal = ref(0)
const articlePage = ref(1)
const notePage = ref(1)
const articlePageSize = 10
const notePageSize = 10

let inputTimer = null

/**
 * 输入框防抖:300ms 内连续输入只触发一次路由更新,
 * 避免每按一键就发请求。空值时清空 query。
 */
function onInput(val) {
  keyword.value = val
  clearTimeout(inputTimer)
  inputTimer = setTimeout(() => {
    const trimmed = (val || '').trim()
    router.replace({ query: trimmed ? { q: trimmed } : {} })
  }, 300)
}

/**
 * 立即提交搜索(跳过防抖),供「搜索」按钮点击调用。
 */
function commitSearch() {
  clearTimeout(inputTimer)
  const trimmed = (keyword.value || '').trim()
  router.replace({ query: trimmed ? { q: trimmed } : {} })
}

onUnmounted(() => clearTimeout(inputTimer))

watch(q, () => {
  articlePage.value = 1
  notePage.value = 1
  fetchBoth()
}, { immediate: true })

/**
 * 路由 query 变化时并行拉取文章和小记搜索结果。
 * 文章固定传 status=1,草稿不进搜索结果;
 * 新关键词重置分页到第 1 页。
 */
async function fetchBoth() {
  const query = q.value
  if (!query) {
    articles.value = []
    notes.value = []
    articleTotal.value = 0
    noteTotal.value = 0
    return
  }
  loading.value = true
  try {
    const [artRes, noteRes] = await Promise.all([
      pageArticles({ keyword: query, status: 1, current: articlePage.value, size: articlePageSize }),
      pageNotes({ keyword: query, current: notePage.value, size: notePageSize }),
    ])
    articles.value = artRes.records || []
    articleTotal.value = artRes.total || 0
    notes.value = noteRes.records || []
    noteTotal.value = noteRes.total || 0
  } catch (e) {
    /* 静默 */
  } finally {
    loading.value = false
  }
}

/** 文章分页翻页:仅刷新文章列表,不影响小记。 */
async function fetchArticles() {
  const query = q.value
  if (!query) return
  try {
    const res = await pageArticles({ keyword: query, status: 1, current: articlePage.value, size: articlePageSize })
    articles.value = res.records || []
    articleTotal.value = res.total || 0
  } catch (e) { /* 静默 */ }
}

/** 小记分页翻页:仅刷新小记列表,不影响文章。 */
async function fetchNotes() {
  const query = q.value
  if (!query) return
  try {
    const res = await pageNotes({ keyword: query, current: notePage.value, size: notePageSize })
    notes.value = res.records || []
    noteTotal.value = res.total || 0
  } catch (e) { /* 静默 */ }
}

/** 点击文章卡片跳转详情页。 */
function goArticle(id) {
  router.push({ name: 'article-detail', params: { id } })
}

/**
 * HTML 转义:把 & < > " ' 替换成实体,防止搜索结果中的
 * 用户内容被当 HTML 解析。highlight() 渲染到 v-html 前必须先转义。
 */
function escapeHtml(s) {
  return String(s ?? '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;')
}

/** 转义正则特殊字符,用于把用户输入的关键词安全地构造 RegExp。 */
function escapeRegExp(s) {
  return String(s).replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
}

/**
 * 关键词高亮(防 XSS):先对 text 和 kw 做 HTML 转义,
 * 再用转义后的 kw 构造正则,匹配处包 <mark>。
 * 因所有用户内容已转义,唯一注入的原始标签是 <mark>,安全。
 */
function highlight(text, kw) {
  if (!text) return ''
  const escaped = escapeHtml(text)
  if (!kw) return escaped
  const re = new RegExp(escapeRegExp(escapeHtml(kw)), 'gi')
  return escaped.replace(re, '<mark>$&</mark>')
}

/** 日期格式化为 zh-CN 短日期(如 2026/7/11)。 */
function formatDate(d) {
  if (!d) return ''
  return new Date(d).toLocaleDateString('zh-CN')
}
</script>

<style scoped>
mark {
  background-color: rgb(254 240 138);
  color: rgb(30 41 59);
  padding: 0 2px;
  border-radius: 2px;
}
</style>
