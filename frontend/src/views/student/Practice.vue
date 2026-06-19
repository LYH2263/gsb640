<template>
  <div class="practice">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>日常练习</span>
          <div class="filter-bar">
            <el-select v-model="filters.subjectId" placeholder="选择科目" clearable @change="getNewQuestion">
              <el-option v-for="s in subjects" :key="s.id" :label="s.name" :value="s.id" />
            </el-select>
            <el-select v-model="filters.difficulty" placeholder="选择难度" clearable @change="getNewQuestion" style="margin-left: 10px;">
              <el-option label="简单" :value="1" />
              <el-option label="中等" :value="2" />
              <el-option label="困难" :value="3" />
            </el-select>
          </div>
        </div>
      </template>
      
      <div v-if="question" class="question-area">
        <div class="question-header">
          <el-tag :type="getTypeTag(question.type)">{{ getTypeName(question.type) }}</el-tag>
          <el-tag :type="getDifficultyTag(question.difficulty)">{{ getDifficultyName(question.difficulty) }}</el-tag>
          <span class="score">{{ question.score }}分</span>
        </div>
        
        <div class="question-content">
          {{ question.content }}
        </div>
        
        <div v-if="question.type === 1" class="options">
          <el-radio-group v-model="answer" :disabled="submitted">
            <el-radio v-for="(opt, idx) in parsedOptions" :key="idx" :value="String.fromCharCode(65 + idx)" class="option-item">
              {{ String.fromCharCode(65 + idx) }}. {{ opt }}
            </el-radio>
          </el-radio-group>
        </div>
        
        <div v-else-if="question.type === 2" class="options">
          <el-checkbox-group v-model="multiAnswer" :disabled="submitted">
            <el-checkbox v-for="(opt, idx) in parsedOptions" :key="idx" :value="String.fromCharCode(65 + idx)" class="option-item">
              {{ String.fromCharCode(65 + idx) }}. {{ opt }}
            </el-checkbox>
          </el-checkbox-group>
        </div>
        
        <div v-else-if="question.type === 3" class="options">
          <el-radio-group v-model="answer" :disabled="submitted">
            <el-radio value="T" class="option-item">正确</el-radio>
            <el-radio value="F" class="option-item">错误</el-radio>
          </el-radio-group>
        </div>
        
        <div v-else class="options">
          <el-input v-model="answer" type="textarea" :rows="3" placeholder="请输入答案" :disabled="submitted" />
        </div>
        
        <div v-if="submitted" class="result-area">
          <el-alert v-if="result.removedFromWrong" type="success" :closable="false" class="wrong-removed-tip" show-icon>
            <template #title>
              <el-icon><CircleCheck /></el-icon>
              该题已从错题本移除
            </template>
          </el-alert>
          <el-alert :type="result.isCorrect ? 'success' : 'error'" :closable="false">
            <template #title>
              {{ result.isCorrect ? '回答正确！' : '回答错误！' }}
            </template>
            <p>正确答案：{{ result.correctAnswer }}</p>
            <p v-if="question.analysis">解析：{{ question.analysis }}</p>
          </el-alert>
        </div>
        
        <div class="action-buttons">
          <el-button v-if="!submitted" type="primary" @click="handleSubmit" :loading="submitting">
            提交答案
          </el-button>
          <el-button @click="getNewQuestion">
            {{ submitted ? '下一题' : '换一题' }}
          </el-button>
        </div>
      </div>
      
      <el-empty v-else description="暂无题目，请选择科目和难度" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { CircleCheck } from '@element-plus/icons-vue'
import { getRandomQuestion, submitAnswer } from '../../api/practice'
import { getSubjectList } from '../../api/system'

const subjects = ref([])
const question = ref(null)
const answer = ref('')
const multiAnswer = ref([])
const submitted = ref(false)
const submitting = ref(false)
const result = ref({})

const filters = reactive({
  subjectId: null,
  difficulty: null
})

const parsedOptions = computed(() => {
  if (!question.value?.options) return []
  try {
    return JSON.parse(question.value.options)
  } catch {
    return []
  }
})

async function loadSubjects() {
  try {
    const res = await getSubjectList()
    subjects.value = res.data
  } catch (error) {
    console.error('加载科目失败:', error)
  }
}

async function getNewQuestion() {
  submitted.value = false
  answer.value = ''
  multiAnswer.value = []
  result.value = {}
  
  try {
    const res = await getRandomQuestion({
      subjectId: filters.subjectId,
      difficulty: filters.difficulty
    })
    question.value = res.data
  } catch (error) {
    console.error('获取题目失败:', error)
  }
}

async function handleSubmit() {
  const finalAnswer = question.value.type === 2 
    ? multiAnswer.value.sort().join('') 
    : answer.value
    
  if (!finalAnswer) {
    ElMessage.warning('请先作答')
    return
  }
  
  submitting.value = true
  try {
    const res = await submitAnswer({
      questionId: question.value.id,
      answer: finalAnswer
    })
    result.value = res.data
    submitted.value = true
  } catch (error) {
    console.error('提交答案失败:', error)
  } finally {
    submitting.value = false
  }
}

function getTypeName(type) {
  const map = { 1: '单选题', 2: '多选题', 3: '判断题', 4: '填空题' }
  return map[type] || '未知'
}

function getTypeTag(type) {
  const map = { 1: 'primary', 2: 'success', 3: 'warning', 4: 'info' }
  return map[type] || 'info'
}

function getDifficultyName(difficulty) {
  const map = { 1: '简单', 2: '中等', 3: '困难' }
  return map[difficulty] || '未知'
}

function getDifficultyTag(difficulty) {
  const map = { 1: 'success', 2: 'warning', 3: 'danger' }
  return map[difficulty] || 'info'
}

onMounted(() => {
  loadSubjects()
  getNewQuestion()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filter-bar {
  display: flex;
}

.question-area {
  padding: 20px 0;
}

.question-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
}

.score {
  color: #f56c6c;
  font-weight: bold;
}

.question-content {
  font-size: 16px;
  line-height: 1.8;
  color: #333;
  margin-bottom: 20px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.options {
  margin-bottom: 20px;
}

.option-item {
  display: block;
  margin: 10px 0;
  padding: 10px;
  border: 1px solid #eee;
  border-radius: 4px;
}

.option-item:hover {
  background: #f5f7fa;
}

.result-area {
  margin-bottom: 20px;
}

.wrong-removed-tip {
  margin-bottom: 10px;
}

.wrong-removed-tip .el-alert__title {
  display: flex;
  align-items: center;
  gap: 6px;
}

.result-area p {
  margin: 5px 0;
}

.action-buttons {
  display: flex;
  gap: 10px;
}
</style>
