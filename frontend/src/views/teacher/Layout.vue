<template>
  <div class="layout">
    <el-container class="layout-container">
      <el-aside width="220px" class="layout-aside">
        <div class="logo">
          <h2>教学平台</h2>
          <p>教师端</p>
        </div>
        <el-menu
          class="side-menu"
          :default-active="activeMenu"
          router
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
        >
          <el-menu-item index="/teacher/home">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="/teacher/questions">
            <el-icon><Document /></el-icon>
            <span>题库管理</span>
          </el-menu-item>
          <el-menu-item index="/teacher/exams">
            <el-icon><Calendar /></el-icon>
            <span>考试管理</span>
          </el-menu-item>
          <el-menu-item index="/teacher/discussions">
            <el-icon><ChatDotRound /></el-icon>
            <span>互动答疑</span>
          </el-menu-item>
          <el-menu-item index="/teacher/resources">
            <el-icon><Folder /></el-icon>
            <span>资源管理</span>
          </el-menu-item>
          <el-menu-item index="/teacher/profile">
            <el-icon><User /></el-icon>
            <span>个人中心</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      
      <el-container class="layout-main-container">
        <el-header class="layout-header">
          <div class="header-content">
            <span class="welcome">欢迎您，{{ userStore.realName || userStore.username }}</span>
            <el-dropdown @command="handleCommand">
              <span class="user-dropdown">
                <el-avatar :size="32">{{ (userStore.realName || userStore.username).charAt(0) }}</el-avatar>
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>
        
        <el-main class="layout-main">
          <div class="page-wrapper">
            <router-view />
          </div>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../../store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

function handleCommand(command) {
  if (command === 'profile') {
    router.push('/teacher/profile')
  } else if (command === 'logout') {
    userStore.logout()
  }
}
</script>

<style scoped src="../../styles/dashboard-layout.css"></style>
