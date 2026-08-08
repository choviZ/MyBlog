<template>
  <div>
    <h2 class="text-xl font-semibold mb-4">仪表盘</h2>
    <n-spin :show="loading">
      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <n-card v-for="card in cards" :key="card.key" class="shadow-sm">
          <div class="flex items-center gap-3">
            <div class="shrink-0 w-10 h-10 rounded-lg flex items-center justify-center" :class="card.iconWrap">
              <n-icon :size="20" :class="card.iconColor">
                <component :is="card.icon" />
              </n-icon>
            </div>
            <div class="min-w-0">
              <div class="text-xs text-slate-400">{{ card.label }}</div>
              <div class="text-2xl font-semibold text-slate-900 tabular-nums">{{ card.value }}</div>
            </div>
          </div>
        </n-card>
      </div>
    </n-spin>
  </div>
</template>

<script setup>
import { ref, computed, h, onMounted } from 'vue'
import { NSpin, NIcon } from 'naive-ui'
import { DocumentTextOutline, PencilOutline, EyeOutline, PeopleOutline } from '@vicons/ionicons5'
import { getDashboardSummary } from '@/api/dashboard'
import { useSeo } from '@/composables/useSeo'

useSeo({ title: '仪表盘' })

const loading = ref(false)
const summary = ref({ articleCount: 0, noteCount: 0, todayPv: 0, todayUv: 0 })

const cards = computed(() => [
  {
    key: 'article',
    label: '文章总数',
    value: summary.value.articleCount,
    icon: () => h(DocumentTextOutline),
    iconWrap: 'bg-blue-50',
    iconColor: 'text-blue-500',
  },
  {
    key: 'note',
    label: '小记总数',
    value: summary.value.noteCount,
    icon: () => h(PencilOutline),
    iconWrap: 'bg-amber-50',
    iconColor: 'text-amber-500',
  },
  {
    key: 'pv',
    label: '今日 PV',
    value: summary.value.todayPv,
    icon: () => h(EyeOutline),
    iconWrap: 'bg-emerald-50',
    iconColor: 'text-emerald-500',
  },
  {
    key: 'uv',
    label: '今日 UV',
    value: summary.value.todayUv,
    icon: () => h(PeopleOutline),
    iconWrap: 'bg-violet-50',
    iconColor: 'text-violet-500',
  },
])

async function fetchSummary() {
  loading.value = true
  try {
    summary.value = await getDashboardSummary()
  } finally {
    loading.value = false
  }
}

onMounted(() => fetchSummary())
</script>
