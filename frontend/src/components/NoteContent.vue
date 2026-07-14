<template>
  <div>
    <div
      class="note-content"
      :class="{
        'note-clamped': !note._expanded,
        'note-expanded': note._expanded && note._fullHeight
      }"
      :ref="setContentRef"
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
      <button class="expand-btn" @click="toggleExpand">
        <span>{{ note._expanded ? '收起' : '展开全文' }}</span>
        <span class="expand-arrow" :class="{ 'arrow-up': note._expanded }">→</span>
      </button>
    </div>

    <div class="flex justify-end mt-2">
      <span class="text-xs text-slate-400">{{ formatDate(note.createTime) }}</span>
    </div>
  </div>
</template>

<script setup>
import { nextTick } from 'vue'
import { MdPreview } from 'md-editor-v3'
import 'md-editor-v3/lib/preview.css'

const props = defineProps({
  note: { type: Object, required: true },
})

let contentEl = null

function setContentRef(el) {
  contentEl = el
}

function formatDate(d) {
  if (!d) return '-'
  return new Date(d).toLocaleString('zh-CN', { hour12: false })
}

async function toggleExpand() {
  const el = contentEl
  if (!el) return

  if (props.note._expanded) {
    const inner = el.querySelector('.note-content-inner')
    props.note._revealing = false

    if (inner) {
      inner.style.opacity = '0'
      inner.style.transform = 'translateY(4px)'
    }

    setTimeout(() => {
      props.note._expanded = false
      setTimeout(() => {
        if (inner) {
          inner.style.opacity = ''
          inner.style.transform = ''
        }
      }, 400)
    }, 60)
  } else {
    el.style.transition = 'none'
    el.style.maxHeight = 'none'
    const fullHeight = el.scrollHeight
    el.style.maxHeight = ''
    el.offsetHeight
    el.style.transition = ''

    props.note._fullHeight = fullHeight
    props.note._expanded = true
    await nextTick()

    const inner = el.querySelector('.note-content-inner')
    if (inner) {
      inner.style.transition = 'none'
      inner.style.opacity = '0'
      inner.style.transform = 'translateY(8px)'
      inner.offsetHeight
      inner.style.transition = ''
      inner.style.opacity = ''
      inner.style.transform = ''
      props.note._revealing = true
    }
  }
}

function checkOverflow() {
  setTimeout(() => {
    if (contentEl && contentEl.scrollHeight > contentEl.clientHeight + 2) {
      props.note._hasOverflow = true
    }
  }, 200)
}

defineExpose({ checkOverflow })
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

/* ===== 外层：max-height 动画 ===== */

.note-content {
  overflow: hidden;
  position: relative;
  transition: max-height 0.35s cubic-bezier(0.22, 1, 0.36, 1);
}

.note-content.note-clamped {
  max-height: 5em;
}

.note-content.note-expanded {
  transition: max-height 0.45s cubic-bezier(0.22, 1, 0.36, 1);
}

/* ===== 内层：opacity + translateY 浮现 ===== */

.note-content-inner {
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
</style>
