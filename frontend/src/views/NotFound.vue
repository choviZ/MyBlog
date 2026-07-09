<template>
  <div class="min-h-screen flex flex-col items-center justify-center px-6 bg-gradient-to-b from-white to-slate-50">
    <div class="text-center">
      <p class="text-[120px] md:text-[160px] font-bold text-slate-800 leading-none tracking-tight">
        404
      </p>
      <h1 class="mt-4 text-xl md:text-2xl font-semibold text-slate-700">这里什么也没有</h1>
      <p class="mt-3 text-sm text-slate-400 max-w-sm mx-auto leading-relaxed">
        你访问的页面不存在,或已被移走。要不,回首页看看?
      </p>
      <div class="mt-8 flex items-center justify-center gap-3">
        <button
          class="inline-flex items-center gap-1.5 px-5 py-2 rounded-full text-sm font-medium text-white bg-slate-800 hover:bg-slate-700 transition-colors shadow-sm"
          @click="goHome"
        >
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6" />
          </svg>
          返回首页
        </button>
        <button
          v-if="hasHistory"
          class="px-5 py-2 rounded-full text-sm font-medium text-slate-600 bg-white/70 backdrop-blur-md hover:bg-white border border-slate-200/80 transition-all"
          @click="goBack"
        >
          返回上一页
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()
const hasHistory = window.history.length > 1

function goHome() {
  router.push({ name: 'home' })
}

function goBack() {
  router.back()
}
</script>
