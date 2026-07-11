<template>
    <n-layout-header bordered class="h-20 px-3 md:px-6">
        <div class="max-w-screen mx-auto h-full flex items-center justify-between gap-2 md:gap-6">
            <!-- 左：Logo -->
            <div class="shrink-0 text-base md:text-lg font-semibold md:mx-2">vv9的博客</div>

            <!-- 中：主菜单 -->
            <n-menu
                v-model:value="activeKey"
                mode="horizontal"
                :options="menuOptions"
                responsive
                class="md:mx-2"
                @update:value="handleSelect"
            />

            <!-- 右：搜索 + 控制台入口 -->
            <div class="shrink-0 flex items-center justify-end gap-2 md:gap-3 md:mx-2">
                <div class="flex items-center gap-1.5 bg-white/70 backdrop-blur-md rounded-full shadow-sm pl-4 pr-3 py-1.5 hover:shadow-md transition-all">
                    <svg class="w-3.5 h-3.5 text-slate-400 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
                    </svg>
                    <input
                        v-model="searchKw"
                        type="text"
                        placeholder="搜索..."
                        class="bg-transparent border-0 outline-none focus:outline-none text-sm text-slate-700 placeholder-slate-400 w-20 md:w-40"
                        @keyup.enter="goSearch"
                    />
                </div>
                <n-button text :focusable="false" title="管理员登录" @click="goLogin">
                    <template #icon>
                        <n-icon size="22">
                            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20">
                                <g fill="none">
                                    <path d="M5.646 9.146a.5.5 0 0 1 .708 0l2 2a.5.5 0 0 1 0 .708l-2 2a.5.5 0 0 1-.708-.708L7.293 11.5L5.646 9.854a.5.5 0 0 1 0-.708zM14 13H9.5a.5.5 0 0 0 0 1H14a.5.5 0 0 0 0-1zM3 5.5A2.5 2.5 0 0 1 5.5 3h9A2.5 2.5 0 0 1 17 5.5v9a2.5 2.5 0 0 1-2.5 2.5h-9A2.5 2.5 0 0 1 3 14.5v-9zM4.5 7v7.25c0 .69.56 1.25 1.25 1.25h8.5c.69 0 1.25-.56 1.25-1.25V7h-11z" fill="currentColor"></path>
                                </g>
                            </svg>
                        </n-icon>
                    </template>
                </n-button>
            </div>
        </div>
    </n-layout-header>

</template>

<script setup>
import { computed, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

const searchKw = ref(route.query.q || '')

/** 顶栏搜索框回车:跳转搜索结果页并携带 q 参数。 */
function goSearch() {
    const q = searchKw.value.trim()
    if (!q) return
    router.push({ name: 'search', query: { q } })
}

const menuOptions = [
    { label: '首页', key: 'home' },
    { label: '文章', key: 'article' },
    { label: '小计', key: 'notes' },
]

const activeKey = computed(() => route.name)

function handleSelect(key) {
    router.push({ name: key })
}

function goLogin() {
    router.push({ name: 'login' })
}
</script>

<style scoped>
</style>
