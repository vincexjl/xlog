<template>
  <div class="about">
    <!-- 顶部导航栏 -->
    <header class="top-header">
      <div class="header-inner">
        <div class="logo" @click="$router.push('/')">
          <h1>XLog</h1>
        </div>
        
        <nav class="main-nav">
          <router-link to="/" class="nav-item">首页</router-link>
          <router-link to="/about" class="nav-item active">关于</router-link>
        </nav>

        <div class="header-right">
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
          </template>
        </div>
      </div>
    </header>

    <!-- 主内容区 -->
    <div class="main-container">
      <div class="about-card">
        <!-- 头部横幅 -->
        <div class="about-banner">
          <h1 class="banner-title">关于 XLog</h1>
          <p class="banner-subtitle">一个专注于技术分享的博客平台</p>
        </div>

        <!-- 平台介绍 -->
        <div class="about-section">
          <h2 class="section-title">平台介绍</h2>
          <div class="section-content">
            <p>XLog 是一个现代化的技术博客平台，致力于为开发者和写作者提供一个简洁、高效的内容创作与分享空间。</p>
            <p>我们相信优秀的技术内容值得被更好地记录和传播，因此打造了这款集发布、管理、互动于一体的博客系统。</p>
          </div>
        </div>

        <!-- 核心功能 -->
        <div class="about-section">
          <h2 class="section-title">核心功能</h2>
          <div class="feature-grid">
            <div class="feature-item">
              <div class="feature-icon">
                <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M12 20h9"/>
                  <path d="M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4L16.5 3.5z"/>
                </svg>
              </div>
              <h3>Markdown 编辑</h3>
              <p>支持 Markdown 语法，让写作更加流畅高效</p>
            </div>
            <div class="feature-item">
              <div class="feature-icon">
                <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="11" cy="11" r="8"/>
                  <path d="m21 21-4.35-4.35"/>
                </svg>
              </div>
              <h3>智能搜索</h3>
              <p>快速检索文章，找到你需要的技术内容</p>
            </div>
            <div class="feature-item">
              <div class="feature-icon">
                <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
                </svg>
              </div>
              <h3>评论互动</h3>
              <p>支持评论与回复，促进技术交流与讨论</p>
            </div>
            <div class="feature-item">
              <div class="feature-icon">
                <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/>
                  <path d="M13.73 21a2 2 0 0 1-3.46 0"/>
                </svg>
              </div>
              <h3>分类标签</h3>
              <p>多维度内容组织，方便管理和查找</p>
            </div>
          </div>
        </div>

        <!-- 技术栈 -->
        <div class="about-section">
          <h2 class="section-title">技术架构</h2>
          <div class="tech-stack">
            <div class="tech-category">
              <h3>后端技术</h3>
              <div class="tech-tags">
                <span class="tech-tag">Spring Boot 2.7.6</span>
                <span class="tech-tag">MyBatis</span>
                <span class="tech-tag">MySQL 8</span>
                <span class="tech-tag">Redis</span>
                <span class="tech-tag">JWT 认证</span>
              </div>
            </div>
            <div class="tech-category">
              <h3>前端技术</h3>
              <div class="tech-tags">
                <span class="tech-tag">Vue 3</span>
                <span class="tech-tag">Vite 5</span>
                <span class="tech-tag">Element Plus</span>
                <span class="tech-tag">Vue Router</span>
                <span class="tech-tag">Pinia</span>
                <span class="tech-tag">Axios</span>
              </div>
            </div>
            <div class="tech-category">
              <h3>其他技术</h3>
              <div class="tech-tags">
                <span class="tech-tag">Log4j2</span>
                <span class="tech-tag">Nginx</span>
                <span class="tech-tag">Markdown-it</span>
                <span class="tech-tag">Highlight.js</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 联系我们 -->
        <div class="about-section">
          <h2 class="section-title">联系我们</h2>
          <div class="section-content">
            <p>如果您有任何问题、建议或合作意向，欢迎通过以下方式联系我们：</p>
            <div class="contact-info">
              <div class="contact-item">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"/>
                  <polyline points="22,6 12,13 2,6"/>
                </svg>
                <span>Email: admin@xlog.com</span>
              </div>
              <div class="contact-item">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/>
                  <circle cx="12" cy="10" r="3"/>
                </svg>
                <span>GitHub: github.com/xlog</span>
              </div>
            </div>
          </div>
        </div>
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
import { computed } from 'vue'

const isLoggedIn = computed(() => !!localStorage.getItem('token'))
</script>

<style scoped>
.about {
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

/* 主内容区 */
.main-container {
  max-width: 1000px;
  margin: 40px auto;
  padding: 0 20px;
}

.about-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

/* 头部横幅 */
.about-banner {
  background: linear-gradient(135deg, #4db6ac 0%, #26a69a 100%);
  padding: 60px 40px;
  text-align: center;
  color: #fff;
}

.banner-title {
  font-size: 42px;
  font-weight: 700;
  margin: 0 0 16px 0;
}

.banner-subtitle {
  font-size: 18px;
  opacity: 0.9;
  margin: 0;
}

/* 内容区块 */
.about-section {
  padding: 40px;
  border-bottom: 1px solid #f0f0f0;
}

.about-section:last-child {
  border-bottom: none;
}

.section-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0 0 24px 0;
  padding-bottom: 12px;
  border-bottom: 2px solid #4db6ac;
  display: inline-block;
}

.section-content p {
  font-size: 16px;
  line-height: 1.8;
  color: #666;
  margin: 12px 0;
}

/* 功能网格 */
.feature-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 24px;
}

.feature-item {
  padding: 24px;
  background: #f9f9f9;
  border-radius: 8px;
  transition: all 0.3s;
}

.feature-item:hover {
  background: #fff;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transform: translateY(-2px);
}

.feature-icon {
  width: 56px;
  height: 56px;
  background: linear-gradient(135deg, #4db6ac 0%, #26a69a 100%);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  margin-bottom: 16px;
}

.feature-item h3 {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px 0;
}

.feature-item p {
  font-size: 14px;
  color: #666;
  margin: 0;
  line-height: 1.6;
}

/* 技术栈 */
.tech-stack {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.tech-category h3 {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 12px 0;
}

.tech-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tech-tag {
  padding: 6px 16px;
  background: #f5f5f5;
  color: #666;
  border-radius: 20px;
  font-size: 14px;
  transition: all 0.3s;
}

.tech-tag:hover {
  background: linear-gradient(135deg, #4db6ac 0%, #26a69a 100%);
  color: #fff;
}

/* 联系信息 */
.contact-info {
  margin-top: 20px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 12px;
  color: #666;
  font-size: 15px;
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
@media (max-width: 768px) {
  .header-inner {
    padding: 0 15px;
  }
  
  .main-nav {
    display: none;
  }
  
  .about-banner {
    padding: 40px 20px;
  }
  
  .banner-title {
    font-size: 32px;
  }
  
  .about-section {
    padding: 24px;
  }
  
  .feature-grid {
    grid-template-columns: 1fr;
  }
  
  .section-title {
    font-size: 20px;
  }
}
</style>
