<template>
  <div class="home">
    <!-- 顶部导航栏 -->
    <header class="top-header">
      <div class="header-inner">
        <div class="logo" @click="$router.push('/')">
          <h1>XLog</h1>
        </div>
        
        <nav class="main-nav">
          <router-link to="/" class="nav-item active">首页</router-link>
          <div class="nav-item dropdown">
            <span>分类 <i class="arrow">▼</i></span>
            <div class="dropdown-menu">
              <router-link 
                v-for="cat in categories" 
                :key="cat.id" 
                :to="`/category/${cat.id}`"
                class="dropdown-item"
              >
                {{ cat.name }}
              </router-link>
            </div>
          </div>
          <router-link to="/hot" class="nav-item">热门</router-link>
          <router-link to="/about" class="nav-item">关于</router-link>
        </nav>

        <div class="header-right">
          <!-- 搜索框 -->
          <div class="search-box">
            <input 
              v-model="searchKeyword"
              type="text" 
              placeholder="搜索文章..."
              @keyup.enter="handleSearch"
            />
            <button @click="handleSearch">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="11" cy="11" r="8"/>
                <path d="m21 21-4.35-4.35"/>
              </svg>
            </button>
          </div>

          <!-- 未登录 -->
          <template v-if="!isLoggedIn">
            <router-link to="/login" class="btn-login">登录</router-link>
            <router-link to="/register" class="btn-register">注册</router-link>
          </template>

          <!-- 已登录 -->
          <template v-else>
            <router-link to="/article/edit" class="btn-write">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M12 20h9"/>
                <path d="M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4L16.5 3.5z"/>
              </svg>
              写文章
            </router-link>
            
            <div class="user-menu">
              <div class="user-avatar" @click="showUserMenu = !showUserMenu">
                <img :src="user.avatar || defaultAvatar" :alt="user.nickname" />
                <span class="username">{{ user.nickname || user.username }}</span>
              </div>
              
              <div v-if="showUserMenu" class="user-dropdown">
                <router-link to="/my/articles" class="dropdown-item">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
                    <polyline points="14 2 14 8 20 8"/>
                  </svg>
                  我的文章
                </router-link>
                <router-link to="/settings" class="dropdown-item">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <circle cx="12" cy="12" r="3"/>
                    <path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z"/>
                  </svg>
                  账号设置
                </router-link>
                <template v-if="user.role === 1">
                  <div class="divider"></div>
                  <router-link to="/admin" class="dropdown-item admin-link">
                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                      <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                    </svg>
                    管理后台
                  </router-link>
                </template>
                <div class="divider"></div>
                <a href="javascript:;" class="dropdown-item logout" @click="handleLogout">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/>
                    <polyline points="16 17 21 12 16 7"/>
                    <line x1="21" y1="12" x2="9" y2="12"/>
                  </svg>
                  退出登录
                </a>
              </div>
            </div>
          </template>
        </div>
      </div>
    </header>

    <!-- 主内容区 -->
    <div class="main-container">
      <div class="content-wrapper">
        <!-- 左侧文章列表 -->
        <main class="article-main">
          <!-- 文章卡片 -->
          <div v-if="articles.length > 0" class="article-list">
            <article v-for="article in articles" :key="article.id" class="article-card">
              <div class="article-header">
                <h2 class="article-title" @click="goToArticle(article.id)">
                  {{ article.title }}
                </h2>
              </div>
              
              <div class="article-body">
                <p class="article-summary">{{ article.summary || '暂无摘要' }}</p>
              </div>

              <div class="article-footer">
                <div class="article-meta">
                  <span class="meta-item">
                    <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                      <circle cx="12" cy="7" r="4"/>
                    </svg>
                    {{ article.authorName }}
                  </span>
                  <span class="meta-item">
                    <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                      <circle cx="12" cy="12" r="3"/>
                    </svg>
                    {{ article.viewCount }}
                  </span>
                  <span class="meta-item">
                    <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
                    </svg>
                    {{ article.commentCount }}
                  </span>
                  <span class="meta-item">
                    <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <circle cx="12" cy="12" r="10"/>
                      <polyline points="12 6 12 12 16 14"/>
                    </svg>
                    {{ formatDate(article.publishTime) }}
                  </span>
                </div>
                <div class="article-tags" v-if="article.tagNames">
                  <span v-for="tag in article.tagNames" :key="tag" class="tag">{{ tag }}</span>
                </div>
              </div>
            </article>

            <!-- 分页 -->
            <div class="pagination-wrapper">
              <el-pagination
                v-model:current-page="pageNum"
                :page-size="pageSize"
                :total="total"
                layout="prev, pager, next"
                @current-change="loadArticles"
              />
            </div>
          </div>

          <!-- 空状态 -->
          <div v-else class="empty-state">
            <svg width="120" height="120" viewBox="0 0 24 24" fill="none" stroke="#ccc" stroke-width="1">
              <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
              <polyline points="14 2 14 8 20 8"/>
              <line x1="16" y1="13" x2="8" y2="13"/>
              <line x1="16" y1="17" x2="8" y2="17"/>
              <polyline points="10 9 9 9 8 9"/>
            </svg>
            <p>暂无文章</p>
          </div>
        </main>

        <!-- 右侧边栏 -->
        <aside class="sidebar">
          <!-- 热门文章 -->
          <div class="sidebar-widget">
            <h3 class="widget-title">热门文章</h3>
            <div v-if="hotArticles.length > 0" class="hot-list">
              <div 
                v-for="(article, index) in hotArticles" 
                :key="article.id"
                class="hot-item"
                @click="goToArticle(article.id)"
              >
                <span class="hot-rank" :class="{ 'top3': index < 3 }">{{ index + 1 }}</span>
                <span class="hot-title">{{ article.title }}</span>
              </div>
            </div>
            <div v-else class="empty-widget">暂无热门文章</div>
          </div>

          <!-- 标签云 -->
          <div class="sidebar-widget">
            <h3 class="widget-title">标签云</h3>
            <div v-if="tags.length > 0" class="tag-cloud">
              <span v-for="tag in tags" :key="tag.id" class="cloud-tag">{{ tag.name }}</span>
            </div>
            <div v-else class="empty-widget">暂无标签</div>
          </div>

          <!-- 网站信息 -->
          <div class="sidebar-widget">
            <h3 class="widget-title">关于本站</h3>
            <div class="site-info">
              <p>一个专注于技术分享的博客平台</p>
              <p>文章数: <strong>{{ total }}</strong></p>
            </div>
          </div>
        </aside>
      </div>
    </div>

    <!-- 页脚 -->
    <footer class="footer">
      <div class="footer-inner">
        <p>&copy; 2026 XLog Blog. All rights reserved.</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getArticleList, getHotArticles } from '@/api/article'
import { getAllCategories } from '@/api/category'
import { getAllTags } from '@/api/tag'

const router = useRouter()
const route = useRoute()

// 默认头像
const defaultAvatar = 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24"%3E%3Cpath fill="%23ddd" d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 3c1.66 0 3 1.34 3 3s-1.34 3-3 3-3-1.34-3-3 1.34-3 3-3zm0 14.2c-2.5 0-4.71-1.28-6-3.22.03-1.99 4-3.08 6-3.08 1.99 0 5.97 1.09 6 3.08-1.29 1.94-3.5 3.22-6 3.22z"/%3E%3C/svg%3E'

// 数据
const articles = ref([])
const hotArticles = ref([])
const categories = ref([])
const tags = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const categoryId = ref(null)
const showUserMenu = ref(false)

// 计算属性
const isLoggedIn = computed(() => !!localStorage.getItem('token'))
const user = computed(() => JSON.parse(localStorage.getItem('user') || '{}'))

// 加载文章列表
const loadArticles = async () => {
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    if (categoryId.value) {
      params.categoryId = categoryId.value
    }
    if (searchKeyword.value) {
      params.keyword = searchKeyword.value
    }
    
    const res = await getArticleList(params)
    articles.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('加载文章失败:', error)
    articles.value = []
  }
}

// 加载热门文章
const loadHotArticles = async () => {
  try {
    const res = await getHotArticles(10)
    hotArticles.value = res.data || []
  } catch (error) {
    console.error('加载热门文章失败:', error)
  }
}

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

// 搜索
const handleSearch = () => {
  pageNum.value = 1
  loadArticles()
}

// 跳转到文章详情
const goToArticle = (id) => {
  router.push(`/article/${id}`)
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const now = new Date()
  const diff = now - date
  
  // 小于1小时显示分钟前
  if (diff < 3600000) {
    const minutes = Math.floor(diff / 60000)
    return minutes < 1 ? '刚刚' : `${minutes}分钟前`
  }
  
  // 小于24小时显示小时前
  if (diff < 86400000) {
    const hours = Math.floor(diff / 3600000)
    return `${hours}小时前`
  }
  
  // 小于7天显示天前
  if (diff < 604800000) {
    const days = Math.floor(diff / 86400000)
    return `${days}天前`
  }
  
  // 否则显示具体日期
  return date.toLocaleDateString('zh-CN')
}

// 退出登录
const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  ElMessage.success('已退出登录')
  router.push('/')
}

// 点击其他地方关闭用户菜单
const handleClickOutside = (e) => {
  const userMenu = document.querySelector('.user-menu')
  if (userMenu && !userMenu.contains(e.target)) {
    showUserMenu.value = false
  }
}

// Watch for category changes
watch(() => route.params.id, (newId) => {
  categoryId.value = newId || null
  pageNum.value = 1
  loadArticles()
})

// 生命周期
onMounted(() => {
  // 检查是否是分类页面
  if (route.params.id) {
    categoryId.value = route.params.id
  }
  
  loadArticles()
  loadHotArticles()
  loadCategories()
  loadTags()
  
  // 添加全局点击事件
  document.addEventListener('click', handleClickOutside)
})

onBeforeUnmount(() => {
  document.removeEventListener('click', handleClickOutside)
})
</script>

<style scoped>
/* 全局样式重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.home {
  min-height: 100vh;
  background: #f5f5f5;
}

/* 顶部导航栏 */
.top-header {
  background: #fff;
  border-bottom: 1px solid #e8e8e8;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  position: sticky;
  top: 0;
  z-index: 1000;
}

.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  cursor: pointer;
  user-select: none;
}

.logo h1 {
  font-size: 28px;
  font-weight: 700;
  background: linear-gradient(135deg, #4db6ac 0%, #26a69a 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

/* 主导航 */
.main-nav {
  display: flex;
  gap: 8px;
}

.nav-item {
  padding: 8px 16px;
  color: #333;
  text-decoration: none;
  font-size: 15px;
  border-radius: 4px;
  transition: all 0.3s;
  cursor: pointer;
  position: relative;
}

.nav-item:hover,
.nav-item.active {
  color: #4db6ac;
  background: rgba(77, 182, 172, 0.08);
}

.arrow {
  font-size: 10px;
  margin-left: 4px;
}

/* 下拉菜单 */
.dropdown {
  position: relative;
}

.dropdown-menu {
  position: absolute;
  top: 100%;
  left: 0;
  background: #fff;
  border: 1px solid #e8e8e8;
  border-radius: 4px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  min-width: 120px;
  padding: 8px 0;
  display: none;
  z-index: 100;
}

.dropdown:hover .dropdown-menu {
  display: block;
}

.dropdown-item {
  display: block;
  padding: 8px 16px;
  color: #333;
  text-decoration: none;
  font-size: 14px;
  transition: all 0.3s;
}

.dropdown-item:hover {
  background: #f5f5f5;
  color: #4db6ac;
}

/* 右侧区域 */
.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

/* 搜索框 */
.search-box {
  display: flex;
  align-items: center;
  border: 1px solid #e8e8e8;
  border-radius: 20px;
  overflow: hidden;
  background: #f5f5f5;
}

.search-box input {
  border: none;
  background: transparent;
  padding: 8px 16px;
  font-size: 14px;
  width: 200px;
  outline: none;
}

.search-box button {
  border: none;
  background: transparent;
  padding: 8px 12px;
  cursor: pointer;
  color: #666;
  display: flex;
  align-items: center;
}

.search-box button:hover {
  color: #4db6ac;
}

/* 按钮样式 */
.btn-login,
.btn-register,
.btn-write {
  padding: 8px 20px;
  border-radius: 20px;
  font-size: 14px;
  text-decoration: none;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  gap: 6px;
}

.btn-login {
  color: #4db6ac;
  border: 1px solid #4db6ac;
}

.btn-login:hover {
  background: #4db6ac;
  color: #fff;
}

.btn-register {
  background: linear-gradient(135deg, #4db6ac 0%, #26a69a 100%);
  color: #fff;
  border: none;
}

.btn-register:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(77, 182, 172, 0.4);
}

.btn-write {
  background: linear-gradient(135deg, #4db6ac 0%, #26a69a 100%);
  color: #fff;
  border: none;
}

.btn-write:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(77, 182, 172, 0.4);
}

/* 用户菜单 */
.user-menu {
  position: relative;
}

.user-avatar {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 20px;
  transition: all 0.3s;
}

.user-avatar:hover {
  background: #f5f5f5;
}

.user-avatar img {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
}

.username {
  font-size: 14px;
  color: #333;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-dropdown {
  position: absolute;
  top: 100%;
  right: 0;
  margin-top: 8px;
  background: #fff;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
  min-width: 180px;
  padding: 8px 0;
  z-index: 100;
}

.user-dropdown .dropdown-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  color: #333;
  text-decoration: none;
  font-size: 14px;
  transition: all 0.3s;
}

.user-dropdown .dropdown-item:hover {
  background: #f5f5f5;
  color: #4db6ac;
}

.user-dropdown .admin-link {
  color: #4db6ac;
  font-weight: 500;
}

.user-dropdown .logout {
  color: #f56c6c;
}

.user-dropdown .logout:hover {
  background: #fef0f0;
}

.divider {
  height: 1px;
  background: #e8e8e8;
  margin: 8px 0;
}

/* 主内容区 */
.main-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px 20px 40px 20px;
  min-height: calc(100vh - 64px - 80px);
  display: flex;
  flex-direction: column;
}

.content-wrapper {
  display: grid;
  grid-template-columns: 1fr 300px;
  gap: 20px;
  flex: 1;
}

/* 文章列表 */
.article-main {
  min-height: 600px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  padding: 24px;
  display: flex;
  flex-direction: column;
}

/* 文章列表 */
.article-list {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.article-card {
  background: #fff;
  border-radius: 10px;
  padding: 24px;
  margin-bottom: 16px;
  transition: all 0.3s ease;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.article-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 28px rgba(0, 0, 0, 0.12);
}

.article-header {
  margin-bottom: 12px;
}

.article-title {
  font-size: 22px;
  font-weight: 600;
  color: #333;
  line-height: 1.4;
  transition: color 0.3s;
}

.article-card:hover .article-title {
  color: #4db6ac;
}

.article-body {
  margin-bottom: 16px;
}

.article-summary {
  color: #666;
  font-size: 15px;
  line-height: 1.8;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.article-meta {
  display: flex;
  gap: 20px;
  color: #999;
  font-size: 13px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.article-tags {
  display: flex;
  gap: 8px;
}

.tag {
  padding: 4px 12px;
  background: #f5f5f5;
  color: #666;
  border-radius: 12px;
  font-size: 12px;
}

/* 分页 */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: auto;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

/* 分页器样式美化 */
:deep(.el-pagination) {
  background: transparent;
  padding: 0;
  box-shadow: none;
}

:deep(.el-pagination .btn-prev),
:deep(.el-pagination .btn-next),
:deep(.el-pagination .el-pager li) {
  background-color: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  margin: 0 4px;
  min-width: 32px;
  height: 32px;
  line-height: 32px;
  transition: all 0.3s;
}

:deep(.el-pagination .btn-prev:hover),
:deep(.el-pagination .btn-next:hover),
:deep(.el-pagination .el-pager li:hover) {
  color: #4db6ac;
  border-color: #4db6ac;
  background-color: rgba(77, 182, 172, 0.05);
}

:deep(.el-pagination .el-pager li.is-active) {
  background: linear-gradient(135deg, #4db6ac 0%, #26a69a 100%);
  color: #fff;
  border-color: #4db6ac;
  font-weight: 600;
}

:deep(.el-pagination .btn-prev:disabled),
:deep(.el-pagination .btn-next:disabled) {
  background-color: #f5f7fa;
  border-color: #e4e7ed;
  color: #c0c4cc;
  cursor: not-allowed;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: #999;
}

.empty-state svg {
  margin-bottom: 16px;
}

.empty-state p {
  font-size: 16px;
}

/* 侧边栏 */
.sidebar {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.sidebar-widget {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.widget-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 2px solid #4db6ac;
}

/* 热门文章 */
.hot-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.hot-item {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding: 8px;
  border-radius: 4px;
  transition: all 0.3s;
}

.hot-item:hover {
  background: #f5f5f5;
}

.hot-rank {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #e8e8e8;
  color: #666;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
}

.hot-rank.top3 {
  background: linear-gradient(135deg, #4db6ac 0%, #26a69a 100%);
  color: #fff;
}

.hot-title {
  flex: 1;
  font-size: 14px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.hot-item:hover .hot-title {
  color: #4db6ac;
}

/* 标签云 */
.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.cloud-tag {
  padding: 6px 12px;
  background: #f5f5f5;
  color: #666;
  border-radius: 4px;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.3s;
}

.cloud-tag:hover {
  background: #4db6ac;
  color: #fff;
}

/* 网站信息 */
.site-info {
  color: #666;
  font-size: 14px;
  line-height: 1.8;
}

.site-info strong {
  color: #4db6ac;
}

/* 空组件 */
.empty-widget {
  text-align: center;
  color: #999;
  padding: 20px 0;
  font-size: 14px;
}

/* 页脚 */
.footer {
  background: #fff;
  border-top: 1px solid #e8e8e8;
  padding: 30px 20px;
  text-align: center;
  color: #999;
  font-size: 14px;
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.03);
}

.footer p {
  margin: 0;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .content-wrapper {
    grid-template-columns: 1fr;
  }
  
  .sidebar {
    display: none;
  }
}

@media (max-width: 768px) {
  .header-inner {
    padding: 0 15px;
  }
  
  .main-nav {
    display: none;
  }
  
  .search-box input {
    width: 150px;
  }
  
  .btn-write .svg {
    display: none;
  }
  
  .btn-write {
    padding: 8px 12px;
  }
  
  .article-card {
    padding: 16px;
  }
  
  .article-title {
    font-size: 18px;
  }
  
  .article-footer {
    flex-direction: column;
    gap: 12px;
    align-items: flex-start;
  }
}
</style>
