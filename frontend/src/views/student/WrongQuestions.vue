<template>
  <div class="wrong-questions">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>错题本</span>
          <el-select v-model="subjectId" placeholder="选择科目" clearable @change="loadData">
            <el-option v-for="s in subjects" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </div>
      </template>
      
      <el-table :data="wrongQuestions" v-loading="loading">
        <el-table-column prop="questionId" label="题目ID" width="100" />
        <el-table-column prop="wrongCount" label="错误次数" width="100">
          <template #default="{ row }">
            <el-tag type="danger">{{ row.wrongCount }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastAnswer" label="上次答案" width="120" />
        <el-table-column prop="updateTime" label="最后错误时间">
          <template #default="{ row }">
            {{ formatTime(row.updateTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewQuestion(row)">查看题目</el-button>
            <el-button type="danger" link @click="handleRemove(row)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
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
    
    <!-- 查看题目对话框 -->
    <el-dialog v-model="dialogVisible" title="题目详情" width="600px">
      <div v-if="currentQuestion" class="question-detail">
        <div class="question-header">
          <el-tag :type="getTypeTag(currentQuestion.type)">{{ getTypeName(currentQuestion.type) }}</el-tag>
          <el-tag :type="getDifficultyTag(currentQuestion.difficulty)">{{ getDifficultyName(currentQuestion.difficulty) }}</el-tag>
        </div>
        <div class="question-content">{{ currentQuestion.content }}</div>
        <div v-if="parsedOptions.length > 0" class="options">
          <div v-for="(opt, idx) in parsedOptions" :key="idx" class="option-item">
            {{ String.fromCharCode(65 + idx) }}. {{ opt }}
          </div>
        </div>
        <el-divider />
        <div class="answer">
          <strong>正确答案：</strong>{{ currentQuestion.answer }}
        </div>
        <div v-if="currentQuestion.analysis" class="analysis">
          <strong>解析：</strong>{{ currentQuestion.analysis }}
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getWrongQuestionList, removeWrongQuestion, getWrongQuestionDetail } from '../../api/practice'
import { getSubjectList } from '../../api/system'

const subjects = ref([])
const wrongQuestions = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const subjectId = ref(null)
const dialogVisible = ref(false)
const currentQuestion = ref(null)

const parsedOptions = computed(() => {
  if (!currentQuestion.value?.options) return []
  try {
    return JSON.parse(currentQuestion.value.options)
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

async function loadData() {
  loading.value = true
  try {
    const res = await getWrongQuestionList({
      page: page.value,
      size: size.value,
      subjectId: subjectId.value
    })
    wrongQuestions.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('加载错题列表失败:', error)
  } finally {
    loading.value = false
  }
}

async function viewQuestion(row) {
  try {
    const res = await getWrongQuestionDetail(row.questionId)
    currentQuestion.value = res.data
    dialogVisible.value = true
  } catch (error) {
    console.error('获取题目详情失败:', error)
  }
}

async function handleRemove(row) {
  try {
    await ElMessageBox.confirm('确定要从错题本中移除这道题吗？', '提示', {
      type: 'warning'
    })
    await removeWrongQuestion(row.id)
    ElMessage.success('移除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('移除失败:', error)
    }
  }
}

function formatTime(time) {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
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
  loadData()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.question-detail .question-header {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
}

.question-detail .question-content {
  font-size: 16px;
  line-height: 1.8;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 15px;
}

.question-detail .option-item {
  padding: 8px 0;
}

.question-detail .answer,
.question-detail .analysis {
  margin-top: 10px;
  line-height: 1.6;
}
</style>
