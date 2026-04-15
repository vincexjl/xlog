<template>
  <div class="article-edit">
    <el-menu mode="horizontal" class="navbar">
      <div class="logo" @click="$router.push('/')">XLog</div>
      <el-button @click="$router.back()">返回</el-button>
    </el-menu>

    <div class="container">
      <el-card>
        <h2>{{ isEdit ? '编辑文章' : '发布文章' }}</h2>
        
        <el-form :model="form" label-width="80px" label-position="right">
          <el-form-item label="标题">
            <el-input v-model="form.title" placeholder="请输入文章标题" size="large" />
          </el-form-item>
          
          <el-form-item label="摘要">
            <el-input 
              v-model="form.summary" 
              type="textarea" 
              :rows="3" 
              placeholder="文章摘要（可选）"
            />
          </el-form-item>
          
          <el-form-item label="分类">
            <el-select v-model="form.categoryId" placeholder="选择分类" clearable>
              <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
            </el-select>
          </el-form-item>
          
          <el-form-item label="标签">
            <el-select v-model="form.tagIds" multiple placeholder="选择标签" clearable>
              <el-option v-for="tag in tags" :key="tag.id" :label="tag.name" :value="tag.id" />
            </el-select>
          </el-form-item>
          
          <el-form-item label="内容">
            <el-tabs v-model="activeTab" class="edit-tabs">
              <el-tab-pane label="编辑" name="edit">
                <el-input
                  v-model="form.content"
                  type="textarea"
                  :rows="25"
                  placeholder="使用Markdown格式编写文章内容"
                />
              </el-tab-pane>
              <el-tab-pane label="预览" name="preview">
                <div class="markdown-preview" v-html="renderedContent"></div>
              </el-tab-pane>
            </el-tabs>
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" @click="handlePublish" :loading="loading" size="large">
              {{ isEdit ? '更新' : '发布' }}
            </el-button>
            <el-button @click="handleSaveDraft" :loading="loading" size="large">保存草稿</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import MarkdownIt from 'markdown-it'
import { publishArticle, saveDraft, updateArticle, getArticleDetail } from '@/api/article'
import { getAllCategories } from '@/api/category'
import { getAllTags } from '@/api/tag'

const route = useRoute()
const router = useRouter()
const md = new MarkdownIt()

const form = ref({
  title: '',
  summary: '',
  content: '',
  categoryId: null,
  tagIds: []
})

const categories = ref([])
const tags = ref([])
const activeTab = ref('edit')
const loading = ref(false)
const isEdit = computed(() => !!route.params.id)

const renderedContent = computed(() => {
  if (!form.value.content) return ''
  return md.render(form.value.content)
})

// 加载分类和标签
const loadCategories = async () => {
  try {
    const res = await getAllCategories()
    categories.value = res.data
  } catch (error) {
    console.error(error)
  }
}

const loadTags = async () => {
  try {
    const res = await getAllTags()
    tags.value = res.data
  } catch (error) {
    console.error(error)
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
    console.error(error)
  }
}

// 发布文章
const handlePublish = async () => {
  if (!validateForm()) return
  
  loading.value = true
  try {
    // 转换 tagIds 为 Long 类型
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
    console.error(error)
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
    // 转换 tagIds 为 Long 类型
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
    console.error(error)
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
.navbar {
  display: flex;
  align-items: center;
  padding: 0 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  background: #fff;
}

.logo {
  font-size: 24px;
  font-weight: bold;
  color: #667eea;
  margin-right: 40px;
  cursor: pointer;
}

.container {
  max-width: 1200px;
  margin: 30px auto;
  padding: 0 30px;
}

h2 {
  margin: 0 0 30px 0;
  color: #333;
  font-size: 24px;
  font-weight: 600;
}

/* 表单布局优化 */
:deep(.el-form) {
  max-width: 100%;
}

:deep(.el-form-item__label) {
  font-weight: 500;
  color: #333;
}

:deep(.el-form-item__content) {
  width: 100%;
}

/* 输入框和选择器宽度 */
:deep(.el-input),
:deep(.el-select),
:deep(.el-textarea) {
  width: 100%;
}

/* 内容编辑区 */
.edit-tabs {
  width: 100%;
}

:deep(.el-tabs__content) {
  width: 100%;
}

:deep(.el-tab-pane) {
  width: 100%;
}

/* 文本域样式 */
:deep(.el-textarea) {
  width: 100%;
}

:deep(.el-textarea__inner) {
  width: 100%;
  min-height: 600px;
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 14px;
  line-height: 1.6;
  padding: 15px;
}

:deep(.el-form-item__content) {
  flex: 1;
}

/* Markdown 预览区 */
.markdown-preview {
  min-height: 500px;
  padding: 20px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  line-height: 1.8;
  background: #fafafa;
  width: 100%;
  box-sizing: border-box;
}

.markdown-preview :deep(h1), 
.markdown-preview :deep(h2), 
.markdown-preview :deep(h3) {
  margin: 20px 0 10px 0;
  color: #333;
}

.markdown-preview :deep(p) {
  margin: 10px 0;
  color: #666;
}

.markdown-preview :deep(code) {
  background: #f5f5f5;
  padding: 2px 6px;
  border-radius: 3px;
  color: #e96900;
}

.markdown-preview :deep(pre) {
  background: #282c34;
  color: #abb2bf;
  padding: 15px;
  border-radius: 5px;
  overflow-x: auto;
}

.markdown-preview :deep(pre code) {
  background: transparent;
  color: inherit;
  padding: 0;
}

.markdown-preview :deep(blockquote) {
  border-left: 4px solid #667eea;
  padding-left: 15px;
  margin: 10px 0;
  color: #666;
}

.markdown-preview :deep(img) {
  max-width: 100%;
  height: auto;
  border-radius: 4px;
}

.markdown-preview :deep(table) {
  width: 100%;
  border-collapse: collapse;
  margin: 15px 0;
}

.markdown-preview :deep(table th),
.markdown-preview :deep(table td) {
  border: 1px solid #ddd;
  padding: 8px 12px;
  text-align: left;
}

.markdown-preview :deep(table th) {
  background: #f5f5f5;
  font-weight: 600;
}

/* 按钮区域 */
:deep(.el-form-item:last-child) {
  margin-top: 30px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .container {
    padding: 0 15px;
    margin: 20px auto;
  }
  
  h2 {
    font-size: 20px;
  }
  
  .markdown-preview {
    min-height: 300px;
    padding: 15px;
  }
}
</style>
