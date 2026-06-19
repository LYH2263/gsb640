<template>
  <div class="forbidden-container">
    <div class="forbidden-content">
      <el-icon class="forbidden-icon"><Warning /></el-icon>
      <h1>403</h1>
      <p>抱歉，您没有权限访问此页面</p>
      <el-button type="primary" @click="goBack">返回首页</el-button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

function goBack() {
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
  if (userInfo.roleCode === 'student') {
    router.push('/student/home')
  } else if (userInfo.roleCode === 'teacher') {
    router.push('/teacher/home')
  } else if (userInfo.roleCode === 'admin') {
    router.push('/admin/home')
  } else {
    router.push('/login')
  }
}
</script>

<style scoped>
.forbidden-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
}

.forbidden-content {
  text-align: center;
}

.forbidden-icon {
  font-size: 80px;
  color: #f56c6c;
  margin-bottom: 20px;
}

h1 {
  font-size: 72px;
  color: #333;
  margin: 0 0 10px 0;
}

p {
  font-size: 18px;
  color: #666;
  margin-bottom: 30px;
}
</style>
