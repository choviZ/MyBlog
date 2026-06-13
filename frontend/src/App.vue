<script setup>
import {
  NConfigProvider,
  NMessageProvider,
  NDialogProvider,
  NNotificationProvider,
} from 'naive-ui'
import GlobalHeader from './components/GlobalHeader.vue'
</script>

<template>
  <!-- NaiveUI 全局配置（主题、语言、字体等）的根容器 -->
  <n-config-provider>
    <!-- 提供 useMessage()，让任意子组件能弹出顶部消息提示 -->
    <n-message-provider>
      <!-- 提供 useDialog()，让任意子组件能弹出确认/警告对话框 -->
      <n-dialog-provider>
        <!-- 提供 useNotification()，让任意子组件能弹出右上角通知卡片 -->
        <n-notification-provider>
          <global-header />
          <router-view />
        </n-notification-provider>
      </n-dialog-provider>
    </n-message-provider>
  </n-config-provider>
</template>
