<template>
  <div class="article-detail">
    <!-- 导航栏 -->
    <el-menu mode="horizontal" class="navbar">
      <div class="logo" @click="$router.push('/')">XLog</div>
      <el-button @click="$router.back()">返回</el-button>
    </el-menu>

    <div class="container">
      <el-card v-if="article" class="article-card">
        <h1 class="title">{{ article.title }}</h1>
        <div class="meta">
          <span><el-icon><User /></el-icon> {{ article.authorName }}</span>
          <span><el-icon><View /></el-icon> {{ article.viewCount }}</span>
          <span><el-icon><ChatDotRound /></el-icon> {{ article.commentCount }}</span>
          <span><el-icon><Clock /></el-icon> {{ formatDate(article.publishTime) }}</span>
        </div>

        <!-- Markdown内容 -->
        <div class="content" v-html="renderedContent"></div>

        <!-- 操作按钮 -->
        <div class="actions">
          <el-button :type="isLiked ? 'danger' : 'default'" @click="handleLike">
            <el-icon><Star /></el-icon> {{ isLiked ? '已点赞' : '点赞' }} ({{ article.likeCount }})
          </el-button>
          <el-button v-if="canEdit" @click="editArticle">编辑</el-button>
        </div>
      </el-card>

      <!-- 评论区 -->
      <el-card class="comment-section" v-if="article">
        <h3>评论 ({{ comments.length }})</h3>
        
        <!-- 发表评论 -->
        <div v-if="isLoggedIn" class="comment-input">
          <el-input
            v-model="commentContent"
            type="textarea"
            :rows="3"
            placeholder="写下你的评论..."
          />
          <el-button type="primary" @click="submitComment" style="margin-top: 10px">
            发表评论
          </el-button>
        </div>
        <el-alert v-else title="请先登录后再评论" type="warning" :closable="false" />

        <!-- 评论列表 -->
        <div class="comment-list">
          <div v-for="comment in comments" :key="comment.id" class="comment-item">
            <div class="comment-header">
              <el-avatar :size="40" :src="comment.userAvatar" />
              <div class="comment-info">
                <div class="user-name">{{ comment.userName }}</div>
                <div class="comment-time">{{ formatDate(comment.createTime) }}</div>
              </div>
            </div>
            <div class="comment-content">{{ comment.content }}</div>
            <div class="comment-actions">
              <el-button size="small" text @click="replyToComment(comment)">
                回复
              </el-button>
              <el-button size="small" text @click="likeComment(comment.id)">
                <el-icon><Star /></el-icon> {{ comment.likeCount }}
              </el-button>
            </div>

            <!-- 回复列表 -->
            <div v-if="comment.replies && comment.replies.length > 0" class="replies">
              <div v-for="reply in comment.replies" :key="reply.id" class="reply-item">
                <div class="reply-header">
                  <span class="reply-user">{{ reply.userName }}</span>
                  <span v-if="reply.replyUserName"> 回复 </span>
                  <span v-if="reply.replyUserName" class="reply-user">@{{ reply.replyUserName }}</span>
                </div>
                <div class="reply-content">{{ reply.content }}</div>
                <div class="reply-time">{{ formatDate(reply.createTime) }}</div>
              </div>
            </div>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import MarkdownIt from 'markdown-it'
import 'highlight.js/styles/github.css'
import { getArticleDetail, likeArticle, unlikeArticle } from '@/api/article'
import { getArticleComments, addComment } from '@/api/comment'

const route = useRoute()
const router = useRouter()
const md = new MarkdownIt({ highlight: true })

const article = ref(null)
const comments = ref([])
const commentContent = ref('')
const isLiked = ref(false)

const isLoggedIn = computed(() => !!localStorage.getItem('token'))
const user = computed(() => JSON.parse(localStorage.getItem('user') || '{}'))
const canEdit = computed(() => {
  return isLoggedIn.value && (article.value?.authorId === user.value.userId || user.value.role === 1)
})

const renderedContent = computed(() => {
  if (!article.value?.content) return ''
  return md.render(article.value.content)
})

// 加载文章详情
const loadArticle = async () => {
  try {
    const res = await getArticleDetail(route.params.id)
    article.value = res.data
  } catch (error) {
    console.error(error)
  }
}

// 加载评论
const loadComments = async () => {
  try {
    const res = await getArticleComments(route.params.id)
    comments.value = res.data
  } catch (error) {
    console.error(error)
  }
}

// 提交评论
const submitComment = async () => {
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }

  try {
    await addComment({
      articleId: route.params.id,
      content: commentContent.value
    })
    ElMessage.success('评论成功')
    commentContent.value = ''
    loadComments()
    loadArticle()
  } catch (error) {
    console.error(error)
  }
}

// 回复评论
const replyToComment = (comment) => {
  // TODO: 实现回复功能
  ElMessage.info('回复功能开发中')
}

// 点赞评论
const likeComment = (commentId) => {
  // TODO: 实现点赞功能
  ElMessage.info('点赞功能开发中')
}

// 点赞文章
const handleLike = async () => {
  try {
    if (isLiked.value) {
      await unlikeArticle(route.params.id)
      isLiked.value = false
      article.value.likeCount--
    } else {
      await likeArticle(route.params.id)
      isLiked.value = true
      article.value.likeCount++
    }
  } catch (error) {
    console.error(error)
  }
}

// 编辑文章
const editArticle = () => {
  router.push(`/article/edit/${article.value.id}`)
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

onMounted(() => {
  loadArticle()
  loadComments()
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
  max-width: 900px;
  margin: 20px auto;
  padding: 0 20px;
}

.article-card {
  margin-bottom: 20px;
}

.title {
  margin: 0 0 15px 0;
  color: #333;
  font-size: 32px;
}

.meta {
  display: flex;
  gap: 20px;
  color: #999;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #eee;
}

.meta span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.content {
  line-height: 1.8;
  color: #333;
}

.content :deep(h1), .content :deep(h2), .content :deep(h3) {
  margin: 20px 0 10px 0;
}

.content :deep(p) {
  margin: 10px 0;
}

.content :deep(code) {
  background: #f5f5f5;
  padding: 2px 6px;
  border-radius: 3px;
}

.content :deep(pre) {
  background: #f5f5f5;
  padding: 15px;
  border-radius: 5px;
  overflow-x: auto;
}

.actions {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #eee;
  display: flex;
  gap: 10px;
}

.comment-section h3 {
  margin: 0 0 20px 0;
}

.comment-input {
  margin-bottom: 30px;
}

.comment-item {
  padding: 20px 0;
  border-bottom: 1px solid #eee;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.comment-info {
  flex: 1;
}

.user-name {
  font-weight: bold;
  color: #333;
}

.comment-time {
  font-size: 12px;
  color: #999;
}

.comment-content {
  margin: 10px 0;
  line-height: 1.6;
  color: #333;
}

.comment-actions {
  display: flex;
  gap: 10px;
}

.replies {
  margin-top: 15px;
  margin-left: 50px;
  padding: 15px;
  background: #f9f9f9;
  border-radius: 5px;
}

.reply-item {
  padding: 10px 0;
  border-bottom: 1px solid #eee;
}

.reply-item:last-child {
  border-bottom: none;
}

.reply-header {
  margin-bottom: 5px;
  color: #666;
}

.reply-user {
  color: #667eea;
  font-weight: 500;
}

.reply-content {
  margin: 5px 0;
  color: #333;
}

.reply-time {
  font-size: 12px;
  color: #999;
}
</style>
