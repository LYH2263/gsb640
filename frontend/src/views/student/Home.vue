<template>
  <div class="home">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: #409eff;">
            <el-icon><Calendar /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.examCount || 0 }}</div>
            <div class="stat-label">已完成考试</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: #67c23a;">
            <el-icon><Check /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ practiceStats.correctCount || 0 }}</div>
            <div class="stat-label">练习正确数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: #f56c6c;">
            <el-icon><Close /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ practiceStats.wrongCount || 0 }}</div>
            <div class="stat-label">错题数量</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>练习统计</span>
          </template>
          <div class="practice-stats">
            <div class="stat-item">
              <span class="label">总练习次数</span>
              <span class="value">{{ practiceStats.totalCount || 0 }}</span>
            </div>
            <div class="stat-item">
              <span class="label">正确率</span>
              <span class="value">{{ (practiceStats.accuracy || 0).toFixed(1) }}%</span>
            </div>
            <el-progress 
              :percentage="practiceStats.accuracy || 0" 
              :color="getProgressColor(practiceStats.accuracy)"
              :stroke-width="20"
              style="margin-top: 20px;"
            />
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>快捷入口</span>
          </template>
          <div class="quick-links">
            <el-button type="primary" size="large" @click="$router.push('/student/practice')">
              <el-icon><Edit /></el-icon> 开始练习
            </el-button>
            <el-button type="success" size="large" @click="$router.push('/student/exams')">
              <el-icon><Calendar /></el-icon> 参加考试
            </el-button>
            <el-button type="warning" size="large" @click="$router.push('/student/wrong-questions')">
              <el-icon><Document /></el-icon> 错题本
            </el-button>
            <el-button type="info" size="large" @click="$router.push('/student/discussions')">
              <el-icon><ChatDotRound /></el-icon> 互动讨论
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getStudentOverview } from '../../api/statistics'
import { getPracticeStatistics } from '../../api/practice'

const stats = ref({})
const practiceStats = ref({})

async function loadStats() {
  try {
    const res = await getStudentOverview()
    stats.value = res.data
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

async function loadPracticeStats() {
  try {
    const res = await getPracticeStatistics()
    practiceStats.value = res.data
  } catch (error) {
    console.error('加载练习统计失败:', error)
  }
}

function getProgressColor(percentage) {
  if (percentage >= 80) return '#67c23a'
  if (percentage >= 60) return '#e6a23c'
  return '#f56c6c'
}

onMounted(() => {
  loadStats()
  loadPracticeStats()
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

.practice-stats .stat-item {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid #eee;
}

.practice-stats .stat-item:last-of-type {
  border-bottom: none;
}

.practice-stats .label {
  color: #666;
}

.practice-stats .value {
  font-weight: bold;
  color: #333;
}

.quick-links {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
}

.quick-links .el-button {
  height: 60px;
}
</style>
