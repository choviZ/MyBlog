<template>
  <div class="note-card">
    <!-- 内容区：Markdown 渲染，长文截断 + 渐变遮罩，点击进详情 -->
    <div
      ref="contentRef"
      class="note-content note-clamped"
      :class="{ 'note-no-images': !hasImages }"
    >
      <MdPreview :model-value="note.content || ''" class="note-md" />
      <div v-if="note._hasOverflow" class="note-fade" />
    </div>

    <!-- 图片缩略图：最多 3 张，超出显示 +N -->
    <div v-if="displayImages.length" class="note-images">
      <div v-for="(url, i) in displayImages" :key="url" class="note-image">
        <img :src="url" loading="lazy" alt="" />
        <div v-if="i === displayImages.length - 1 && moreCount > 0" class="more-mask">+{{ moreCount }}</div>
      </div>
    </div>

    <!-- 底部：时间 -->
    <div class="note-footer">
      <span class="time">{{ formatTime(note.createTime) }}</span>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { MdPreview } from 'md-editor-v3'
import 'md-editor-v3/lib/preview.css'

const props = defineProps({
  note: { type: Object, required: true },
})

const contentRef = ref(null)

const hasImages = computed(() => (props.note.images || []).length > 0)
const displayImages = computed(() => (props.note.images || []).slice(0, 3))
const moreCount = computed(() => Math.max(0, (props.note.images || []).length - 3))

function formatTime(d) {
  if (!d) return '-'
  const time = new Date(d).getTime()
  const diff = Date.now() - time
  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour
  if (diff < minute) return '刚刚'
  if (diff < hour) return Math.floor(diff / minute) + ' 分钟前'
  if (diff < day) return Math.floor(diff / hour) + ' 小时前'
  if (diff < 30 * day) return Math.floor(diff / day) + ' 天前'
  const date = new Date(d)
  return date.getFullYear() + '/' + (date.getMonth() + 1) + '/' + date.getDate()
}

function checkOverflow() {
  setTimeout(() => {
    const el = contentRef.value
    if (el && el.scrollHeight > el.clientHeight + 2) {
      props.note._hasOverflow = true
    }
  }, 200)
}

defineExpose({ checkOverflow })
</script>

<style scoped>
.note-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, .06);
  transition: all .25s ease;
  cursor: pointer;
  display: flex;
  flex-direction: column;
}

.note-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 32px rgba(124, 77, 255, .12);
}

/* ===== 内容区 ===== */

.note-content {
  position: relative;
  overflow: hidden;
  font-size: 15px;
  line-height: 1.8;
  color: #303133;
  min-height: 72px;
  margin-bottom: 16px;
}

.note-content.note-clamped {
  max-height: 108px;
}

/* 纯文本小记：放宽到 6 行，减少卡片下方留白 */
.note-content.note-clamped.note-no-images {
  max-height: 162px;
}

.note-fade {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  height: 44px;
  background: linear-gradient(transparent, #fff);
  pointer-events: none;
}

/* ===== Markdown 预览 ===== */

.note-md :deep(.md-editor-preview) {
  font-size: 15px;
  line-height: 1.8;
  color: #303133;
  word-break: break-word;
}

.note-md :deep(.md-editor-preview p) { margin-bottom: 8px; }
.note-md :deep(.md-editor-preview p:last-child) { margin-bottom: 0; }
.note-md :deep(.md-editor-preview h1),
.note-md :deep(.md-editor-preview h2) {
  font-size: 16px;
  font-weight: 600;
  color: #1f2329;
  margin-bottom: 8px;
  line-height: 1.5;
}
.note-md :deep(.md-editor-preview h3) {
  font-size: 15px;
  font-weight: 600;
  color: #1f2329;
  margin-bottom: 6px;
}
.note-md :deep(.md-editor-preview code) {
  background: #f4f4f8;
  border-radius: 4px;
  padding: 1px 5px;
  font-size: 13px;
  font-family: Consolas, Menlo, monospace;
  color: #7c4dff;
}
.note-md :deep(.md-editor-preview pre) {
  background: #f8f8fc;
  border: 1px solid #efeff5;
  border-radius: 10px;
  padding: 10px 12px;
  margin-bottom: 8px;
  overflow-x: auto;
}
.note-md :deep(.md-editor-preview pre code) {
  background: none;
  padding: 0;
  color: #303133;
  font-size: 12.5px;
  line-height: 1.6;
}
.note-md :deep(.md-editor-preview ul) {
  padding-left: 18px;
  margin-bottom: 8px;
}
.note-md :deep(.md-editor-preview li) { margin-bottom: 3px; }
.note-md :deep(.md-editor-preview blockquote) {
  border-left: 3px solid #c7b3ff;
  padding-left: 12px;
  color: #6b6b76;
  margin-bottom: 8px;
}
.note-md :deep(.md-editor-preview img) {
  max-width: 100%;
  border-radius: 8px;
}

/* ===== 图片缩略图 ===== */

.note-images {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}

.note-image {
  position: relative;
  width: 80px;
  height: 80px;
  overflow: hidden;
  border-radius: 10px;
  flex-shrink: 0;
}

.note-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.more-mask {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, .35);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
}

/* ===== 底部 ===== */

.note-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #909399;
  font-size: 13px;
  margin-top: auto;
}
</style>