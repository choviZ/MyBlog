<template>
  <div>
    <h2 class="text-xl font-semibold mb-4">仪表盘</h2>
    <n-card>欢迎回来，{{ userStore.userInfo?.nickname || '管理员' }}。</n-card>
  </div>
</template>

<script setup>
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
</script>
