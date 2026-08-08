<template>
  <div class="min-h-screen">
    <div class="w-[1080px] max-w-full mx-auto px-6 py-[50px]">
      <!-- 返回按钮 -->
      <div
        class="text-slate-500 text-sm mb-6 inline-block cursor-pointer hover:text-slate-900 transition-colors"
        @click="$router.back()"
      >
        ← 返回小记列表
      </div>

      <n-spin :show="loading">
        <template v-if="note">
          <!-- 文章主体 -->
          <div
            class="bg-white rounded-[24px] p-[42px] shadow-[0_10px_40px_rgba(15,23,42,0.06)] max-sm:p-5 max-sm:rounded-[16px]"
          >
            <div class="text-[32px] font-bold max-sm:text-2xl">{{ noteTitle }}</div>

            <div class="flex items-center gap-4 text-slate-400 text-sm mt-[18px]">
              <span>{{ formatDate(note.createTime) }}</span>
            </div>

            <div class="mt-8">
              <MdPreview :model-value="displayContent" class="note-detail-md" />
            </div>

            <!-- 图片画廊 -->
            <div
              v-if="note.images?.length"
              class="gallery grid grid-cols-[2fr_1fr] gap-[10px] mt-8 max-sm:grid-cols-1"
            >
              <div class="h-[310px] max-sm:h-[220px]">
                <n-image :src="note.images[0]" :preview-src="note.images[0]" />
              </div>
              <div v-if="note.images.length > 1">
                <div class="h-[150px] max-sm:h-[180px]">
                  <n-image :src="note.images[1]" :preview-src="note.images[1]" />
                </div>
                <div v-if="note.images.length > 2" class="h-[150px] max-sm:h-[180px] mt-[10px]">
                  <n-image :src="note.images[2]" :preview-src="note.images[2]" />
                </div>
              </div>
            </div>

            <!-- 上一篇 / 下一篇 -->
            <div class="flex justify-end gap-3 mt-[30px]">
              <div
                class="px-5 py-2.5 rounded-[20px] border border-slate-200 text-slate-500 text-sm transition-all"
                :class="note.prevId
                  ? 'cursor-pointer hover:border-primary-300 hover:text-primary-600'
                  : 'opacity-40 cursor-not-allowed'"
                @click="goNote(note.prevId)"
              >
                ‹ 上一篇
              </div>
              <div
                class="px-5 py-2.5 rounded-[20px] border border-slate-200 text-slate-500 text-sm transition-all"
                :class="note.nextId
                  ? 'cursor-pointer hover:border-primary-300 hover:text-primary-600'
                  : 'opacity-40 cursor-not-allowed'"
                @click="goNote(note.nextId)"
              >
                下一篇 ›
              </div>
            </div>
          </div>
        </template>

        <!-- 空状态 -->
        <div v-if="!note && !loading" class="text-center text-slate-400 py-20 text-[15px]">
          小记不存在
        </div>
      </n-spin>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { NSpin, NImage } from 'naive-ui'
import { MdPreview } from 'md-editor-v3'
import 'md-editor-v3/lib/preview.css'
import { getNoteDetail } from '@/api/note'
import { useSeo } from '@/composables/useSeo'

const route = useRoute()
const router = useRouter()
const note = ref(null)
const loading = ref(false)
const noteTitle = ref('')
const displayContent = ref('')

function formatDate(d) {
  if (!d) return '-'
  return new Date(d).toLocaleString('zh-CN', { hour12: false })
}

function extractTitle(content) {
  if (!content) return { title: '小记', body: '' }
  const match = content.match(/^#\s+(.+)$/m)
  if (match) {
    return {
      title: match[1],
      body: content.replace(/^#\s+.+\n?/, '')
    }
  }
  return {
    title: content.slice(0, 30),
    body: content
  }
}

function goNote(id) {
  if (!id) return
  window.scrollTo(0, 0)
  router.push({ name: 'note-detail', params: { id } })
}

async function loadNote() {
  loading.value = true
  try {
    const noteData = await getNoteDetail(route.params.id)
    note.value = noteData
    const { title, body } = extractTitle(noteData.content)
    noteTitle.value = title
    displayContent.value = body
    useSeo({ title: `小记 - ${title}` })
  } finally {
    loading.value = false
  }
}

watch(() => route.params.id, loadNote, { immediate: true })
</script>

<!-- 正文/画廊样式：与 ArticleDetail 一致，用全局样式块避开 deep 选择器 -->
<style>
.note-detail-md .md-editor-preview {
  font-size: 15px;
  line-height: 2;
  color: #475569;
}

.note-detail-md .md-editor-preview p {
  margin-bottom: 20px;
}

.note-detail-md .md-editor-preview img {
  max-width: 100%;
  border-radius: 8px;
}

.note-detail-md .md-editor-preview blockquote {
  border-left: 3px solid #5eead4;
  padding-left: 16px;
  color: #64748b;
}

.note-detail-md .md-editor-preview pre {
  border-radius: 8px;
  background: #f8fafc;
}

.note-detail-md :is(h2, h3, h4) {
  scroll-margin-top: 2rem;
}

/* 画廊图片撑满容器 */
.gallery .n-image {
  width: 100%;
  height: 100%;
}

.gallery .n-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 14px;
}
</style>
