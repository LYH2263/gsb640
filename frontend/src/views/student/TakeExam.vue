<template>
  <div class="take-exam">
    <el-card class="exam-header-card">
      <div class="exam-header">
        <div class="exam-title">{{ exam.name }}</div>
        <div class="exam-timer" :class="{ warning: remainingTime < 300 }">
          <el-icon><Clock /></el-icon>
          剩余时间：{{ formatRemainingTime }}
        </div>
      </div>
    </el-card>
    
    <div class="exam-content">
      <div class="question-list">
        <el-card v-for="(q, index) in questions" :key="q.id" class="question-card">
          <div class="question-number">第 {{ index + 1 }} 题 ({{ q.score }}分)</div>
          <div class="question-type">
            <el-tag size="small" :type="getTypeTag(q.type)">{{ getTypeName(q.type) }}</el-tag>
          </div>
          <div class="question-content">{{ q.content }}</div>
          
          <div v-if="q.type === 1" class="options">
            <el-radio-group v-model="answers[q.id]">
              <el-radio v-for="(opt, idx) in parseOptions(q.options)" :key="idx" :value="String.fromCharCode(65 + idx)" class="option-item">
                {{ String.fromCharCode(65 + idx) }}. {{ opt }}
              </el-radio>
            </el-radio-group>
          </div>
          
          <div v-else-if="q.type === 2" class="options">
            <el-checkbox-group v-model="multiAnswers[q.id]">
              <el-checkbox v-for="(opt, idx) in parseOptions(q.options)" :key="idx" :value="String.fromCharCode(65 + idx)" class="option-item">
                {{ String.fromCharCode(65 + idx) }}. {{ opt }}
              </el-checkbox>
            </el-checkbox-group>
          </div>
          
          <div v-else-if="q.type === 3" class="options">
            <el-radio-group v-model="answers[q.id]">
              <el-radio value="T" class="option-item">正确</el-radio>
              <el-radio value="F" class="option-item">错误</el-radio>
            </el-radio-group>
          </div>
          
          <div v-else class="options">
            <el-input v-model="answers[q.id]" type="textarea" :rows="2" placeholder="请输入答案" />
          </div>
        </el-card>
      </div>
      
      <div class="answer-sheet">
        <el-card>
          <template #header>
            <span>答题卡</span>
          </template>
          <div class="sheet-grid">
            <div
              v-for="(q, index) in questions"
              :key="q.id"
              class="sheet-item"
              :class="{ answered: isAnswered(q) }"
              @click="scrollToQuestion(index)"
            >
              {{ index + 1 }}
            </div>
          </div>
          <div class="sheet-legend">
            <span><span class="dot answered"></span>已答</span>
            <span><span class="dot"></span>未答</span>
          </div>
          <el-button type="primary" size="large" @click="handleSubmit" :loading="submitting" style="width: 100%; margin-top: 20px;">
            提交试卷
          </el-button>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getExamDetail, submitExam } from '../../api/exam'

const route = useRoute()
const router = useRouter()

const exam = ref({})
const record = ref({})
const questions = ref([])
const answers = reactive({})
const multiAnswers = reactive({})
const remainingTime = ref(0)
const submitting = ref(false)
let timer = null

const formatRemainingTime = computed(() => {
  const minutes = Math.floor(remainingTime.value / 60)
  const seconds = remainingTime.value % 60
  return `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`
})

async function loadExamDetail() {
  try {
    const res = await getExamDetail(route.params.examId, route.params.recordId)
    exam.value = res.data.exam
    record.value = res.data.record
    questions.value = res.data.questions
    
    // 初始化答案
    questions.value.forEach(q => {
      if (q.type === 2) {
        multiAnswers[q.id] = []
      } else {
        answers[q.id] = ''
      }
    })
    
    // 计算剩余时间
    const startTime = new Date(record.value.startTime).getTime()
    const duration = exam.value.duration * 60 * 1000
    const elapsed = Date.now() - startTime
    remainingTime.value = Math.max(0, Math.floor((duration - elapsed) / 1000))
    
    startTimer()
  } catch (error) {
    console.error('加载考试详情失败:', error)
    ElMessage.error('加载考试失败')
  }
}

function startTimer() {
  timer = setInterval(() => {
    if (remainingTime.value > 0) {
      remainingTime.value--
    } else {
      clearInterval(timer)
      handleSubmit(true)
    }
  }, 1000)
}

async function handleSubmit(auto = false) {
  if (!auto) {
    try {
      await ElMessageBox.confirm('确定要提交试卷吗？提交后不可修改。', '提交确认', {
        type: 'warning'
      })
    } catch {
      return
    }
  }
  
  const answerList = questions.value.map(q => ({
    questionId: q.id,
    answer: q.type === 2 ? (multiAnswers[q.id] || []).sort().join('') : (answers[q.id] || '')
  }))
  
  submitting.value = true
  try {
    const res = await submitExam({
      examId: route.params.examId,
      recordId: route.params.recordId,
      answers: answerList
    })
    
    clearInterval(timer)
    ElMessage.success('提交成功')
    router.replace(`/student/exam-result/${res.data.id}`)
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitting.value = false
  }
}

function parseOptions(options) {
  if (!options) return []
  try {
    return JSON.parse(options)
  } catch {
    return []
  }
}

function isAnswered(q) {
  if (q.type === 2) {
    return multiAnswers[q.id] && multiAnswers[q.id].length > 0
  }
  return !!answers[q.id]
}

function scrollToQuestion(index) {
  const cards = document.querySelectorAll('.question-card')
  if (cards[index]) {
    cards[index].scrollIntoView({ behavior: 'smooth', block: 'center' })
  }
}

function getTypeName(type) {
  const map = { 1: '单选', 2: '多选', 3: '判断', 4: '填空' }
  return map[type] || '未知'
}

function getTypeTag(type) {
  const map = { 1: 'primary', 2: 'success', 3: 'warning', 4: 'info' }
  return map[type] || 'info'
}

onMounted(() => {
  loadExamDetail()
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})
</script>

<style scoped>
.take-exam {
  max-width: 1200px;
  margin: 0 auto;
}

.exam-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.exam-title {
  font-size: 20px;
  font-weight: bold;
}

.exam-timer {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  color: #409eff;
  font-weight: bold;
}

.exam-timer.warning {
  color: #f56c6c;
  animation: blink 1s infinite;
}

@keyframes blink {
  50% { opacity: 0.5; }
}

.exam-content {
  display: flex;
  gap: 20px;
  margin-top: 20px;
}

.question-list {
  flex: 1;
}

.question-card {
  margin-bottom: 20px;
}

.question-number {
  font-weight: bold;
  color: #333;
  margin-bottom: 10px;
}

.question-type {
  margin-bottom: 10px;
}

.question-content {
  font-size: 16px;
  line-height: 1.8;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 15px;
}

.option-item {
  display: block;
  margin: 8px 0;
  padding: 8px;
  border: 1px solid #eee;
  border-radius: 4px;
}

.answer-sheet {
  width: 200px;
  position: sticky;
  top: 20px;
  align-self: flex-start;
}

.sheet-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 8px;
}

.sheet-item {
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
}

.sheet-item.answered {
  background: #67c23a;
  color: white;
  border-color: #67c23a;
}

.sheet-legend {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 15px;
  font-size: 12px;
  color: #666;
}

.dot {
  display: inline-block;
  width: 12px;
  height: 12px;
  border-radius: 2px;
  border: 1px solid #ddd;
  margin-right: 5px;
  vertical-align: middle;
}

.dot.answered {
  background: #67c23a;
  border-color: #67c23a;
}
</style>
