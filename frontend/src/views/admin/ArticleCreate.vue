<template>
  <div>
    <n-card>
      <h2 class="text-xl font-semibold mb-4">{{ isEdit ? '编辑文章' : '发布文章' }}</h2>
      <n-form ref="formRef" :model="articleContent" :rules="rules" :label-placement="labelPlacement">
        <n-form-item label="标题" path="title">
          <n-input type="text" v-model:value="articleContent.title"></n-input>
        </n-form-item>
        <n-form-item label="分类" path="categoryId">
          <n-tree-select
            v-model:value="articleContent.categoryId"
            :options="categoryOptions"
            placeholder="请选择分类"
            key-field="id"
            label-field="name"
            children-field="children"
          />
        </n-form-item>
        <n-form-item label="封面" path="coverUrl">
          <n-upload
            :show-file-list="false"
            :custom-request="handleCoverUpload"
            accept="image/*"
          >
            <div v-if="articleContent.coverUrl" class="relative">
              <img :src="articleContent.coverUrl" class="w-48 h-32 object-cover rounded border" />
            </div>
            <n-button v-else :loading="coverUploading">上传封面</n-button>
          </n-upload>
          <n-button v-if="articleContent.coverUrl" text type="error" class="ml-3" @click="articleContent.coverUrl = ''">移除</n-button>
        </n-form-item>
        <n-form-item label="摘要（选填）" path="summary">
          <n-input
            v-model:value="articleContent.summary"
            type="textarea"
            :autosize="{ minRows: 2, maxRows: 4 }"
            placeholder="选填，不填将自动从正文提取前 200 字作为摘要"
            maxlength="500"
            show-count
          />
        </n-form-item>
        <n-form-item label="正文" path="content">
          <MdEditor
            v-model="articleContent.content"
            style="height: 500px"
            class="editor-md"
            @on-upload-img="handleContentImageUpload"
          />
        </n-form-item>
        <n-form-item label="保存为草稿">
          <n-switch v-model:value="articleContent.status" :checked-value="0" :unchecked-value="1" />
        </n-form-item>
        <n-form-item>
          <n-button type="primary" @click="handlerPublishArticle">{{ isEdit ? '保存' : '发布' }}</n-button>
        </n-form-item>
      </n-form>
    </n-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from "vue";
import { useRoute } from "vue-router";
import { MdEditor } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'
import { useMessage } from "naive-ui";
import { publishArticle, getArticleDetail, updateArticle } from '@/api/article'
import { getCategoryTree } from '@/api/category'
import { uploadFile } from '@/api/file'

const message = useMessage()
const route = useRoute()
const formRef = ref(null);
const windowWidth = ref(window.innerWidth)
const labelPlacement = computed(() => windowWidth.value < 640 ? 'top' : 'left')

const isEdit = computed(() => !!route.params.id)
const articleId = computed(() => route.params.id ? Number(route.params.id) : null)

function onResize() {
  windowWidth.value = window.innerWidth
}

onMounted(() => { window.addEventListener('resize', onResize) })
onUnmounted(() => { window.removeEventListener('resize', onResize) })
const categoryOptions = ref([])
const coverUploading = ref(false)
// 文章内容
const articleContent = ref({
  title: '',
  summary: '',
  content: '',
  coverUrl: '',
  categoryId: null,
  status: 1
})

const rules = {
  title: { required: true, message: '请输入标题', trigger: 'blur' },
  categoryId: { required: true, type: 'number', message: '请选择分类', trigger: 'change' },
  content: { required: true, message: '请输入正文', trigger: 'blur' },
}

onMounted(async () => {
  categoryOptions.value = await getCategoryTree()
  if (isEdit.value) {
    const detail = await getArticleDetail(articleId.value)
    articleContent.value = {
      title: detail.title || '',
      summary: detail.summary || '',
      content: detail.content || '',
      coverUrl: detail.coverUrl || '',
      categoryId: detail.categoryId ?? null,
      status: detail.status ?? 1,
    }
  }
})

/*
* 封面上传
*/
async function handleCoverUpload({ file, onFinish, onError }) {
  coverUploading.value = true
  try {
    const res = await uploadFile(file.file)
    articleContent.value.coverUrl = res.url
    message.success('封面上传成功')
    onFinish()
  } catch (e) {
    message.error('封面上传失败')
    onError()
  } finally {
    coverUploading.value = false
  }
}

/*
* 正文图片上传（md-editor-v3 的 on-upload-img 钩子）
*/
async function handleContentImageUpload(files, callback) {
  const urls = []
  for (const f of files) {
    try {
      const res = await uploadFile(f)
      urls.push(res.url)
    } catch (e) {
      message.error(`图片「${f.name}」上传失败`)
      return
    }
  }
  callback(urls)
}

/*
* 发布/编辑文章请求
*/
const handlerPublishArticle = async () => {
  await formRef.value?.validate()
  if (isEdit.value) {
    await updateArticle(articleId.value, articleContent.value)
    message.success('保存成功！')
  } else {
    const res = await publishArticle(articleContent.value)
    if (res) {
      message.success('发布成功！')
    }
  }
}
</script>

<style>
.md-editor-preview img {
  max-width: 100%;
  height: auto;
  border-radius: 6px;
}
</style>
