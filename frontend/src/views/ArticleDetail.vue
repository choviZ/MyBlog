<template>
  <div class="max-w-5xl mx-auto px-8 py-8 flex gap-8">
    <!-- 文章主体 -->
    <n-card class="rounded-2xl flex-1 min-w-0">
      <n-spin :show="loading">
        <template v-if="article">
          <h1 class="text-3xl font-bold mb-4">{{ article.title }}</h1>
          <div class="text-sm text-gray-500 mb-6 flex gap-4">
            <span>发布时间：{{ formatDate(article.createTime) }}</span>
            <span>浏览量：{{ article.viewCount }}</span>
          </div>
          <!-- 文章正文，ref 用于在挂载后抓取 DOM 中的标题节点 -->
          <MdPreview
            ref="mdRef"
            :model-value="article.content || ''"
            class="article-md"
          />

          <CommentSection v-if="article.id" :article-id="Number(article.id)" class="mt-10" />
        </template>
      </n-spin>
    </n-card>

    <!-- 侧栏大纲：lg 断点以上显示，sticky 固定在视口顶部 -->
    <aside v-if="outline.length" class="hidden lg:block w-56 flex-shrink-0">
      <div class="sticky top-8">
        <n-card class="rounded-2xl">
          <div class="max-h-[calc(100vh-4rem)] overflow-auto">
            <div class="text-xs font-semibold text-gray-400 uppercase tracking-wide mb-3">大纲</div>
            <ul class="list-none pl-0 space-y-1 text-sm">
              <li
                v-for="item in outline"
                :key="item.id"
                class="cursor-pointer rounded px-2 py-1 text-gray-500 hover:text-gray-800 transition-colors"
                :style="{ paddingLeft: `${(item.level - 2) * 12 + 8}px` }"
                @click="scrollToHeading(item.id)"
              >
                {{ item.text }}
              </li>
            </ul>
          </div>
        </n-card>
      </div>
    </aside>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { NSpin, NCard } from 'naive-ui'
import { MdPreview } from 'md-editor-v3'
import 'md-editor-v3/lib/preview.css'
import { getArticleDetail } from '@/api/article'
import CommentSection from '@/components/CommentSection.vue'
import { useSeo } from '@/composables/useSeo'

const route = useRoute()
const article = ref(null)
const loading = ref(false)
const mdRef = ref(null)        // MdPreview 组件实例，用于取 $el
const outline = ref([])        // 大纲列表：{ id, level, text }

function formatDate(d) {
  if (!d) return '-'
  return new Date(d).toLocaleString('zh-CN', { hour12: false })
}

// 从 MdPreview 渲染出的 DOM 中抓取 h2/h3/h4 构建大纲
function buildOutline() {
  const root = mdRef.value?.$el
  if (!root) return

  const headings = root.querySelectorAll('h2, h3, h4')
  const list = []
  headings.forEach((h) => {
    // md-editor-v3 默认会给标题加 id，这里兜底补一个
    if (!h.id) {
      h.id = 'h-' + Math.random().toString(36).slice(2, 9)
    }
    list.push({
      id: h.id,
      level: Number(h.tagName.slice(1)),
      text: h.textContent.trim()
    })
  })
  outline.value = list
}

// 点击大纲项：平滑滚动到对应标题
function scrollToHeading(id) {
  const el = document.getElementById(id)
  if (el) el.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

onMounted(async () => {
  loading.value = true
  try {
    article.value = await getArticleDetail(route.params.id)
    useSeo({ title: article.value.title, description: article.value.summary })
    // 等待 MdPreview 渲染完成，DOM 中才有标题节点可抓
    await nextTick()
    buildOutline()
  } finally {
    loading.value = false
  }
})
</script>

<style>
.article-md .md-editor-preview img,
.article-md img {
  max-width: 100%;
  max-height: 80vh;
  height: auto;
  display: block;
  margin: 20px auto;
  border-radius: 6px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  cursor: zoom-in;
  object-fit: contain;
}

.article-md .md-editor-preview pre {
  border-radius: 6px;
}

.article-md .md-editor-preview blockquote {
  border-left: 4px solid #42b983;
}

/* 点击大纲跳转时，标题不被顶部吸顶元素遮挡 */
.article-md :is(h2, h3, h4) {
  scroll-margin-top: 2rem;
}
</style>
