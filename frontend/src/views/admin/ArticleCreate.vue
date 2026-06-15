<template>
  <div>
    <n-card>
      <h2 class="text-xl font-semibold mb-4">发布文章</h2>
      <n-form ref="formRef" :model="articleContent" label-placement="left">
        <n-form-item label="标题">
          <n-input type="text" v-model:value="articleContent.title"></n-input>
        </n-form-item>
        <n-form-item label="正文">
          <MdEditor v-model="articleContent.content" style="height: 500px" />
        </n-form-item>
        <n-form-item label="保存为草稿">
          <n-switch v-model:value="articleContent.status" :checked-value="0" :unchecked-value="1" />
        </n-form-item>
        <n-form-item>
          <n-button type="primary" @click="handlerPublishArticle">发布</n-button>
        </n-form-item>
      </n-form>
    </n-card>
  </div>
</template>

<script setup>
import { ref } from "vue";
import { MdEditor } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'
import { useMessage } from "naive-ui";
import { publishArticle } from '@/api/article'

const message = useMessage()
const formRef = ref(null);
// 文章内容
const articleContent = ref({
  title: '',
  summary: '',
  content: '',
  coverUrl: '',
  status: 0
})

/* 
* 发布文章请求
*/
const handlerPublishArticle = async () => {
  const res = await publishArticle(articleContent.value)
  if (res) {
    message.success('发布成功！')
  }
}
</script>
