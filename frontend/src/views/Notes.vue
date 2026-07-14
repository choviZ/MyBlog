<template>
  <div class="relative min-h-screen">
    <div class="max-w-4xl mx-auto px-6 pt-12 pb-16">
      <div class="mb-10">
        <h1 class="text-3xl md:text-4xl font-semibold tracking-tight text-slate-900">小计</h1>
        <p class="mt-2 text-slate-500">三言两语，随手记下的碎片</p>
      </div>

      <n-spin :show="loading">
        <div
          v-if="notes.length === 0 && !loading"
          class="text-center text-slate-400 py-24"
        >
          暂无小计
        </div>

        <div class="relative pl-8 note-timeline">
          <div class="absolute left-3 top-3 bottom-3 w-px bg-slate-200" />

          <div
            v-for="note in notes"
            :key="note.id"
            class="relative mb-8 last:mb-0"
          >
            <div class="absolute -left-6 top-1.5 w-3 h-3 rounded-full bg-white border-2 border-slate-300 shadow-sm" />

            <div class="rounded-2xl px-5 py-4 note-card">
              <div
                class="note-content"
                :class="{
                  'note-clamped': !note._expanded,
                  'note-expanded': note._expanded && note._fullHeight
                }"
                :ref="el => setContentRef(note.id, el)"
                :style="note._expanded && note._fullHeight
                  ? { maxHeight: note._fullHeight + 'px' }
                  : {}"
              >
                <div class="note-content-inner" :class="{ 'content-reveal': note._revealing }">
                  <MdPreview :model-value="note.content || ''" class="note-md" />
                </div>
                <div v-if="!note._expanded && note._hasOverflow" class="note-fade" />
              </div>

              <div v-if="note._hasOverflow" class="flex justify-end mt-2">
                <button class="expand-btn" @click="toggleExpand(note)">
                  <span>{{ note._expanded ? '收起' : '展开全文' }}</span>
                  <span class="expand-arrow" :class="{ 'arrow-up': note._expanded }">→</span>
                </button>
              </div>

              <div v-if="note.images?.length" class="note-images mt-3">
                <n-image-group>
                  <div class="grid gap-2" :class="gridClass(note.images.length)">
                    <n-image
                      v-for="(url, i) in note.images"
                      :key="i"
                      :src="url"
                      :preview-src="url"
                      object-fit="cover"
                      class="rounded-lg overflow-hidden"
                    />
                  </div>
                </n-image-group>
              </div>

              <div class="flex justify-end mt-3">
                <span class="text-xs text-slate-400">{{ formatDate(note.createTime) }}</span>
              </div>
            </div>
          </div>
        </div>

        <div v-if="total > pageSize" class="flex justify-center mt-12">
          <n-pagination
            v-model:page="currentPage"
            :page-size="pageSize"
            :item-count="total"
            @update:page="fetchNotes"
          />
        </div>
      </n-spin>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { NSpin, NPagination, NImage, NImageGroup } from 'naive-ui'
import { MdPreview } from 'md-editor-v3'
import 'md-editor-v3/lib/preview.css'
import { pageNotes } from '@/api/note'
import { useSeo } from '@/composables/useSeo'

useSeo({ title: '小计', description: '三言两语，随手记下的碎片' })

const notes = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const contentRefs = {}

function formatDate(d) {
  if (!d) return '-'
  return new Date(d).toLocaleString('zh-CN', { hour12: false })
}

function gridClass(count) {
  if (count === 1) return 'grid-cols-1 max-w-md'
  if (count <= 4) return 'grid-cols-2 max-w-md'
  return 'grid-cols-3 max-w-lg'
}

function setContentRef(id, el) {
  if (el) {
    contentRefs[id] = el
  } else {
    delete contentRefs[id]
  }
}

async function toggleExpand(note) {
  const el = contentRefs[note.id]
  if (!el) return

  if (note._expanded) {
    // 收起
    const inner = el.querySelector('.note-content-inner')
    note._revealing = false

    // 内层先淡出（走 base .note-content-inner 的 transition: 0.25s）
    if (inner) {
      inner.style.opacity = '0'
      inner.style.transform = 'translateY(4px)'
    }

    // 等内层淡出起跑后再收高度
    setTimeout(() => {
      note._expanded = false
      // 等 max-height 收起动画结束后清除 inline styles，恢复摘要可见
      setTimeout(() => {
        if (inner) {
          inner.style.opacity = ''
          inner.style.transform = ''
        }
      }, 400)
    }, 60)
  } else {
    // 展开：先测量真实内容高度
    el.style.transition = 'none'
    el.style.maxHeight = 'none'
    const fullHeight = el.scrollHeight
    el.style.maxHeight = ''
    el.offsetHeight // force reflow
    el.style.transition = ''

    note._fullHeight = fullHeight
    // 触发 max-height 展开动画
    note._expanded = true
    await nextTick()

    // 内层：先设置起始态（无 transition，瞬间生效），再切到 .content-reveal 做浮现
    const inner = el.querySelector('.note-content-inner')
    if (inner) {
      inner.style.transition = 'none'
      inner.style.opacity = '0'
      inner.style.transform = 'translateY(8px)'
      inner.offsetHeight // force reflow，锁定起始态
      inner.style.transition = ''
      inner.style.opacity = ''
      inner.style.transform = ''
      note._revealing = true
    }
  }
}

function checkOverflow() {
  setTimeout(() => {
    notes.value.forEach(note => {
      const el = contentRefs[note.id]
      if (el && el.scrollHeight > el.clientHeight + 2) {
        note._hasOverflow = true
      }
    })
  }, 200)
}

async function fetchNotes() {
  loading.value = true
  try {
    const res = await pageNotes({
      current: currentPage.value,
      size: pageSize.value,
    })
    notes.value = res.records.map(n => ({
      ...n,
      _expanded: false,
      _hasOverflow: false,
      _fullHeight: 0,
      _revealing: false,
    }))
    total.value = res.total
    await nextTick()
    checkOverflow()
  } finally {
    loading.value = false
  }
}

onMounted(fetchNotes)
</script>

<style scoped>
.note-md :deep(.md-editor-preview) {
  font-size: 0.9rem;
  padding: 0;
}
.note-md :deep(.md-editor-preview img) {
  max-width: 100%;
  border-radius: 6px;
}
.note-images .n-image {
  width: 100%;
  height: 100%;
  aspect-ratio: 1 / 1;
}

/* ===== 外层：max-height 动画 ===== */

.note-content {
  overflow: hidden;
  position: relative;
  /* 收起时的过渡 */
  transition: max-height 0.35s cubic-bezier(0.22, 1, 0.36, 1);
}

.note-content.note-clamped {
  max-height: 5em;
}

.note-content.note-expanded {
  /* 展开时的过渡 (max-height 由 inline style 控制) */
  transition: max-height 0.45s cubic-bezier(0.22, 1, 0.36, 1);
}

/* ===== 内层：opacity + translateY 浮现 ===== */

.note-content-inner {
  /* 收起态：正常显示摘要 */
  transition: opacity 0.25s cubic-bezier(0.22, 1, 0.36, 1),
              transform 0.25s cubic-bezier(0.22, 1, 0.36, 1);
}

.note-content-inner.content-reveal {
  opacity: 1;
  transform: translateY(0);
  transition: opacity 0.4s cubic-bezier(0.22, 1, 0.36, 1) 0.06s,
              transform 0.4s cubic-bezier(0.22, 1, 0.36, 1) 0.06s;
}

/* ===== 渐变遮罩 ===== */

.note-fade {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 50px;
  background: linear-gradient(transparent, #fcfdff);
  pointer-events: none;
  transition: opacity 0.25s cubic-bezier(0.22, 1, 0.36, 1);
}

/* ===== 展开/收起按钮 ===== */

.expand-btn {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  font-size: 0.875rem;
  color: #0284c7;
  background: transparent;
  border: none;
  cursor: pointer;
  padding: 2px 8px;
  transition: color .2s cubic-bezier(.22, 1, .36, 1);
}

.expand-btn:hover {
  color: #0369a1;
}

.expand-arrow {
  display: inline-block;
  transition: transform .2s cubic-bezier(.22, 1, .36, 1);
}

.expand-btn:hover .expand-arrow:not(.arrow-up) {
  transform: translateX(2px);
}

.arrow-up {
  transform: rotate(-90deg);
}

.expand-btn:hover .arrow-up {
  transform: rotate(-90deg) translateX(-2px);
}

/* ===== 卡片：Paper UI ===== */

.note-card {
  background: #fcfdff;
  border: 1px solid #eef2f7;
  box-shadow:
    0 1px 2px rgba(15, 23, 42, .03),
    0 8px 24px rgba(15, 23, 42, .04);
  transition:
    transform .28s cubic-bezier(.22, 1, .36, 1),
    box-shadow .28s cubic-bezier(.22, 1, .36, 1),
    border-color .28s cubic-bezier(.22, 1, .36, 1);
}

.note-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 12px 32px rgba(15, 23, 42, .07);
  border-color: #dbeafe;
}
</style>
