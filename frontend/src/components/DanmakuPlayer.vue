<template>
  <!-- 弹幕轨道层：absolute 填满父 section，pointer-events:none 不挡 hero 内容 -->
  <div class="danmaku-layer">
    <div
      v-for="item in activeItems"
      :key="item.uid"
      class="danmaku-item"
      :style="item.style"
      @animationend="removeItem(item.uid)"
    >{{ item.content }}</div>
  </div>

  <!-- hero 原内容（slot），置于轨道层之上 -->
  <div class="relative z-10">
    <slot />
  </div>

  <!-- 输入条 -->
  <div class="max-w-4xl mx-auto px-6 pb-10">
    <div class="max-w-md mx-auto">
      <div class="flex items-center gap-2 bg-white/70 backdrop-blur-md rounded-full shadow-sm pl-5 pr-2 py-2 hover:shadow-md transition-all">
        <svg class="w-4 h-4 text-slate-400 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
        </svg>
        <input
          v-model="text"
          type="text"
          :maxlength="100"
          placeholder="来者皆是客，留句话再走..."
          class="flex-1 bg-transparent border-0 outline-none focus:outline-none text-sm text-slate-700 placeholder-slate-400 min-w-0"
          @keyup.enter="send"
        />
        <span class="text-xs text-slate-400 shrink-0 tabular-nums">
          {{ text.length }}<span class="text-slate-300">/100</span>
        </span>
        <button
          type="button"
          :disabled="sending || !text.trim()"
          @click="send"
          class="shrink-0 px-4 py-1.5 rounded-full text-sm font-medium text-white bg-slate-800 hover:bg-slate-700 disabled:opacity-40 disabled:cursor-not-allowed transition-colors"
        >
          {{ sending ? '发送中' : '发送' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useMessage } from 'naive-ui'
import { createDanmaku, listLatestDanmaku } from '@/api/danmaku'

const message = useMessage()

const TRACK_COUNT = 4
const TRACK_POSITIONS = [
  { top: '16px' },
  { top: '48px' },
  { bottom: '96px' },
  { bottom: '128px' },
]
const SCHEDULE_INTERVAL_MS = 800
const POLL_INTERVAL_MS = 30_000
const DURATION_MIN_S = 14
const DURATION_MAX_S = 18

const activeItems = ref([])
const pendingQueue = ref([])
const seenIds = new Set()
const lastUsedAt = new Array(TRACK_COUNT).fill(0)

const text = ref('')
const sending = ref(false)

let uidSeq = 0
let schedulerTimer = null
let pollTimer = null

async function loadInitial() {
  try {
    const list = await listLatestDanmaku(50)
    enqueue(list)
  } catch (_) { /* 静默 */ }
}

async function poll() {
  try {
    const list = await listLatestDanmaku(50)
    enqueue(list)
  } catch (_) { /* 静默 */ }
}

function enqueue(list) {
  const fresh = []
  for (const item of list) {
    if (item.id != null && !seenIds.has(item.id)) {
      seenIds.add(item.id)
      fresh.push(item)
    }
  }
  if (fresh.length === 0) return
  pendingQueue.value.push(...fresh)
}

function scheduleNext() {
  if (pendingQueue.value.length === 0) return
  const now = Date.now()
  let track = 0
  let oldest = lastUsedAt[0]
  for (let i = 1; i < TRACK_COUNT; i++) {
    if (lastUsedAt[i] < oldest) {
      oldest = lastUsedAt[i]
      track = i
    }
  }
  lastUsedAt[track] = now

  const item = pendingQueue.value.shift()
  const duration = DURATION_MIN_S + Math.random() * (DURATION_MAX_S - DURATION_MIN_S)
  activeItems.value.push({
    uid: ++uidSeq,
    content: item.content,
    style: {
      ...TRACK_POSITIONS[track],
      animationDuration: `${duration.toFixed(2)}s`,
    },
  })
}

function removeItem(uid) {
  const idx = activeItems.value.findIndex((i) => i.uid === uid)
  if (idx >= 0) activeItems.value.splice(idx, 1)
}

async function send() {
  const content = text.value.trim()
  if (!content) return
  sending.value = true
  try {
    const id = await createDanmaku({ content })
    seenIds.add(id)
    pendingQueue.value.push({ id, content })
    text.value = ''
  } catch (e) {
    const msg = e?.message || '发送失败'
    message.error(msg)
  } finally {
    sending.value = false
  }
}

onMounted(() => {
  loadInitial()
  schedulerTimer = setInterval(scheduleNext, SCHEDULE_INTERVAL_MS)
  pollTimer = setInterval(poll, POLL_INTERVAL_MS)
})

onUnmounted(() => {
  if (schedulerTimer) clearInterval(schedulerTimer)
  if (pollTimer) clearInterval(pollTimer)
})
</script>

<style scoped>
.danmaku-layer {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.danmaku-item {
  position: absolute;
  left: 100%;
  white-space: nowrap;
  color: #334155;
  font-size: 14px;
  font-weight: 500;
  text-shadow: 0 1px 2px rgba(255, 255, 255, 0.6);
  animation-name: danmaku-slide;
  animation-timing-function: linear;
  animation-fill-mode: forwards;
  will-change: transform;
}

@keyframes danmaku-slide {
  from { transform: translateX(0); }
  to { transform: translateX(calc(-100vw - 100%)); }
}
</style>
