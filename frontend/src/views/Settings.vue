<template>
  <div class="settings">
    <header class="top-header">
      <div class="header-inner">
        <div class="logo" @click="$router.push('/')">
          <h1>XLog</h1>
        </div>
        <router-link to="/" class="btn-back">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M19 12H5"/>
            <path d="M12 19l-7-7 7-7"/>
          </svg>
          返回首页
        </router-link>
      </div>
    </header>

    <div class="main-container">
      <div class="settings-card">
        <h2 class="settings-title">账号设置</h2>

        <el-form :model="form" label-width="100px" label-position="right">
          <el-form-item label="用户名">
            <el-input v-model="form.username" disabled />
          </el-form-item>

          <el-form-item label="昵称">
            <el-input v-model="form.nickname" placeholder="请输入昵称" />
          </el-form-item>

          <el-form-item label="邮箱">
            <el-input v-model="form.email" placeholder="请输入邮箱" />
          </el-form-item>

          <el-form-item label="头像">
            <el-input v-model="form.avatar" placeholder="请输入头像URL（可选）" />
          </el-form-item>

          <el-divider />

          <el-form-item label="当前密码">
            <el-input v-model="passwordForm.oldPassword" type="password" placeholder="修改密码时填写" />
          </el-form-item>

          <el-form-item label="新密码">
            <el-input v-model="passwordForm.newPassword" type="password" placeholder="至少6位密码" />
          </el-form-item>

          <el-form-item label="确认密码">
            <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="再次输入新密码" />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="handleSave" :loading="loading">保存修改</el-button>
            <el-button @click="$router.push('/')">取消</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getUserInfo, updateUserInfo, changePassword } from '@/api/user'

const router = useRouter()
const loading = ref(false)

const form = ref({
  username: '',
  nickname: '',
  email: '',
  avatar: ''
})

const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 加载用户信息
const loadUserInfo = async () => {
  try {
    const res = await getUserInfo()
    if (res.data) {
      form.value = {
        username: res.data.username || '',
        nickname: res.data.nickname || '',
        email: res.data.email || '',
        avatar: res.data.avatar || ''
      }
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
  }
}

// 保存修改
const handleSave = async () => {
  // 如果填写了密码，需要验证
  if (passwordForm.value.newPassword || passwordForm.value.confirmPassword) {
    if (!passwordForm.value.oldPassword) {
      ElMessage.warning('请输入当前密码')
      return
    }
    if (passwordForm.value.newPassword.length < 6) {
      ElMessage.warning('新密码至少6位')
      return
    }
    if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
      ElMessage.warning('两次输入的密码不一致')
      return
    }
  }

  loading.value = true
  try {
    // 更新基本信息
    const updateData = {
      nickname: form.value.nickname,
      email: form.value.email,
      avatar: form.value.avatar
    }
    await updateUserInfo(updateData)

    // 如果修改了密码
    if (passwordForm.value.newPassword) {
      await changePassword({
        oldPassword: passwordForm.value.oldPassword,
        newPassword: passwordForm.value.newPassword
      })
    }

    ElMessage.success('保存成功')
    
    // 更新 localStorage 中的用户信息
    const user = JSON.parse(localStorage.getItem('user') || '{}')
    user.nickname = form.value.nickname
    user.email = form.value.email
    user.avatar = form.value.avatar
    localStorage.setItem('user', JSON.stringify(user))
    
    router.push('/')
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.settings {
  min-height: 100vh;
  background: #f5f5f5;
}

.top-header {
  background: #fff;
  border-bottom: 1px solid #e8e8e8;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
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
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.btn-back {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #666;
  text-decoration: none;
  font-size: 14px;
  padding: 8px 16px;
  border-radius: 4px;
  transition: all 0.3s;
}

.btn-back:hover {
  color: #667eea;
  background: rgba(102, 126, 234, 0.08);
}

.main-container {
  max-width: 800px;
  margin: 40px auto;
  padding: 0 20px;
}

.settings-card {
  background: #fff;
  border-radius: 8px;
  padding: 40px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.settings-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0 0 30px 0;
  padding-bottom: 20px;
  border-bottom: 2px solid #667eea;
}

/* 响应式 */
@media (max-width: 768px) {
  .settings-card {
    padding: 20px;
  }
  
  .settings-title {
    font-size: 20px;
  }
}
</style>
