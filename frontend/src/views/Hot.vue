<template>
  <div class="hot">
    <!-- 顶部导航栏 -->
    <header class="top-header">
      <div class="header-inner">
        <div class="logo" @click="$router.push('/')">
          <h1>XLog</h1>
        </div>
        
        <nav class="main-nav">
          <router-link to="/" class="nav-item">首页</router-link>
          <router-link to="/hot" class="nav-item active">热门</router-link>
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
          
          <template v-if="!isLoggedIn">
            <router-link to="/login" class="btn-login">登录</router-link>
            <router-link to="/register" class="btn-register">注册</router-link>
          </template>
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
                <img :src="userInfo.avatar || defaultAvatar" :alt="userInfo.nickname" />
                <span class="username">{{ userInfo.nickname || userInfo.username }}</span>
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
                <template v-if="isAdmin">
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
          <div class="page-header">
            <h1 class="page-title">
              <el-icon style="vertical-align: middle; margin-right: 8px"><TrendCharts /></el-icon>
              热门文章
            </h1>
            <p class="page-subtitle">按阅读量排序，发现最受欢迎的技术文章</p>
          </div>

          <!-- 文章列表 -->
          <div class="article-list" v-loading="loading">
            <div 
              v-for="article in articles" 
              :key="article.id"
              class="article-card"
              @click="goToArticle(article.id)"
            >
              <div class="article-header">
                <h2 class="article-title">{{ article.title }}</h2>
              </div>
              
              <div class="article-body">
                <p class="article-summary">{{ article.summary || '暂无摘要' }}</p>
              </div>
              
              <div class="article-footer">
                <div class="article-meta">
                  <span class="meta-item">
                    <el-icon><User /></el-icon>
                    {{ article.authorName || '匿名' }}
                  </span>
                  <span class="meta-item">
                    <el-icon><View /></el-icon>
                    {{ article.viewCount || 0 }} 阅读
                  </span>
                  <span class="meta-item">
                    <el-icon><ChatDotRound /></el-icon>
                    {{ article.commentCount || 0 }} 评论
                  </span>
                  <span class="meta-item">
                    <el-icon><Star /></el-icon>
                    {{ article.likeCount || 0 }} 点赞
                  </span>
                  <span class="meta-item">
                    <el-icon><Clock /></el-icon>
                    {{ formatTime(article.publishTime) }}
                  </span>
                </div>
                <div class="article-tags" v-if="article.categoryName">
                  <span class="tag">{{ article.categoryName }}</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 空状态 -->
          <div v-if="!loading && articles.length === 0" class="empty-state">
            <svg width="120" height="120" viewBox="0 0 24 24" fill="none" stroke="#ccc" stroke-width="1">
              <circle cx="11" cy="11" r="8"/>
              <path d="m21 21-4.35-4.35"/>
            </svg>
            <p>暂无热门文章</p>
          </div>
        </main>

        <!-- 右侧边栏 -->
        <aside class="sidebar">
          <!-- 统计信息 -->
          <div class="sidebar-widget stats-widget">
            <h3 class="widget-title">热门统计</h3>
            <div class="stats-info">
              <div class="stat-item">
                <span class="stat-label">文章总数</span>
                <span class="stat-value">{{ articles.length }}</span>
              </div>
              <div class="stat-divider"></div>
              <div class="stat-item">
                <span class="stat-label">总阅读量</span>
                <span class="stat-value">{{ totalViews }}</span>
              </div>
            </div>
          </div>

          <!-- 阅读排行 -->
          <div class="sidebar-widget">
            <h3 class="widget-title">阅读排行 TOP 10</h3>
            <div v-if="articles.length > 0" class="hot-list">
              <div 
                v-for="(article, index) in articles.slice(0, 10)" 
                :key="article.id"
                class="hot-item"
                @click="goToArticle(article.id)"
              >
                <span class="hot-rank" :class="{ 'top3': index < 3 }">{{ index + 1 }}</span>
                <span class="hot-title">{{ article.title }}</span>
                <span class="hot-views">{{ article.viewCount || 0 }}</span>
              </div>
            </div>
            <div v-else class="empty-widget">暂无数据</div>
          </div>

          <!-- 关于本站 -->
          <div class="sidebar-widget">
            <h3 class="widget-title">关于本站</h3>
            <div class="site-info">
              <p>一个专注于技术分享的博客平台</p>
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
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { getHotArticles } from '@/api/article'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, View, ChatDotRound, Star, Clock, Search, TrendCharts } from '@element-plus/icons-vue'

const router = useRouter()

// 状态
const loading = ref(false)
const articles = ref([])
const searchKeyword = ref('')
const showUserMenu = ref(false)

// 用户信息
const isLoggedIn = computed(() => !!localStorage.getItem('token'))
const userInfo = computed(() => JSON.parse(localStorage.getItem('user') || '{}'))
const isAdmin = computed(() => userInfo.value.role === 1)
const defaultAvatar = 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24"%3E%3Cpath fill="%23ddd" d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 3c1.66 0 3 1.34 3 3s-1.34 3-3 3-3-1.34-3-3 1.34-3 3-3zm0 14.2c-2.5 0-4.71-1.28-6-3.22.03-1.99 4-3.08 6-3.08 1.99 0 5.97 1.09 6 3.08-1.29 1.94-3.5 3.22-6 3.22z"/%3E%3C/svg%3E'

// 计算总阅读量
const totalViews = computed(() => {
  return articles.value.reduce((sum, article) => sum + (article.viewCount || 0), 0)
})

// 加载热门文章
const loadHotArticles = async () => {
  try {
    loading.value = true
    const res = await getHotArticles(50)
    articles.value = res.data || []
  } catch (error) {
    console.error('加载热门文章失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)
  
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 30) return `${days}天前`
  
  return date.toLocaleDateString('zh-CN')
}

// 搜索
const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/', query: { keyword: searchKeyword.value } })
  }
}

// 跳转到文章详情
const goToArticle = (id) => {
  router.push(`/article/${id}`)
}

// 退出登录
const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    ElMessage.success('已退出登录')
    router.push('/')
  }).catch(() => {})
}

// 点击其他地方关闭菜单
const handleClickOutside = (event) => {
  const userMenu = document.querySelector('.user-menu')
  if (userMenu && !userMenu.contains(event.target)) {
    showUserMenu.value = false
  }
}

onMounted(() => {
  loadHotArticles()
  document.addEventListener('click', handleClickOutside)
})

onBeforeUnmount(() => {
  document.removeEventListener('click', handleClickOutside)
})
</script>

<style scoped>
.hot {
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
}

.nav-item:hover,
.nav-item.active {
  color: #4db6ac;
  background: rgba(77, 182, 172, 0.08);
}

/* 右侧区域 */
.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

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

/* 页面头部 */
.page-header {
  background: linear-gradient(135deg, #4db6ac 0%, #26a69a 100%);
  border-radius: 10px;
  padding: 30px;
  margin-bottom: 20px;
  color: #fff;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 8px 0;
}

.page-subtitle {
  font-size: 14px;
  opacity: 0.9;
  margin: 0;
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
  margin: 0;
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
  margin: 0;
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

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: #999;
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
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
  border-radius: 10px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.widget-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 16px 0;
  padding-bottom: 12px;
  border-bottom: 2px solid #4db6ac;
}

/* 统计信息 */
.stats-widget {
  background: linear-gradient(135deg, #4db6ac 0%, #26a69a 100%);
  color: #fff;
}

.stats-widget .widget-title {
  color: #fff;
  border-bottom-color: rgba(255, 255, 255, 0.3);
}

.stats-info {
  display: flex;
  gap: 20px;
}

.stat-item {
  flex: 1;
  text-align: center;
}

.stat-label {
  display: block;
  font-size: 13px;
  opacity: 0.9;
  margin-bottom: 8px;
}

.stat-value {
  display: block;
  font-size: 24px;
  font-weight: 700;
}

.stat-divider {
  width: 1px;
  background: rgba(255, 255, 255, 0.3);
}

/* 热门文章列表 */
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

.hot-views {
  font-size: 12px;
  color: #999;
}

/* 网站信息 */
.site-info {
  color: #666;
  font-size: 14px;
  line-height: 1.8;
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

/* 响应式 */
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
  
  .search-box {
    width: 150px;
  }
  
  .page-header {
    padding: 20px;
  }
  
  .page-title {
    font-size: 24px;
  }
  
  .article-card {
    padding: 16px;
  }
  
  .article-title {
    font-size: 18px;
  }
  
  .article-meta {
    flex-wrap: wrap;
    gap: 10px;
  }
}
</style>
