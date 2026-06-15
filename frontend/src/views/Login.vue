<template>
  <div class="login min-h-screen flex justify-center items-center">
    <n-card class="h-[420px] w-[680px] flex justify-center items-center">
      <h2 class="text-center mb-8">登录管理后台</h2>
      <n-form ref="formRef" :model="loginInfo" size="large" label-placement="left" label-width="auto" class="w-[480px]">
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
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { login } from '../api/auth';
import { useMessage } from 'naive-ui'
import { useUserStore } from '@/stores/user'

const formRef = ref(null);
const message = useMessage()
const router = useRouter()
const userStore = useUserStore()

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
