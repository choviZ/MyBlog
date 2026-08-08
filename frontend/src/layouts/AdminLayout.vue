<template>
  <n-layout has-sider class="min-h-screen">
    <n-layout-sider bordered collapse-mode="width" :collapsed-width="64" :width="220" :collapsed="collapsed"
      show-trigger @collapse="collapsed = true" @expand="collapsed = false">
      <div class="h-16 flex items-center justify-center text-base font-semibold border-b">
        {{ collapsed ? 'B' : '博客后台' }}
      </div>
      <n-menu v-model:value="activeKey" :collapsed="collapsed" :collapsed-width="64" :collapsed-icon-size="20"
        :options="menuOptions" @update:value="handleSelect"/>
    </n-layout-sider>

    <n-layout>
      <n-layout-header bordered class="h-16 px-4 md:px-6 flex items-center justify-between">
        <div class="text-base font-medium truncate">{{ pageTitle }}</div>
        <div class="flex items-center gap-2 md:gap-4">
          <n-button text @click="goFront" class="flex items-center gap-1">
            <template #icon>
              <n-icon><GlobeOutline /></n-icon>
            </template>
            <span class="hidden md:inline">返回前台</span>
          </n-button>
          <n-dropdown :options="userMenuOptions" @select="handleUserMenu">
            <div class="flex items-center gap-2 cursor-pointer">
              <n-avatar round size="small" />
              <span class="text-sm">{{ userStore.userInfo?.nickname || '管理员' }}</span>
            </div>
          </n-dropdown>
        </div>
      </n-layout-header>

      <n-layout-content class="p-4 md:p-6">
        <router-view />
      </n-layout-content>
    </n-layout>
  </n-layout>
</template>

<script setup>
import { computed, h, ref } from 'vue'
import { NIcon, useMessage } from 'naive-ui'
import { useRoute, useRouter } from 'vue-router'
import {
  HomeOutline,
  DocumentTextOutline,
  FolderOutline,
  GlobeOutline,
  LogOutOutline,
  PencilOutline,
  ChatbubblesOutline,
  ImageOutline,
  AnalyticsOutline,
  SendOutline,
  SettingsOutline,
} from '@vicons/ionicons5'
import { useUserStore } from '@/stores/user'
import { logout as logoutApi } from '@/api/auth'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const message = useMessage()

const collapsed = ref(window.innerWidth < 768)

const renderIcon = (icon) => () => h(NIcon, null, { default: () => h(icon) })

const menuOptions = [
  { label: '仪表盘', key: 'admin-dashboard', icon: renderIcon(HomeOutline) },
  {
    label: '文章管理',
    key: 'admin-articles',
    icon: renderIcon(DocumentTextOutline),
    children: [
      {
        label: "发布文章",
        key: "admin-article-create",
      },
      {
        label: "文章列表",
        key: "admin-article-list"
      }
    ]
  },
  { label: '分类管理', key: 'admin-categories', icon: renderIcon(FolderOutline) },
  { label: '小记管理', key: 'admin-notes', icon: renderIcon(PencilOutline) },
  { label: '评论管理', key: 'admin-comments', icon: renderIcon(ChatbubblesOutline) },
  { label: '图片管理', key: 'admin-images', icon: renderIcon(ImageOutline) },
  { label: '访客日志', key: 'admin-visitor-logs', icon: renderIcon(AnalyticsOutline) },
  { label: '弹幕管理', key: 'admin-danmaku', icon: renderIcon(SendOutline) },
  { label: '站点配置', key: 'admin-site-config', icon: renderIcon(SettingsOutline) },
]

const userMenuOptions = [
  { label: '退出登录', key: 'logout', icon: renderIcon(LogOutOutline) },
]

const activeKey = computed(() => route.name)

const pageTitle = computed(() => {
  for (const item of menuOptions) {
    if (item.key === route.name) return item.label
    const child = item.children?.find((c) => c.key === route.name)
    if (child) return child.label
  }
  return ''
})

function handleSelect(key) {
  router.push({ name: key })
}

function goFront() {
  const url = router.resolve({ name: 'home' }).href
  window.open(url, '_blank')
}

async function handleUserMenu(key) {
  if (key === 'logout') {
    try {
      await logoutApi()
    } catch (_) { }
    userStore.logout()
    message.success('已退出登录')
    router.push({ name: 'login' })
  }
}
</script>
