<template>
  <div class="discussion-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>互动讨论</span>
          <el-button type="primary" @click="showCreateDialog">发起讨论</el-button>
        </div>
      </template>
      
      <div class="filter-bar">
        <el-select v-model="filters.subjectId" placeholder="选择科目" clearable @change="loadData">
          <el-option v-for="s in subjects" :key="s.id" :label="s.name" :value="s.id" />
        </el-select>
        <el-input v-model="filters.keyword" placeholder="搜索标题或内容" clearable @keyup.enter="loadData" style="width: 200px; margin-left: 10px;">
          <template #append>
            <el-button @click="loadData"><el-icon><Search /></el-icon></el-button>
          </template>
        </el-input>
      </div>
      
      <div class="discussion-items">
        <div v-for="item in discussions" :key="item.id" class="discussion-item" @click="goToDetail(item.id)">
          <div class="discussion-title">{{ item.title }}</div>
          <div class="discussion-meta">
            <span><el-icon><User /></el-icon> {{ item.userName }}</span>
            <span><el-icon><View /></el-icon> {{ item.viewCount }}</span>
            <span><el-icon><ChatDotRound /></el-icon> {{ item.replyCount }}</span>
            <span><el-icon><Clock /></el-icon> {{ formatTime(item.createTime) }}</span>
          </div>
        </div>
        
        <el-empty v-if="discussions.length === 0" description="暂无讨论" />
      </div>
      
      <el-pagination
        v-if="total > 0"
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        layout="prev, pager, next"
        @current-change="loadData"
      />
    </el-card>
    
    <!-- 创建讨论对话框 -->
    <el-dialog v-model="createDialogVisible" title="发起讨论" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="科目" prop="subjectId">
          <el-select v-model="form.subjectId" placeholder="请选择科目">
            <el-option v-for="s in subjects" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="5" placeholder="请输入内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreate" :loading="creating">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getDiscussionList, createDiscussion } from '../../api/discussion'
import { getSubjectList } from '../../api/system'

const router = useRouter()

const discussions = ref([])
const subjects = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const createDialogVisible = ref(false)
const creating = ref(false)
const formRef = ref(null)

const filters = reactive({
  subjectId: null,
  keyword: ''
})

const form = reactive({
  subjectId: null,
  title: '',
  content: ''
})

const rules = {
  subjectId: [{ required: true, message: '请选择科目', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

async function loadData() {
  try {
    const res = await getDiscussionList({
      page: page.value,
      size: size.value,
      subjectId: filters.subjectId,
      keyword: filters.keyword
    })
    discussions.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('加载讨论列表失败:', error)
  }
}

async function loadSubjects() {
  try {
    const res = await getSubjectList()
    subjects.value = res.data
  } catch (error) {
    console.error('加载科目列表失败:', error)
  }
}

function showCreateDialog() {
  form.subjectId = null
  form.title = ''
  form.content = ''
  createDialogVisible.value = true
}

async function handleCreate() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  creating.value = true
  try {
    await createDiscussion(form)
    ElMessage.success('发布成功')
    createDialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('发布失败:', error)
  } finally {
    creating.value = false
  }
}

function goToDetail(id) {
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
  router.push(`/${userInfo.roleCode}/discussion/${id}`)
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

.filter-bar {
  display: flex;
  margin-bottom: 20px;
}

.discussion-items {
  min-height: 300px;
}

.discussion-item {
  padding: 15px;
  border-bottom: 1px solid #eee;
  cursor: pointer;
  transition: background-color 0.3s;
}

.discussion-item:hover {
  background-color: #f5f7fa;
}

.discussion-title {
  font-size: 16px;
  color: #333;
  margin-bottom: 10px;
}

.discussion-meta {
  display: flex;
  gap: 20px;
  font-size: 13px;
  color: #999;
}

.discussion-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.el-pagination {
  margin-top: 20px;
  justify-content: center;
}
</style>
