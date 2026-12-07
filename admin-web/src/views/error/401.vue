<template>
  <div class="error-page">
    <div class="error-content">
      <h1 class="error-code">401</h1>
      <p class="error-title">未授权访问</p>
      <p class="error-desc">抱歉，您没有权限访问该页面</p>
      <el-button type="primary" @click="goHome">返回首页</el-button>
      <el-button @click="goLogin">重新登录</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const goHome = () => {
  router.push('/')
}

const goLogin = () => {
  authStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.error-page {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #f5f7fa;
}

.error-content {
  text-align: center;
  padding: 40px;
}

.error-code {
  font-size: 120px;
  font-weight: bold;
  color: #e6a23c;
  margin: 0;
  line-height: 1;
}

.error-title {
  font-size: 24px;
  color: #303133;
  margin: 20px 0 10px;
}

.error-desc {
  font-size: 14px;
  color: #909399;
  margin-bottom: 30px;
}

.el-button {
  margin: 0 10px;
}
</style>
