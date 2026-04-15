<template>
  <div class="admin-container">
    <!-- 侧边栏 -->
    <el-aside width="200px" class="sidebar">
      <div class="logo">
        <h2>XLog 管理</h2>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="admin-menu"
        @select="handleMenuSelect"
      >
        <el-menu-item index="dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据概览</span>
        </el-menu-item>
        <el-menu-item index="articles">
          <el-icon><Document /></el-icon>
          <span>文章管理</span>
        </el-menu-item>
        <el-menu-item index="comments">
          <el-icon><ChatDotRound /></el-icon>
          <span>评论审核</span>
          <el-badge v-if="pendingCommentCount > 0" :value="pendingCommentCount" class="badge" />
        </el-menu-item>
        <el-menu-item index="categories">
          <el-icon><Folder /></el-icon>
          <span>分类管理</span>
        </el-menu-item>
        <el-menu-item index="tags">
          <el-icon><PriceTag /></el-icon>
          <span>标签管理</span>
        </el-menu-item>
        <el-menu-item index="users">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 主内容区 -->
    <el-main class="main-content">
      <!-- 顶部导航 -->
      <div class="top-bar">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item>首页</el-breadcrumb-item>
          <el-breadcrumb-item>{{ currentPageTitle }}</el-breadcrumb-item>
        </el-breadcrumb>
        <div class="user-info">
          <el-dropdown @command="handleCommand">
            <span class="user-name">
              <el-avatar :size="32" :icon="UserFilled" />
              {{ user.nickname || user.username }}
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="home">返回首页</el-dropdown-item>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <!-- 内容区域 -->
      <div class="content-area">
        <!-- 数据概览 -->
        <div v-if="activeMenu === 'dashboard'" class="dashboard">
          <el-row :gutter="20">
            <el-col :span="6">
              <el-card class="stat-card">
                <div class="stat-icon" style="background: #409eff">
                  <el-icon size="30"><Document /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ stats.articleCount }}</div>
                  <div class="stat-label">文章总数</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stat-card">
                <div class="stat-icon" style="background: #67c23a">
                  <el-icon size="30"><View /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ stats.totalViews }}</div>
                  <div class="stat-label">总阅读量</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stat-card">
                <div class="stat-icon" style="background: #e6a23c">
                  <el-icon size="30"><ChatDotRound /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ stats.commentCount }}</div>
                  <div class="stat-label">评论总数</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stat-card">
                <div class="stat-icon" style="background: #f56c6c">
                  <el-icon size="30"><User /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ stats.userCount }}</div>
                  <div class="stat-label">用户总数</div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <el-card class="chart-card" style="margin-top: 20px">
            <h3>最近7天访问量</h3>
            <div class="chart-placeholder">
              <p>图表功能待集成（可使用 ECharts）</p>
            </div>
          </el-card>
        </div>

        <!-- 文章管理 -->
        <div v-if="activeMenu === 'articles'" class="article-management">
          <div class="toolbar">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索文章标题"
              style="width: 300px"
              @keyup.enter="loadArticles"
            >
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>
            <el-select v-model="statusFilter" placeholder="状态筛选" style="width: 150px; margin-left: 10px" @change="loadArticles">
              <el-option label="全部" value="" />
              <el-option label="草稿" :value="0" />
              <el-option label="已发布" :value="1" />
            </el-select>
          </div>

          <el-table :data="articles" style="width: 100%; margin-top: 20px" v-loading="loading">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
            <el-table-column prop="authorName" label="作者" width="120" />
            <el-table-column prop="categoryName" label="分类" width="100" />
            <el-table-column prop="viewCount" label="阅读" width="80" />
            <el-table-column prop="likeCount" label="点赞" width="80" />
            <el-table-column prop="commentCount" label="评论" width="80" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'">
                  {{ row.status === 1 ? '已发布' : '草稿' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="publishTime" label="发布时间" width="180">
              <template #default="{ row }">
                {{ formatDate(row.publishTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button size="small" @click="viewArticle(row.id)">查看</el-button>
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
        </div>

        <!-- 评论审核 -->
        <div v-if="activeMenu === 'comments'" class="comment-moderation">
          <el-alert
            v-if="pendingComments.length === 0"
            title="暂无待审核评论"
            type="success"
            :closable="false"
            show-icon
          />
          
          <el-table v-else :data="pendingComments" style="width: 100%" v-loading="loading">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="userName" label="评论者" width="120" />
            <el-table-column prop="content" label="评论内容" min-width="250" show-overflow-tooltip />
            <el-table-column prop="createTime" label="评论时间" width="180">
              <template #default="{ row }">
                {{ formatDate(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button size="small" type="success" @click="auditComment(row.id, 1)">通过</el-button>
                <el-button size="small" type="danger" @click="auditComment(row.id, 2)">拒绝</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 分类管理 -->
        <div v-if="activeMenu === 'categories'" class="category-management">
          <el-button type="primary" @click="showCategoryDialog()" style="margin-bottom: 20px">
            <el-icon><Plus /></el-icon> 新增分类
          </el-button>

          <el-table :data="categories" style="width: 100%" row-key="id" v-loading="loading">
            <el-table-column prop="name" label="分类名称" min-width="150" />
            <el-table-column prop="description" label="描述" min-width="200" />
            <el-table-column prop="sort" label="排序" width="80" />
            <el-table-column prop="createTime" label="创建时间" width="180">
              <template #default="{ row }">
                {{ formatDate(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button size="small" @click="showCategoryDialog(row)">编辑</el-button>
                <el-button size="small" type="danger" @click="deleteCategory(row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 标签管理 -->
        <div v-if="activeMenu === 'tags'" class="tag-management">
          <el-button type="primary" @click="showTagDialog()" style="margin-bottom: 20px">
            <el-icon><Plus /></el-icon> 新增标签
          </el-button>

          <el-table :data="tags" style="width: 100%" v-loading="loading">
            <el-table-column prop="name" label="标签名称" min-width="150" />
            <el-table-column prop="createTime" label="创建时间" width="180">
              <template #default="{ row }">
                {{ formatDate(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button size="small" @click="showTagDialog(row)">编辑</el-button>
                <el-button size="small" type="danger" @click="deleteTag(row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 用户管理 -->
        <div v-if="activeMenu === 'users'" class="user-management">
          <el-alert
            title="用户管理功能开发中"
            type="info"
            :closable="false"
            show-icon
          />
        </div>
      </div>
    </el-main>

    <!-- 分类对话框 -->
    <el-dialog v-model="categoryDialogVisible" :title="categoryForm.id ? '编辑分类' : '新增分类'" width="500px">
      <el-form :model="categoryForm" label-width="80px">
        <el-form-item label="分类名称">
          <el-input v-model="categoryForm.name" />
        </el-form-item>
        <el-form-item label="父分类">
          <el-select v-model="categoryForm.parentId" placeholder="选择父分类">
            <el-option label="无（顶级分类）" :value="0" />
            <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="categoryForm.sort" :min="0" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="categoryForm.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="categoryDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveCategory">确定</el-button>
      </template>
    </el-dialog>

    <!-- 标签对话框 -->
    <el-dialog v-model="tagDialogVisible" :title="tagForm.id ? '编辑标签' : '新增标签'" width="500px">
      <el-form :model="tagForm" label-width="80px">
        <el-form-item label="标签名称">
          <el-input v-model="tagForm.name" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="tagDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveTag">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { UserFilled } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { deleteArticle as deleteArticleApi } from '@/api/article'
import { getAllCategories, createCategory, updateCategory, deleteCategory as deleteCategoryApi } from '@/api/category'
import { getAllTags, createTag, updateTag, deleteTag as deleteTagApi } from '@/api/tag'

const router = useRouter()
const activeMenu = ref('dashboard')
const user = computed(() => JSON.parse(localStorage.getItem('user') || '{}'))

// 统计数据
const stats = ref({
  articleCount: 0,
  totalViews: 0,
  commentCount: 0,
  userCount: 0
})

// 文章管理
const articles = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const statusFilter = ref('')
const loading = ref(false)

// 评论审核
const pendingComments = ref([])
const pendingCommentCount = ref(0)

// 分类管理
const categories = ref([])
const categoryDialogVisible = ref(false)
const categoryForm = ref({
  id: null,
  name: '',
  parentId: 0,
  sort: 0,
  description: ''
})

// 标签管理
const tags = ref([])
const tagDialogVisible = ref(false)
const tagForm = ref({
  id: null,
  name: ''
})

const currentPageTitle = computed(() => {
  const titles = {
    dashboard: '数据概览',
    articles: '文章管理',
    comments: '评论审核',
    categories: '分类管理',
    tags: '标签管理',
    users: '用户管理'
  }
  return titles[activeMenu.value] || ''
})

// 菜单选择
const handleMenuSelect = (index) => {
  activeMenu.value = index
  if (index === 'dashboard') loadStats()
  if (index === 'articles') loadArticles()
  if (index === 'comments') loadPendingComments()
  if (index === 'categories') loadCategories()
  if (index === 'tags') loadTags()
}

// 加载统计数据
const loadStats = async () => {
  try {
    const res = await request.get('/admin/stats')
    if (res.data) {
      stats.value = res.data
    }
  } catch (error) {
    console.error(error)
  }
}

// 加载文章列表
const loadArticles = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    if (statusFilter.value !== '') {
      params.status = statusFilter.value
    }
    
    const res = await request.get('/admin/article/list', { params })
    articles.value = res.data.list
    total.value = res.data.total
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 加载待审核评论
const loadPendingComments = async () => {
  loading.value = true
  try {
    const res = await request.get('/admin/comment/pending')
    pendingComments.value = res.data
    pendingCommentCount.value = res.data.length
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 审核评论
const auditComment = async (id, status) => {
  try {
    await request.put(`/admin/comment/audit/${id}`, null, { params: { status } })
    ElMessage.success('操作成功')
    loadPendingComments()
  } catch (error) {
    console.error(error)
  }
}

// 加载分类
const loadCategories = async () => {
  loading.value = true
  try {
    const res = await getAllCategories()
    categories.value = res.data
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 显示分类对话框
const showCategoryDialog = (category = null) => {
  if (category) {
    categoryForm.value = { ...category }
  } else {
    categoryForm.value = {
      id: null,
      name: '',
      parentId: 0,
      sort: 0,
      description: ''
    }
  }
  categoryDialogVisible.value = true
}

// 保存分类
const saveCategory = async () => {
  try {
    if (categoryForm.value.id) {
      await updateCategory(categoryForm.value)
      ElMessage.success('更新成功')
    } else {
      await createCategory(categoryForm.value)
      ElMessage.success('创建成功')
    }
    categoryDialogVisible.value = false
    loadCategories()
  } catch (error) {
    console.error(error)
  }
}

// 删除分类
const deleteCategory = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这个分类吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteCategoryApi(id)
    ElMessage.success('删除成功')
    loadCategories()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

// 加载标签
const loadTags = async () => {
  loading.value = true
  try {
    const res = await getAllTags()
    tags.value = res.data
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 显示标签对话框
const showTagDialog = (tag = null) => {
  if (tag) {
    tagForm.value = { ...tag }
  } else {
    tagForm.value = {
      id: null,
      name: ''
    }
  }
  tagDialogVisible.value = true
}

// 保存标签
const saveTag = async () => {
  try {
    if (tagForm.value.id) {
      await updateTag(tagForm.value)
      ElMessage.success('更新成功')
    } else {
      await createTag(tagForm.value)
      ElMessage.success('创建成功')
    }
    tagDialogVisible.value = false
    loadTags()
  } catch (error) {
    console.error(error)
  }
}

// 删除标签
const deleteTag = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这个标签吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteTagApi(id)
    ElMessage.success('删除成功')
    loadTags()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

// 查看文章
const viewArticle = (id) => {
  window.open(`/article/${id}`, '_blank')
}

// 删除文章
const deleteArticle = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这篇文章吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteArticleApi(id)
    ElMessage.success('删除成功')
    loadArticles()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

// 下拉菜单命令
const handleCommand = (command) => {
  if (command === 'home') {
    router.push('/')
  } else if (command === 'logout') {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    ElMessage.success('已退出登录')
    router.push('/login')
  }
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

onMounted(() => {
  // 初始化加载数据
  loadStats()
  loadPendingComments()
})
</script>

<style scoped>
.admin-container {
  display: flex;
  height: 100vh;
  background: #f0f2f5;
}

.sidebar {
  background: #001529;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.1);
}

.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #002140;
}

.logo h2 {
  color: #fff;
  margin: 0;
  font-size: 20px;
}

.admin-menu {
  border-right: none;
  background: #001529;
}

.admin-menu :deep(.el-menu-item) {
  color: rgba(255, 255, 255, 0.65);
}

.admin-menu :deep(.el-menu-item:hover),
.admin-menu :deep(.el-menu-item.is-active) {
  color: #fff;
  background: #1890ff;
}

.badge {
  position: absolute;
  top: 50%;
  right: 20px;
  transform: translateY(-50%);
}

.main-content {
  padding: 0;
  background: #f0f2f5;
}

.top-bar {
  height: 64px;
  background: #fff;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.user-info {
  display: flex;
  align-items: center;
}

.user-name {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #333;
}

.content-area {
  padding: 24px;
  min-height: calc(100vh - 64px);
}

/* 数据概览 */
.stat-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 30px 20px;
  transition: all 0.3s;
  cursor: pointer;
  text-align: center;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  margin-bottom: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.stat-info {
  width: 100%;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #333;
  line-height: 1.2;
  text-align: center;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #999;
  text-align: center;
}

.chart-card h3 {
  margin: 0 0 20px 0;
  color: #333;
}

.chart-placeholder {
  height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f9f9f9;
  border-radius: 4px;
  color: #999;
}

/* 工具栏 */
.toolbar {
  display: flex;
  align-items: center;
}

/* 表格样式优化 */
:deep(.el-table) {
  border-radius: 4px;
  overflow: hidden;
}

:deep(.el-table th) {
  background: #fafafa;
  color: #333;
  font-weight: 600;
}

:deep(.el-table--striped .el-table__body tr.el-table__row--striped td) {
  background: #fafafa;
}
</style>
