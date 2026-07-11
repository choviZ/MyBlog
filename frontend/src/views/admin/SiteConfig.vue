<template>
  <n-card title="站点配置">
    <n-spin :show="loading">
      <n-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-placement="left"
        label-width="80"
        class="max-w-xl"
      >
        <n-form-item label="站名" path="siteName">
          <n-input
            v-model:value="formData.siteName"
            placeholder="站点名称"
            maxlength="100"
            show-count
          />
        </n-form-item>
        <n-form-item label="标语" path="slogan">
          <n-input
            v-model:value="formData.slogan"
            type="textarea"
            placeholder="首页标语(留空则不显示)"
            maxlength="200"
            show-count
            :autosize="{ minRows: 2, maxRows: 4 }"
          />
        </n-form-item>
        <n-form-item :show-label="false">
          <n-button type="primary" :loading="saving" @click="handleSubmit">保存</n-button>
        </n-form-item>
      </n-form>
    </n-spin>
  </n-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { NSpin, useMessage } from 'naive-ui'
import { getSiteConfig, updateSiteConfig } from '@/api/siteConfig'
import { useSeo } from '@/composables/useSeo'

useSeo({ title: '站点配置' })

const message = useMessage()

const formRef = ref(null)
const loading = ref(false)
const saving = ref(false)
const formData = ref({ siteName: '', slogan: '' })

const rules = {
  siteName: [
    { required: true, message: '站点名称不能为空', trigger: 'blur' },
    { max: 100, message: '不能超过 100 字', trigger: 'blur' },
  ],
  slogan: [
    { max: 200, message: '不能超过 200 字', trigger: 'blur' },
  ],
}

async function fetchData() {
  loading.value = true
  try {
    const data = await getSiteConfig()
    formData.value = { siteName: data.siteName || '', slogan: data.slogan || '' }
  } finally {
    loading.value = false
  }
}

async function handleSubmit() {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }
  saving.value = true
  try {
    await updateSiteConfig({ ...formData.value })
    message.success('保存成功')
  } finally {
    saving.value = false
  }
}

onMounted(() => fetchData())
</script>
