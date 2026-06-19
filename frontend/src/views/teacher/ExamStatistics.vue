<template>
  <div class="exam-statistics">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>考试统计 - {{ exam.name }}</span>
          <el-button @click="$router.back()">返回</el-button>
        </div>
      </template>
      
      <el-descriptions :column="4" border style="margin-bottom: 20px;">
        <el-descriptions-item label="总分">{{ exam.totalScore }}</el-descriptions-item>
        <el-descriptions-item label="及格分">{{ exam.passScore }}</el-descriptions-item>
        <el-descriptions-item label="参考人数">{{ statistics.length }}</el-descriptions-item>
        <el-descriptions-item label="平均分">{{ avgScore.toFixed(1) }}</el-descriptions-item>
      </el-descriptions>
      
      <el-table :data="statistics">
        <el-table-column prop="studentId" label="学生ID" width="100" />
        <el-table-column prop="studentName" label="学生姓名" />
        <el-table-column prop="score" label="得分" width="100">
          <template #default="{ row }">
            <span :style="{ color: row.score >= exam.passScore ? '#67c23a' : '#f56c6c', fontWeight: 'bold' }">
              {{ row.score }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="是否及格" width="100">
          <template #default="{ row }">
            <el-tag :type="row.score >= exam.passScore ? 'success' : 'danger'">
              {{ row.score >= exam.passScore ? '及格' : '不及格' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="submitTime" label="提交时间">
          <template #default="{ row }">
            {{ formatTime(row.submitTime) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getExam, getExamStatistics } from '../../api/exam'

const route = useRoute()

const exam = ref({})
const statistics = ref([])

const avgScore = computed(() => {
  if (statistics.value.length === 0) return 0
  const sum = statistics.value.reduce((acc, item) => acc + item.score, 0)
  return sum / statistics.value.length
})

async function loadExam() {
  try {
    const res = await getExam(route.params.id)
    exam.value = res.data
  } catch (error) {
    console.error('加载考试信息失败:', error)
  }
}

async function loadStatistics() {
  try {
    const res = await getExamStatistics(route.params.id)
    statistics.value = res.data
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

function formatTime(time) {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

onMounted(() => {
  loadExam()
  loadStatistics()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
