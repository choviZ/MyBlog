<template>
    <n-layout-header bordered class="h-20 px-6">
        <div class="max-w-screen mx-auto h-full flex items-center justify-between">
            <!-- 左：Logo -->
            <div class="w-80 text-lg font-semibold mx-8">我的博客</div>

            <!-- 中：主菜单 -->
            <n-menu
                v-model:value="activeKey"
                mode="horizontal"
                :options="menuOptions"
                responsive
                class="mx-8 justify-between m-w-96"
                @update:value="handleSelect"
            />

            <!-- 右 -->
            <div class="w-80 flex items-center gap-3 mx-8">
                <n-button text>登录</n-button>
                <n-avatar round size="small" />
            </div>
        </div>
    </n-layout-header>

</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

const menuOptions = [
    { label: '首页', key: 'home' },
    { label: '文章', key: 'article' },
]

const activeKey = computed(() => route.name)

function handleSelect(key) {
    router.push({ name: key })
}
</script>

<style scoped>
</style>
