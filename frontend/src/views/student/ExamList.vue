<template>
  <div class="exam-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>可参加的考试</span>
          <el-select v-model="subjectId" placeholder="选择科目" clearable @change="loadData">
            <el-option v-for="s in subjects" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </div>
      </template>
      
      <div class="exam-grid">
        <el-card v-for="exam in exams" :key="exam.id" class="exam-card" shadow="hover">
          <div class="exam-name">{{ exam.name }}</div>
          <div class="exam-info">
            <p><el-icon><Clock /></el-icon> 时长：{{ exam.duration }}分钟</p>
            <p><el-icon><Document /></el-icon> 总分：{{ exam.totalScore }}分</p>
            <p><el-icon><Calendar /></el-icon> 开始：{{ formatTime(exam.startTime) }}</p>
            <p><el-icon><Calendar /></el-icon> 结束：{{ formatTime(exam.endTime) }}</p>
          </div>
          <el-button type="primary" @click="handleStart(exam)" style="width: 100%;">
            开始考试
          </el-button>
        </el-card>
      </div>
      
      <el-empty v-if="exams.length === 0" description="暂无可参加的考试" />
      
      <el-pagination
        v-if="total > 0"
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        layout="prev, pager, next"
        @current-change="loadData"
        style="margin-top: 20px; justify-content: center;"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getStudentExamList, startExam } from '../../api/exam'
import { getSubjectList } from '../../api/system'

const router = useRouter()

const subjects = ref([])
const exams = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const subjectId = ref(null)

async function loadSubjects() {
  try {
    const res = await getSubjectList()
    subjects.value = res.data
  } catch (error) {
    console.error('加载科目失败:', error)
  }
}

async function loadData() {
  try {
    const res = await getStudentExamList({
      page: page.value,
      size: size.value,
      subjectId: subjectId.value
    })
    exams.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('加载考试列表失败:', error)
  }
}

async function handleStart(exam) {
  try {
    await ElMessageBox.confirm(
      `确定要开始考试"${exam.name}"吗？考试时长${exam.duration}分钟，一旦开始不可中途退出。`,
      '开始考试',
      { type: 'warning' }
    )
    
    const res = await startExam(exam.id)
    ElMessage.success('考试已开始')
    router.push(`/student/exam/${exam.id}/${res.data.id}`)
  } catch (error) {
    if (error !== 'cancel') {
      console.error('开始考试失败:', error)
    }
  }
}

function formatTime(time) {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

onMounted(() => {
  loadSubjects()
  loadData()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.exam-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.exam-card {
  padding: 10px;
}

.exam-name {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 15px;
}

.exam-info {
  margin-bottom: 15px;
}

.exam-info p {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 8px 0;
  color: #666;
  font-size: 14px;
}
</style>
