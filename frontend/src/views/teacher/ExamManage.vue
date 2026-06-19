<template>
  <div class="exam-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>考试管理</span>
          <el-button type="primary" @click="showCreateDialog">创建考试</el-button>
        </div>
      </template>
      
      <div class="filter-bar">
        <el-select v-model="filters.subjectId" placeholder="选择科目" clearable @change="loadData">
          <el-option v-for="s in subjects" :key="s.id" :label="s.name" :value="s.id" />
        </el-select>
        <el-select v-model="filters.status" placeholder="状态" clearable @change="loadData" style="margin-left: 10px;">
          <el-option label="草稿" :value="0" />
          <el-option label="已发布" :value="1" />
        </el-select>
      </div>
      
      <el-table :data="exams" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="考试名称" />
        <el-table-column prop="totalScore" label="总分" width="80" />
        <el-table-column prop="duration" label="时长(分)" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250">
          <template #default="{ row }">
            <el-button type="primary" link @click="showEditDialog(row)" v-if="row.status === 0">编辑</el-button>
            <el-button type="success" link @click="handlePublish(row)" v-if="row.status === 0">发布</el-button>
            <el-button type="info" link @click="viewStatistics(row)" v-if="row.status === 1">统计</el-button>
            <el-button type="danger" link @click="handleDelete(row)" v-if="row.status === 0">删除</el-button>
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
    
    <!-- 创建/编辑考试对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑考试' : '创建考试'" width="800px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="考试名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="科目" prop="subjectId">
          <el-select v-model="form.subjectId" placeholder="请选择科目">
            <el-option v-for="s in subjects" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="考试时长" prop="duration">
              <el-input-number v-model="form.duration" :min="10" :max="300" /> 分钟
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="及格分数" prop="passScore">
              <el-input-number v-model="form.passScore" :min="0" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择开始时间" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择结束时间" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-divider>选择题目</el-divider>
        
        <div class="question-select">
          <el-button type="primary" @click="showQuestionPicker">从题库选择</el-button>
          <span style="margin-left: 10px; color: #999;">
            已选 {{ form.questions.length }} 道题，总分 {{ totalScore }} 分
          </span>
        </div>
        
        <el-table :data="form.questions" style="margin-top: 15px;" max-height="300">
          <el-table-column prop="questionId" label="题目ID" width="100" />
          <el-table-column label="分值" width="150">
            <template #default="{ row }">
              <el-input-number v-model="row.score" :min="1" :max="100" size="small" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100">
            <template #default="{ $index }">
              <el-button type="danger" link @click="removeQuestion($index)">移除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
    
    <!-- 题目选择对话框 -->
    <el-dialog v-model="questionPickerVisible" title="选择题目" width="800px">
      <div class="picker-filter">
        <el-select v-model="pickerFilters.type" placeholder="题型" clearable @change="loadPickerQuestions">
          <el-option label="单选题" :value="1" />
          <el-option label="多选题" :value="2" />
          <el-option label="判断题" :value="3" />
          <el-option label="填空题" :value="4" />
        </el-select>
        <el-select v-model="pickerFilters.difficulty" placeholder="难度" clearable @change="loadPickerQuestions" style="margin-left: 10px;">
          <el-option label="简单" :value="1" />
          <el-option label="中等" :value="2" />
          <el-option label="困难" :value="3" />
        </el-select>
      </div>
      
      <el-table :data="pickerQuestions" @selection-change="handleSelectionChange" ref="pickerTableRef">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="content" label="题目内容" show-overflow-tooltip />
        <el-table-column prop="type" label="题型" width="100">
          <template #default="{ row }">
            {{ getTypeName(row.type) }}
          </template>
        </el-table-column>
        <el-table-column prop="score" label="建议分值" width="100" />
      </el-table>
      
      <template #footer>
        <el-button @click="questionPickerVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmSelection">确认选择</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getExamList, createExam, updateExam, deleteExam, publishExam } from '../../api/exam'
import { getQuestionList } from '../../api/question'
import { getSubjectList } from '../../api/system'

const router = useRouter()

const subjects = ref([])
const exams = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const formRef = ref(null)
const questionPickerVisible = ref(false)
const pickerQuestions = ref([])
const selectedQuestions = ref([])
const pickerTableRef = ref(null)

const filters = reactive({
  subjectId: null,
  status: null
})

const pickerFilters = reactive({
  type: null,
  difficulty: null
})

const form = reactive({
  id: null,
  name: '',
  subjectId: null,
  duration: 60,
  passScore: 60,
  startTime: null,
  endTime: null,
  questions: []
})

const rules = {
  name: [{ required: true, message: '请输入考试名称', trigger: 'blur' }],
  subjectId: [{ required: true, message: '请选择科目', trigger: 'change' }],
  duration: [{ required: true, message: '请输入考试时长', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

const totalScore = computed(() => {
  return form.questions.reduce((sum, q) => sum + (q.score || 0), 0)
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
    const res = await getExamList({
      page: page.value,
      size: size.value,
      ...filters
    })
    exams.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('加载考试列表失败:', error)
  } finally {
    loading.value = false
  }
}

function showCreateDialog() {
  isEdit.value = false
  form.id = null
  form.name = ''
  form.subjectId = null
  form.duration = 60
  form.passScore = 60
  form.startTime = null
  form.endTime = null
  form.questions = []
  dialogVisible.value = true
}

function showEditDialog(row) {
  isEdit.value = true
  form.id = row.id
  form.name = row.name
  form.subjectId = row.subjectId
  form.duration = row.duration
  form.passScore = row.passScore
  form.startTime = row.startTime
  form.endTime = row.endTime
  form.questions = []
  dialogVisible.value = true
}

async function showQuestionPicker() {
  if (!form.subjectId) {
    ElMessage.warning('请先选择科目')
    return
  }
  await loadPickerQuestions()
  questionPickerVisible.value = true
}

async function loadPickerQuestions() {
  try {
    const res = await getQuestionList({
      page: 1,
      size: 100,
      subjectId: form.subjectId,
      ...pickerFilters
    })
    pickerQuestions.value = res.data.records
  } catch (error) {
    console.error('加载题目失败:', error)
  }
}

function handleSelectionChange(selection) {
  selectedQuestions.value = selection
}

function confirmSelection() {
  selectedQuestions.value.forEach(q => {
    if (!form.questions.find(item => item.questionId === q.id)) {
      form.questions.push({
        questionId: q.id,
        score: q.score || 5,
        sort: form.questions.length + 1
      })
    }
  })
  questionPickerVisible.value = false
}

function removeQuestion(index) {
  form.questions.splice(index, 1)
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  if (form.questions.length === 0) {
    ElMessage.warning('请至少选择一道题目')
    return
  }
  
  saving.value = true
  try {
    if (isEdit.value) {
      await updateExam(form)
    } else {
      await createExam(form)
    }
    
    ElMessage.success(isEdit.value ? '修改成功' : '创建成功')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saving.value = false
  }
}

async function handlePublish(row) {
  try {
    await ElMessageBox.confirm('发布后将无法修改，确定要发布吗？', '提示', { type: 'warning' })
    await publishExam(row.id)
    ElMessage.success('发布成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('发布失败:', error)
    }
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除这个考试吗？', '提示', { type: 'warning' })
    await deleteExam(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

function viewStatistics(row) {
  router.push(`/teacher/exam/${row.id}/statistics`)
}

function getTypeName(type) {
  const map = { 1: '单选题', 2: '多选题', 3: '判断题', 4: '填空题' }
  return map[type] || '未知'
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

.picker-filter {
  margin-bottom: 15px;
}
</style>
