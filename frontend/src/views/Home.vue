<template>
  <div class="page">
    <div class="dot-background"></div>
    <div class="content">
      <div class="relative">
        <!-- Hero + 弹幕 -->
        <section class="relative overflow-hidden">
          <DanmakuPlayer>
            <div class="relative max-w-4xl mx-auto px-6 py-20 md:py-28 flex flex-col items-center text-center">
              <div class="w-24 h-24 md:w-28 md:h-28 rounded-full overflow-hidden shadow-lg mb-6 ring-2 ring-white/80">
                <img src="/xiaren.png" alt="头像" class="avatar w-full h-full object-cover" />
              </div>
              <h1 class="title text-3xl md:text-5xl font-bold tracking-tight text-slate-900">
                <div class="duration-300 ease-out inline-block hover:scale-105">
                  {{ siteConfig.siteName }}
                </div>
              </h1>
              <p v-if="siteConfig.slogan"
                class="slogan mt-4 text-base md:text-lg text-slate-500 max-w-xl leading-relaxed">
                {{ siteConfig.slogan }}
              </p>
            </div>
          </DanmakuPlayer>
        </section>

        <!-- 最新文章 -->
        <section class="max-w-4xl mx-auto px-6 py-12">
          <div class="flex items-center justify-between mb-6">
            <h2 class="text-xl font-semibold text-slate-900">最新文章</h2>
            <button
              class="text-sm text-slate-600 hover:text-slate-900 inline-flex items-center gap-1 px-3 py-1.5 rounded-full bg-white/70 backdrop-blur-md border border-slate-200/80 shadow-sm hover:bg-white hover:shadow-md transition-all"
              @click="goArticles">
              查看全部
              <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
              </svg>
            </button>
          </div>

          <n-spin :show="loading">
            <div v-if="articles.length === 0 && !loading" class="text-center text-slate-400 py-16">
              暂无文章
            </div>

            <div class="bg-white rounded-2xl border border-slate-100 shadow-sm overflow-hidden article-list">
              <div v-for="article in articles" :key="article.id"
                class="article-item group flex gap-5 px-6 py-5 cursor-pointer transition-colors duration-200 hover:bg-slate-50/70"
                @click="goDetail(article.id)">
                <div class="flex-1 min-w-0 flex flex-col">
                  <h3
                    class="text-lg font-semibold text-slate-900 mb-2 line-clamp-1 group-hover:text-blue-600 transition-colors">
                    {{ article.title }}
                  </h3>
                  <p v-if="article.summary" class="text-slate-500 text-sm leading-relaxed mb-4 line-clamp-2">
                    {{ article.summary }}
                  </p>
                  <div class="mt-auto flex items-center gap-4 text-xs text-slate-400">
                    <span>{{ formatDate(article.createTime) }}</span>
                    <span class="inline-flex items-center gap-1">
                      <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                          d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                          d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                      </svg>
                      {{ article.viewCount }}
                    </span>
                  </div>
                </div>

                <div v-if="article.coverUrl" class="shrink-0 w-40 h-28 rounded-lg overflow-hidden bg-slate-100">
                  <img :src="article.coverUrl"
                    class="w-full h-full object-cover transition-transform duration-500 group-hover:scale-[1.04]" />
                </div>
              </div>
            </div>
          </n-spin>
        </section>
        <!-- 最近小记 -->
        <section class="max-w-4xl mx-auto px-6 py-12">
          <div class="flex items-center justify-between mb-6">
            <h2 class="text-xl font-semibold text-slate-900">最近小记</h2>
            <button
              class="text-sm text-slate-600 hover:text-slate-900 inline-flex items-center gap-1 px-3 py-1.5 rounded-full bg-white/70 backdrop-blur-md border border-slate-200/80 shadow-sm hover:bg-white hover:shadow-md transition-all"
              @click="goNotes">
              查看全部
              <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
              </svg>
            </button>
          </div>

          <n-spin :show="noteLoading">
            <div v-if="notes.length === 0 && !noteLoading" class="text-center text-slate-400 py-16">
              暂无小记
            </div>

            <div class="rounded-2xl overflow-hidden note-list">
              <div v-for="note in notes" :key="note.id" class="note-item px-6 py-4">
                <NoteContent :note="note" :ref="el => { if (el) noteRefs[note.id] = el }" />
              </div>
            </div>
          </n-spin>
        </section>
      </div>
    </div>
    <div class="footer-legal h-14 w-full border-t-2 bg-white flex justify-center items-center">
      <a href="https://beian.miit.gov.cn/" class="no-underline text-gray-500">{{ icpRecord }}</a>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { NSpin } from 'naive-ui'
import { pageArticles } from '@/api/article'
import { pageNotes } from '@/api/note'
import { getSiteConfig } from '@/api/siteConfig'
import DanmakuPlayer from '@/components/DanmakuPlayer.vue'
import NoteContent from '@/components/NoteContent.vue'
import { useSeo } from '@/composables/useSeo'

useSeo()

const router = useRouter()
const siteConfig = ref({ siteName: 'vv9的小站', slogan: '行到水穷处，坐看云起时。' })
const articles = ref([])
const loading = ref(false)
const notes = ref([])
const noteLoading = ref(false)
const noteRefs = {}
const icpRecord = import.meta.env.VITE_ICP_RECORD || 'ICP备案中...'

function formatDate(d) {
  if (!d) return '-'
  return new Date(d).toLocaleDateString('zh-CN')
}

function goArticles() {
  router.push({ name: 'article' })
}

function goDetail(id) {
  router.push({ name: 'article-detail', params: { id } })
}

function goNotes() {
  router.push({ name: 'notes' })
}

async function fetchLatest() {
  loading.value = true
  try {
    const res = await pageArticles({
      current: 1,
      size: 5,
      status: 1,
    })
    articles.value = res.records
  } finally {
    loading.value = false
  }
}

async function fetchLatestNotes() {
  noteLoading.value = true
  try {
    const res = await pageNotes({ current: 1, size: 5 })
    notes.value = res.records.map(n => ({
      ...n,
      _expanded: false,
      _hasOverflow: false,
      _fullHeight: 0,
      _revealing: false,
    }))
    await nextTick()
    Object.values(noteRefs).forEach(c => c.checkOverflow())
  } finally {
    noteLoading.value = false
  }
}

/**
 * 拉取站点配置并覆盖默认值,同时同步 SEO(title/description)。
 * 接口失败时保留 ref 初始默认值,首页不白屏。
 */
async function fetchSiteConfig() {
  try {
    const data = await getSiteConfig()
    siteConfig.value = {
      siteName: data.siteName || siteConfig.value.siteName,
      slogan: data.slogan ?? '',
    }
    useSeo({ siteName: siteConfig.value.siteName, description: siteConfig.value.slogan })
  } catch { /* 静默,保留默认值 */ }
}

onMounted(() => {
  fetchSiteConfig()
  fetchLatest()
  fetchLatestNotes()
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

.article-list .article-item+.article-item {
  border-top: 1px solid #e5e7eb;
}

.note-list {
  background: #fcfdff;
  border: 1px solid #eef2f7;
  box-shadow:
    0 1px 2px rgba(15, 23, 42, .03),
    0 8px 24px rgba(15, 23, 42, .04);
  transition:
    box-shadow .28s cubic-bezier(.22, 1, .36, 1),
    border-color .28s cubic-bezier(.22, 1, .36, 1);
}

.note-list:hover {
  box-shadow: 0 12px 32px rgba(15, 23, 42, .07);
  border-color: #dbeafe;
}

.note-list .note-item+.note-item {
  border-top: 1px solid #eef2f7;
}


/* 关键帧：呼吸效果 */
@keyframes breathing {
  0% {
    transform: scale(1);
  }

  50% {
    transform: scale(1.04);
  }

  100% {
    transform: scale(1);
  }
}

.avatar {
  animation: breathing 3s ease-in-out infinite;
}

/* 渐入效果 */
@keyframes fadeUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.title {
  animation: fadeUp .8s ease forwards;
}

/* 模糊渐入 */
@keyframes fadeBlurUp {
  from {
    opacity: 0;
    filter: blur(12px);
    transform: translateY(12px);
  }

  to {
    opacity: 1;
    filter: blur(0);
    transform: translateY(0);
  }
}

.slogan {
  opacity: 0;

  animation:
    fadeBlurUp .8s ease forwards;

  animation-delay: .4s;
}
</style>
