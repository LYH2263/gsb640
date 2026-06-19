<template>
  <div class="home">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: #409eff;">
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.questionCount || 0 }}</div>
            <div class="stat-label">题目总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: #67c23a;">
            <el-icon><Calendar /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.examCount || 0 }}</div>
            <div class="stat-label">考试总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: #e6a23c;">
            <el-icon><Check /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.publishedExamCount || 0 }}</div>
            <div class="stat-label">已发布考试</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>快捷操作</span>
          </template>
          <div class="quick-links">
            <el-button type="primary" size="large" @click="$router.push('/teacher/questions')">
              <el-icon><Document /></el-icon> 管理题库
            </el-button>
            <el-button type="success" size="large" @click="$router.push('/teacher/exams')">
              <el-icon><Calendar /></el-icon> 管理考试
            </el-button>
            <el-button type="warning" size="large" @click="$router.push('/teacher/resources')">
              <el-icon><Folder /></el-icon> 资源管理
            </el-button>
            <el-button type="info" size="large" @click="$router.push('/teacher/discussions')">
              <el-icon><ChatDotRound /></el-icon> 互动答疑
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getTeacherOverview } from '../../api/statistics'

const stats = ref({})

async function loadStats() {
  try {
    const res = await getTeacherOverview()
    stats.value = res.data
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

onMounted(() => {
  loadStats()
})
</script>

<style scoped>
.stat-card {
  display: flex;
  align-items: center;
  padding: 10px;
}

.stat-card :deep(.el-card__body) {
  display: flex;
  align-items: center;
  width: 100%;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
}

.stat-icon .el-icon {
  font-size: 30px;
  color: white;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #999;
  margin-top: 5px;
}

.quick-links {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}

.quick-links .el-button {
  height: 60px;
  min-width: 150px;
}
</style>
