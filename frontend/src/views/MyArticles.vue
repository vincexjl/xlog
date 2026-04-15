<template>
  <div class="my-articles">
    <el-menu mode="horizontal" class="navbar">
      <div class="logo" @click="$router.push('/')">XLog</div>
      <el-button @click="$router.push('/')">返回首页</el-button>
    </el-menu>

    <div class="container">
      <el-card>
        <div class="header">
          <h2>我的文章</h2>
          <el-button type="primary" @click="$router.push('/article/edit')">写文章</el-button>
        </div>

        <el-tabs v-model="activeTab" @tab-change="loadArticles">
          <el-tab-pane label="全部" name="all" />
          <el-tab-pane label="草稿" name="0" />
          <el-tab-pane label="已发布" name="1" />
        </el-tabs>

        <el-table :data="articles" style="width: 100%">
          <el-table-column prop="title" label="标题" min-width="200" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'">
                {{ row.status === 1 ? '已发布' : '草稿' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="viewCount" label="阅读" width="80" />
          <el-table-column prop="likeCount" label="点赞" width="80" />
          <el-table-column prop="commentCount" label="评论" width="80" />
          <el-table-column prop="publishTime" label="发布时间" width="180">
            <template #default="{ row }">
              {{ formatDate(row.publishTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click="editArticle(row.id)">编辑</el-button>
              <el-button size="small" type="danger" @click="deleteArticle(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-pagination
          v-model:current-page="pageNum"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          @current-change="loadArticles"
          style="margin-top: 20px; justify-content: center"
        />
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyArticles, deleteArticle as deleteApi } from '@/api/article'

const router = useRouter()

const articles = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const activeTab = ref('all')

const loadArticles = async () => {
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    
    if (activeTab.value !== 'all') {
      params.status = parseInt(activeTab.value)
    }
    
    const res = await getMyArticles(params)
    articles.value = res.data.list
    total.value = res.data.total
  } catch (error) {
    console.error(error)
  }
}

const editArticle = (id) => {
  router.push(`/article/edit/${id}`)
}

const deleteArticle = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这篇文章吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteApi(id)
    ElMessage.success('删除成功')
    loadArticles()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

onMounted(() => {
  loadArticles()
})
</script>

<style scoped>
.navbar {
  display: flex;
  align-items: center;
  padding: 0 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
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
  margin: 20px auto;
  padding: 0 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header h2 {
  margin: 0;
}
</style>
