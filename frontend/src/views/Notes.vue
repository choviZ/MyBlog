<template>
  <div class="relative min-h-screen">
    <div class="max-w-4xl mx-auto px-6 pt-12 pb-16">
      <div class="mb-10">
        <h1 class="text-3xl md:text-4xl font-semibold tracking-tight text-slate-900">小记</h1>
        <p class="mt-2 text-slate-500">三言两语，随手记下的碎片</p>
      </div>

      <n-spin :show="loading">
        <div
          v-if="notes.length === 0 && !loading"
          class="text-center text-slate-400 py-24"
        >
          暂无小记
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
              <NoteContent :note="note" :ref="el => { if (el) noteRefs[note.id] = el }" />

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
import { ref, onMounted, nextTick } from 'vue'
import { NSpin, NPagination, NImage, NImageGroup } from 'naive-ui'
import { pageNotes } from '@/api/note'
import { useSeo } from '@/composables/useSeo'
import NoteContent from '@/components/NoteContent.vue'

useSeo({ title: '小记', description: '三言两语，随手记下的碎片' })

const notes = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const noteRefs = {}

function gridClass(count) {
  if (count === 1) return 'grid-cols-1 max-w-md'
  if (count <= 4) return 'grid-cols-2 max-w-md'
  return 'grid-cols-3 max-w-lg'
}

function checkOverflow() {
  Object.values(noteRefs).forEach(c => c.checkOverflow())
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
.note-images .n-image {
  width: 100%;
  height: 100%;
  aspect-ratio: 1 / 1;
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
