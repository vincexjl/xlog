<template>
  <div class="article-edit">
    <!-- 顶部导航栏 -->
    <header class="navbar">
      <div class="logo" @click="$router.push('/')">XLog</div>
      <div class="nav-actions">
        <el-button @click="handleSaveDraft" :loading="loading">保存草稿</el-button>
        <el-button type="primary" @click="handlePublish" :loading="loading">发布文章</el-button>
      </div>
    </header>

    <!-- 主内容区 -->
    <div class="container">
      <el-form :model="form" label-position="top" class="edit-form">
        <!-- 文章标题 -->
        <el-form-item label="文章标题" required>
          <el-input
            v-model="form.title"
            placeholder="请输入文章标题"
            size="large"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>

        <!-- 文章摘要 -->
        <el-form-item label="文章摘要">
          <el-input
            v-model="form.summary"
            placeholder="请输入文章摘要（选填，最多200字）"
            type="textarea"
            :rows="2"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>

        <!-- 分类和标签 -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="文章分类">
              <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
                <el-option
                  v-for="cat in categories"
                  :key="cat.id"
                  :label="cat.name"
                  :value="cat.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="文章标签">
              <el-select
                v-model="form.tagIds"
                multiple
                placeholder="请选择标签（可多选）"
                style="width: 100%"
              >
                <el-option
                  v-for="tag in tags"
                  :key="tag.id"
                  :label="tag.name"
                  :value="tag.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- Markdown 编辑器 -->
        <el-form-item label="文章内容" required>
          <MdEditor
            v-model="form.content"
            :theme="theme"
            :toolbars="toolbars"
            :footers="[]"
            :previewTheme="previewTheme"
            :codeTheme="codeTheme"
            :onUploadImg="uploadImage"
          />
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { MdEditor } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'
import { publishArticle, saveDraft, updateArticle, getArticleDetail } from '@/api/article'
import { getAllCategories } from '@/api/category'
import { getAllTags } from '@/api/tag'
import request from '@/utils/request'

const router = useRouter()
const route = useRoute()

const isEdit = computed(() => {
  const id = route.params.id
  return !!id && id !== 'undefined' && id !== ''
})
const loading = ref(false)
const form = ref({
  title: '',
  summary: '',
  content: '',
  categoryId: null,
  tagIds: []
})

const categories = ref([])
const tags = ref([])

// Markdown 编辑器配置
const theme = ref('light')
const previewTheme = ref('github')
const codeTheme = ref('atom-one-dark')

// 工具栏配置（类似CSDN）
const toolbars = [
  'bold',
  'underline',
  'italic',
  'strikeThrough',
  '-',
  'title',
  'sub',
  'sup',
  'quote',
  'unorderedList',
  'orderedList',
  'task',
  '-',
  'codeRow',
  'code',
  'link',
  'image',
  'table',
  'mermaid',
  'katex',
  '-',
  'revoke',
  'next',
  'save',
  '=',
  'pageFullscreen',
  'fullscreen',
  'preview',
  'htmlPreview',
  'catalog'
]

// 加载分类
const loadCategories = async () => {
  try {
    const res = await getAllCategories()
    categories.value = res.data || []
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

// 加载标签
const loadTags = async () => {
  try {
    const res = await getAllTags()
    tags.value = res.data || []
  } catch (error) {
    console.error('加载标签失败:', error)
  }
}

// 加载文章详情（编辑模式）
const loadArticle = async () => {
  if (!isEdit.value) return
  
  try {
    const res = await getArticleDetail(route.params.id)
    const article = res.data
    form.value = {
      title: article.title,
      summary: article.summary || '',
      content: article.content,
      categoryId: article.categoryId,
      tagIds: article.tagIds || []
    }
  } catch (error) {
    console.error('加载文章失败:', error)
    ElMessage.error('加载文章失败')
  }
}

// 上传图片
const uploadImage = async (files, callback) => {
  const res = await Promise.all(
    files.map((file) => {
      return new Promise((resolve, reject) => {
        const formData = new FormData()
        formData.append('file', file)
        request.post('/article/upload/image', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        }).then((res) => {
          // 假设后端返回 { url: '图片地址' }
          resolve(res.data.url || res.data)
        }).catch((error) => {
          console.error('图片上传失败:', error)
          ElMessage.error('图片上传失败')
          reject(error)
        })
      })
    })
  )
  callback(res)
}

// 发布文章
const handlePublish = async () => {
  if (!validateForm()) return
  
  loading.value = true
  try {
    const submitData = {
      ...form.value,
      tagIds: form.value.tagIds.map(id => Number(id))
    }
    
    if (isEdit.value) {
      await updateArticle({ ...submitData, id: route.params.id, status: 1 })
      ElMessage.success('更新成功')
    } else {
      await publishArticle(submitData)
      ElMessage.success('发布成功')
    }
    router.push('/my/articles')
  } catch (error) {
    console.error('发布失败:', error)
  } finally {
    loading.value = false
  }
}

// 保存草稿
const handleSaveDraft = async () => {
  if (!form.value.title) {
    ElMessage.warning('请输入文章标题')
    return
  }
  
  loading.value = true
  try {
    const submitData = {
      ...form.value,
      tagIds: form.value.tagIds.map(id => Number(id))
    }
    
    if (isEdit.value) {
      await updateArticle({ ...submitData, id: route.params.id, status: 0 })
      ElMessage.success('保存成功')
    } else {
      await saveDraft(submitData)
      ElMessage.success('草稿已保存')
    }
    router.push('/my/articles')
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    loading.value = false
  }
}

// 表单验证
const validateForm = () => {
  if (!form.value.title) {
    ElMessage.warning('请输入文章标题')
    return false
  }
  if (!form.value.content) {
    ElMessage.warning('请输入文章内容')
    return false
  }
  return true
}

onMounted(() => {
  loadCategories()
  loadTags()
  loadArticle()
})
</script>

<style scoped>
.article-edit {
  min-height: 100vh;
  background: #f5f5f5;
}

.navbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 30px;
  height: 64px;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  position: sticky;
  top: 0;
  z-index: 1000;
}

.logo {
  font-size: 28px;
  font-weight: 700;
  background: linear-gradient(135deg, #4db6ac 0%, #26a69a 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  cursor: pointer;
  user-select: none;
}

.nav-actions {
  display: flex;
  gap: 12px;
}

.container {
  max-width: 1200px;
  margin: 30px auto;
  padding: 0 30px 60px;
}

.edit-form {
  background: #fff;
  padding: 30px;
  border-radius: 10px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

/* Markdown 编辑器样式 */
:deep(.md-editor) {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  min-height: 600px;
}

:deep(.md-editor-toolbar) {
  border-bottom: 1px solid #e4e7ed;
  background: #fafafa;
  border-radius: 8px 8px 0 0;
  padding: 8px;
}

:deep(.md-editor-toolbar-item) {
  padding: 6px 10px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

:deep(.md-editor-toolbar-item:hover) {
  background: #4db6ac;
  color: #fff;
}

:deep(.md-editor-textarea) {
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 14px;
  line-height: 1.8;
  padding: 20px;
}

:deep(.md-editor-preview-wrapper) {
  padding: 20px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .container {
    padding: 0 15px 30px;
    margin: 15px auto;
  }
  
  .edit-form {
    padding: 20px;
  }
  
  .navbar {
    padding: 0 15px;
  }
}
</style>
