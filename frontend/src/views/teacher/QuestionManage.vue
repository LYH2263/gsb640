<template>
  <div class="question-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>题库管理</span>
          <el-button type="primary" @click="showCreateDialog">添加题目</el-button>
        </div>
      </template>
      
      <div class="filter-bar">
        <el-select v-model="filters.subjectId" placeholder="选择科目" clearable @change="loadData">
          <el-option v-for="s in subjects" :key="s.id" :label="s.name" :value="s.id" />
        </el-select>
        <el-select v-model="filters.type" placeholder="题型" clearable @change="loadData" style="margin-left: 10px;">
          <el-option label="单选题" :value="1" />
          <el-option label="多选题" :value="2" />
          <el-option label="判断题" :value="3" />
          <el-option label="填空题" :value="4" />
        </el-select>
        <el-select v-model="filters.difficulty" placeholder="难度" clearable @change="loadData" style="margin-left: 10px;">
          <el-option label="简单" :value="1" />
          <el-option label="中等" :value="2" />
          <el-option label="困难" :value="3" />
        </el-select>
      </div>
      
      <el-table :data="questions" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="content" label="题目内容" show-overflow-tooltip />
        <el-table-column prop="type" label="题型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)">{{ getTypeName(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="difficulty" label="难度" width="100">
          <template #default="{ row }">
            <el-tag :type="getDifficultyTag(row.difficulty)">{{ getDifficultyName(row.difficulty) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="分值" width="80" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" link @click="showEditDialog(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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
    
    <!-- 添加/编辑题目对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑题目' : '添加题目'" width="700px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="科目" prop="subjectId">
          <el-select v-model="form.subjectId" placeholder="请选择科目">
            <el-option v-for="s in subjects" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="题型" prop="type">
          <el-select v-model="form.type" placeholder="请选择题型" @change="handleTypeChange">
            <el-option label="单选题" :value="1" />
            <el-option label="多选题" :value="2" />
            <el-option label="判断题" :value="3" />
            <el-option label="填空题" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="难度" prop="difficulty">
          <el-select v-model="form.difficulty" placeholder="请选择难度">
            <el-option label="简单" :value="1" />
            <el-option label="中等" :value="2" />
            <el-option label="困难" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="分值" prop="score">
          <el-input-number v-model="form.score" :min="1" :max="100" />
        </el-form-item>
        <el-form-item label="题目内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item v-if="form.type === 1 || form.type === 2" label="选项">
          <div v-for="(opt, idx) in form.options" :key="idx" class="option-row">
            <span>{{ String.fromCharCode(65 + idx) }}.</span>
            <el-input v-model="form.options[idx]" style="flex: 1; margin: 0 10px;" />
            <el-button v-if="form.options.length > 2" type="danger" link @click="removeOption(idx)">删除</el-button>
          </div>
          <el-button type="primary" link @click="addOption" v-if="form.options.length < 6">添加选项</el-button>
        </el-form-item>
        <el-form-item label="答案" prop="answer">
          <el-input v-if="form.type === 4" v-model="form.answer" placeholder="请输入答案" />
          <el-radio-group v-else-if="form.type === 3" v-model="form.answer">
            <el-radio value="T">正确</el-radio>
            <el-radio value="F">错误</el-radio>
          </el-radio-group>
          <el-radio-group v-else-if="form.type === 1" v-model="form.answer">
            <el-radio v-for="(opt, idx) in form.options" :key="idx" :value="String.fromCharCode(65 + idx)">
              {{ String.fromCharCode(65 + idx) }}
            </el-radio>
          </el-radio-group>
          <el-checkbox-group v-else-if="form.type === 2" v-model="multiAnswer">
            <el-checkbox v-for="(opt, idx) in form.options" :key="idx" :value="String.fromCharCode(65 + idx)">
              {{ String.fromCharCode(65 + idx) }}
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="解析">
          <el-input v-model="form.analysis" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getQuestionList, createQuestion, updateQuestion, deleteQuestion } from '../../api/question'
import { getSubjectList } from '../../api/system'

const subjects = ref([])
const questions = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const formRef = ref(null)
const multiAnswer = ref([])

const filters = reactive({
  subjectId: null,
  type: null,
  difficulty: null
})

const form = reactive({
  id: null,
  subjectId: null,
  type: 1,
  difficulty: 1,
  score: 5,
  content: '',
  options: ['', '', '', ''],
  answer: '',
  analysis: ''
})

const rules = {
  subjectId: [{ required: true, message: '请选择科目', trigger: 'change' }],
  type: [{ required: true, message: '请选择题型', trigger: 'change' }],
  difficulty: [{ required: true, message: '请选择难度', trigger: 'change' }],
  score: [{ required: true, message: '请输入分值', trigger: 'blur' }],
  content: [{ required: true, message: '请输入题目内容', trigger: 'blur' }],
  answer: [{ required: true, message: '请输入答案', trigger: 'blur' }]
}

watch(multiAnswer, (val) => {
  form.answer = val.sort().join('')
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
    const res = await getQuestionList({
      page: page.value,
      size: size.value,
      ...filters
    })
    questions.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('加载题目列表失败:', error)
  } finally {
    loading.value = false
  }
}

function showCreateDialog() {
  isEdit.value = false
  form.id = null
  form.subjectId = null
  form.type = 1
  form.difficulty = 1
  form.score = 5
  form.content = ''
  form.options = ['', '', '', '']
  form.answer = ''
  form.analysis = ''
  multiAnswer.value = []
  dialogVisible.value = true
}

function showEditDialog(row) {
  isEdit.value = true
  form.id = row.id
  form.subjectId = row.subjectId
  form.type = row.type
  form.difficulty = row.difficulty
  form.score = row.score
  form.content = row.content
  form.analysis = row.analysis
  form.answer = row.answer
  
  try {
    form.options = row.options ? JSON.parse(row.options) : ['', '', '', '']
  } catch {
    form.options = ['', '', '', '']
  }
  
  if (row.type === 2) {
    multiAnswer.value = row.answer ? row.answer.split('') : []
  }
  
  dialogVisible.value = true
}

function handleTypeChange() {
  form.answer = ''
  multiAnswer.value = []
  if (form.type === 1 || form.type === 2) {
    form.options = ['', '', '', '']
  }
}

function addOption() {
  form.options.push('')
}

function removeOption(idx) {
  form.options.splice(idx, 1)
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  saving.value = true
  try {
    const data = { ...form }
    if (form.type === 2) {
      data.answer = multiAnswer.value.sort().join('')
    }
    
    if (isEdit.value) {
      await updateQuestion(data)
    } else {
      await createQuestion(data)
    }
    
    ElMessage.success(isEdit.value ? '修改成功' : '添加成功')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除这道题目吗？', '提示', { type: 'warning' })
    await deleteQuestion(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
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
  loadData()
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
  margin-bottom: 20px;
}

.option-row {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}
</style>
