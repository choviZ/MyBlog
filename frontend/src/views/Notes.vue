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

            <div class="text-xs text-slate-400 mb-2">
              {{ formatDate(note.createTime) }}
            </div>

            <div class="bg-white rounded-2xl border border-slate-100 shadow-sm px-5 py-4">
              <MdPreview :model-value="note.content || ''" class="note-md" />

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
import { ref, onMounted } from 'vue'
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

function formatDate(d) {
  if (!d) return '-'
  return new Date(d).toLocaleString('zh-CN', { hour12: false })
}

function gridClass(count) {
  if (count === 1) return 'grid-cols-1 max-w-md'
  if (count <= 4) return 'grid-cols-2 max-w-md'
  return 'grid-cols-3 max-w-lg'
}

async function fetchNotes() {
  loading.value = true
  try {
    const res = await pageNotes({
      current: currentPage.value,
      size: pageSize.value,
    })
    notes.value = res.records
    total.value = res.total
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
</style>
