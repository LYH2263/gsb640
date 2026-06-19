<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-header">
        <h1>高效教学管理平台</h1>
        <p>智慧教育，高效管理</p>
      </div>
      
      <el-tabs v-model="activeRole" class="role-tabs">
        <el-tab-pane label="学生登录" name="student">
          <el-icon class="role-icon"><User /></el-icon>
        </el-tab-pane>
        <el-tab-pane label="教师登录" name="teacher">
          <el-icon class="role-icon"><UserFilled /></el-icon>
        </el-tab-pane>
        <el-tab-pane label="管理员登录" name="admin">
          <el-icon class="role-icon"><Setting /></el-icon>
        </el-tab-pane>
      </el-tabs>
      
      <el-form ref="formRef" :model="loginForm" :rules="rules" class="login-form">
        <el-form-item prop="username">
          <el-input 
            v-model="loginForm.username" 
            placeholder="请输入用户名"
            prefix-icon="User"
            size="large"
          />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input 
            v-model="loginForm.password" 
            type="password" 
            placeholder="请输入密码"
            prefix-icon="Lock"
            size="large"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        
        <div class="login-options">
          <el-checkbox v-model="rememberMe">记住密码</el-checkbox>
          <el-link type="primary" :underline="false">忘记密码?</el-link>
        </div>
        
        <el-form-item>
          <el-button 
            type="primary" 
            size="large" 
            :loading="loading"
            @click="handleLogin"
            class="login-btn"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>
      
      <div class="login-footer">
        <p>测试账号：student / teacher / admin</p>
        <p>密码：123456</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../../store/user'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const activeRole = ref('student')
const rememberMe = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ]
}

// 监听角色切换时清空表单
watch(activeRole, () => {
  loginForm.username = ''
  loginForm.password = ''
  formRef.value?.clearValidate()
  loadRememberedCredentials()
})

// 加载记住的密码
function loadRememberedCredentials() {
  const saved = localStorage.getItem(`remember_${activeRole.value}`)
  if (saved) {
    const { username, password } = JSON.parse(saved)
    loginForm.username = username
    loginForm.password = password
    rememberMe.value = true
  }
}

// 保存密码
function saveCredentials() {
  if (rememberMe.value) {
    localStorage.setItem(`remember_${activeRole.value}`, JSON.stringify({
      username: loginForm.username,
      password: loginForm.password
    }))
  } else {
    localStorage.removeItem(`remember_${activeRole.value}`)
  }
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    const data = await userStore.login({
      username: loginForm.username,
      password: loginForm.password,
      roleCode: activeRole.value
    })
    
    saveCredentials()
    ElMessage.success('登录成功')
    
    // 根据角色跳转
    if (data.roleCode === 'student') {
      router.push('/student/home')
    } else if (data.roleCode === 'teacher') {
      router.push('/teacher/home')
    } else if (data.roleCode === 'admin') {
      router.push('/admin/home')
    }
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadRememberedCredentials()
})
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.login-card {
  width: 100%;
  max-width: 420px;
  background: white;
  border-radius: 16px;
  padding: 40px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-header h1 {
  font-size: 28px;
  color: #333;
  margin-bottom: 8px;
}

.login-header p {
  color: #999;
  font-size: 14px;
}

.role-tabs {
  margin-bottom: 20px;
}

:deep(.el-tabs__item) {
  font-size: 15px;
}

.role-icon {
  font-size: 20px;
  margin-right: 5px;
}

.login-form {
  margin-top: 20px;
}

.login-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.login-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
}

.login-footer {
  text-align: center;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.login-footer p {
  color: #999;
  font-size: 12px;
  margin: 5px 0;
}
</style>
