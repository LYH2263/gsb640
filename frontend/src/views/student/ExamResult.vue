<template>
  <div class="exam-result">
    <el-card class="result-card">
      <div class="result-header">
        <h2>{{ result.exam?.name }}</h2>
        <div class="score-display" :class="{ passed: result.passed }">
          <div class="score">{{ result.record?.score }}</div>
          <div class="label">得分</div>
        </div>
      </div>
      
      <el-descriptions :column="2" border>
        <el-descriptions-item label="满分">{{ result.exam?.totalScore }}分</el-descriptions-item>
        <el-descriptions-item label="及格分">{{ result.exam?.passScore }}分</el-descriptions-item>
        <el-descriptions-item label="考试结果">
          <el-tag :type="result.passed ? 'success' : 'danger'">
            {{ result.passed ? '通过' : '未通过' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ formatTime(result.record?.submitTime) }}</el-descriptions-item>
      </el-descriptions>
    </el-card>
    
    <el-card class="answers-card">
      <template #header>
        <span>答题详情</span>
      </template>
      
      <div v-for="(item, index) in result.answers" :key="index" class="answer-item">
        <div class="answer-header">
          <span class="question-num">第 {{ index + 1 }} 题</span>
          <el-tag :type="item.isCorrect ? 'success' : 'danger'" size="small">
            {{ item.isCorrect ? '正确' : '错误' }}
          </el-tag>
          <span class="answer-score">{{ item.score }}/{{ item.question?.score }}分</span>
        </div>
        
        <div class="question-content">{{ item.question?.content }}</div>
        
        <div v-if="parseOptions(item.question?.options).length > 0" class="options">
          <div v-for="(opt, idx) in parseOptions(item.question?.options)" :key="idx" class="option">
            {{ String.fromCharCode(65 + idx) }}. {{ opt }}
          </div>
        </div>
        
        <div class="answer-info">
          <p><strong>你的答案：</strong>{{ item.yourAnswer || '未作答' }}</p>
          <p><strong>正确答案：</strong>{{ item.question?.answer }}</p>
          <p v-if="item.question?.analysis"><strong>解析：</strong>{{ item.question?.analysis }}</p>
        </div>
      </div>
    </el-card>
    
    <el-button @click="$router.push('/student/exam-records')" style="margin-top: 20px;">
      返回考试记录
    </el-button>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getExamResult } from '../../api/exam'

const route = useRoute()
const result = ref({})

async function loadResult() {
  try {
    const res = await getExamResult(route.params.recordId)
    result.value = res.data
  } catch (error) {
    console.error('加载考试结果失败:', error)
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

function formatTime(time) {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

onMounted(() => {
  loadResult()
})
</script>

<style scoped>
.exam-result {
  max-width: 900px;
  margin: 0 auto;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.result-header h2 {
  margin: 0;
}

.score-display {
  text-align: center;
  padding: 20px 30px;
  background: #f56c6c;
  border-radius: 10px;
  color: white;
}

.score-display.passed {
  background: #67c23a;
}

.score-display .score {
  font-size: 36px;
  font-weight: bold;
}

.score-display .label {
  font-size: 14px;
  margin-top: 5px;
}

.answers-card {
  margin-top: 20px;
}

.answer-item {
  padding: 20px;
  border-bottom: 1px solid #eee;
}

.answer-item:last-child {
  border-bottom: none;
}

.answer-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.question-num {
  font-weight: bold;
}

.answer-score {
  margin-left: auto;
  color: #666;
}

.question-content {
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 15px;
  line-height: 1.8;
}

.options {
  margin-bottom: 15px;
}

.option {
  padding: 5px 0;
  color: #666;
}

.answer-info p {
  margin: 8px 0;
  line-height: 1.6;
}
</style>
