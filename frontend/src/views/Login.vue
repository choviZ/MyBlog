<template>
  <div class="login min-h-screen flex justify-center items-center">
    <button
      class="absolute top-6 left-6 inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full text-sm text-slate-600 bg-white/70 backdrop-blur-md border border-white/80 shadow-sm hover:bg-white hover:text-slate-900 hover:shadow-md transition-all"
      @click="goHome"
    >
      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 19l-7-7m0 0l7-7m-7 7h18" />
      </svg>
      返回前台
    </button>
    <n-card class="mx-4 w-full max-w-[680px] flex justify-center items-center">
      <h2 class="text-center mb-8">登录管理后台</h2>
      <n-form ref="formRef" :model="loginInfo" size="large" :label-placement="labelPlacement" label-width="auto" class="w-full max-w-[480px]">
        <n-form-item path="username" label="用户名">
          <n-input type="text" v-model:value="loginInfo.username" placeholder="请输入用户名"/>
        </n-form-item>
        <n-form-item path="password" label="密码">
          <n-input type="password" v-model:value="loginInfo.password" placeholder="请输入密码"/>
        </n-form-item>
        <n-form-item>
          <div class="w-full flex justify-center">
            <n-button @click="handlerLogin">登录</n-button>
          </div>
        </n-form-item>
      </n-form>
    </n-card>
  </div>

</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import { login } from '../api/auth';
import { useMessage } from 'naive-ui'
import { useUserStore } from '@/stores/user'

const formRef = ref(null);
const message = useMessage()
const router = useRouter()
const userStore = useUserStore()
const windowWidth = ref(window.innerWidth)
const labelPlacement = computed(() => windowWidth.value < 640 ? 'top' : 'left')

function onResize() {
  windowWidth.value = window.innerWidth
}

onMounted(() => window.addEventListener('resize', onResize))
onUnmounted(() => window.removeEventListener('resize', onResize))

function goHome() {
  router.push({ name: 'home' })
}

const loginInfo = ref({
  username: '',
  password: '',
});

const handlerLogin = async () => {
  try {
    const res = await login({
      username: loginInfo.value.username,
      password: loginInfo.value.password
    })
    userStore.setToken(res.token)
    userStore.userInfo = {
      userId: res.userId,
      username: res.username,
      nickname: res.nickname,
      avatarUrl: res.avatarUrl,
    }
    message.success('登录成功！')
    router.push({ name: 'admin-dashboard' })
  } catch (err) {
    message.error(err?.message || '登录失败')
  }
}
</script>
