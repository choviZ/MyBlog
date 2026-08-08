<template>
  <div class="relative min-h-screen">
    <div class="max-w-[1200px] mx-auto px-6 pt-6 pb-16">
      <div class="mb-10">
        <div class="flex">
          <img src="@/assets/feather.svg" alt="Icon" class="w-9"/>
          <h1 class="text-3xl md:text-4xl font-semibold tracking-tight text-slate-900">小记</h1>
        </div>
        <p class="mt-1 text-slate-500">三言两语，随手记下的碎片</p>
      </div>

      <n-spin :show="loading">
        <div v-if="notes.length === 0 && !loading" class="text-center text-slate-400 py-24">
          暂无小记
        </div>

        <!-- 卡片网格 -->
        <div class="grid grid-cols-[repeat(auto-fill,minmax(300px,1fr))] items-start gap-5">
          <NoteCard
            v-for="note in notes"
            :key="note.id"
            :note="note"
            @click="goDetail(note.id)"
            :ref="el => { if (el) noteRefs[note.id] = el }"
          />
        </div>

        <!-- 分页 -->
        <div class="flex justify-center mt-12">
          <n-pagination v-model:page="currentPage" :page-size="pageSize" :item-count="total"
                        @update:page="fetchNotes"/>
        </div>
      </n-spin>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { NSpin, NPagination } from 'naive-ui'
import { pageNotes } from '@/api/note'
import { useSeo } from '@/composables/useSeo'
import { useRouter } from 'vue-router'
import NoteCard from '../components/NoteCard.vue'

useSeo({ title: '小记', description: '三言两语，随手记下的碎片' })

const notes = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const router = useRouter()
const noteRefs = {}

function checkOverflow() {
  Object.values(noteRefs).forEach(c => c.checkOverflow())
}

async function fetchNotes() {
  loading.value = true
  try {
    const res = await pageNotes({ current: currentPage.value, size: pageSize.value })
    notes.value = res.records.map(n => ({
      ...n,
      _hasOverflow: false,
    }))
    total.value = res.total
    await nextTick()
    checkOverflow()
  } finally {
    loading.value = false
  }
}

const goDetail = (id) => {
  router.push({ name: 'note-detail', params: { id } })
}

onMounted(fetchNotes)
</script>