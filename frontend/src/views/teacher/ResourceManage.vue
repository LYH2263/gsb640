<template>
  <div class="resource-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>资源管理</span>
          <el-button type="primary" @click="showCreateDialog">添加资源</el-button>
        </div>
      </template>
      
      <div class="filter-bar">
        <el-select v-model="filters.subjectId" placeholder="选择科目" clearable @change="loadData">
          <el-option v-for="s in subjects" :key="s.id" :label="s.name" :value="s.id" />
        </el-select>
        <el-select v-model="filters.type" placeholder="资源类型" clearable @change="loadData" style="margin-left: 10px;">
          <el-option label="文档" value="doc" />
          <el-option label="视频" value="video" />
          <el-option label="链接" value="link" />
        </el-select>
      </div>
      
      <el-table :data="resources" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="资源名称" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)">{{ getTypeName(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="downloadCount" label="下载次数" width="100" />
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
    
    <!-- 添加/编辑资源对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑资源' : '添加资源'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="科目" prop="subjectId">
          <el-select v-model="form.subjectId" placeholder="请选择科目">
            <el-option v-for="s in subjects" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="名称" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择类型">
            <el-option label="文档" value="doc" />
            <el-option label="视频" value="video" />
            <el-option label="链接" value="link" />
          </el-select>
        </el-form-item>
        <el-form-item label="链接" prop="url">
          <el-input v-model="form.url" placeholder="请输入资源链接" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getResourceList, createResource, updateResource, deleteResource } from '../../api/resource'
import { getSubjectList } from '../../api/system'

const subjects = ref([])
const resources = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const formRef = ref(null)

const filters = reactive({
  subjectId: null,
  type: ''
})

const form = reactive({
  id: null,
  subjectId: null,
  title: '',
  type: 'doc',
  url: '',
  description: ''
})

const rules = {
  subjectId: [{ required: true, message: '请选择科目', trigger: 'change' }],
  title: [{ required: true, message: '请输入资源名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  url: [{ required: true, message: '请输入资源链接', trigger: 'blur' }]
}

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
    const res = await getResourceList({
      page: page.value,
      size: size.value,
      ...filters
    })
    resources.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('加载资源列表失败:', error)
  } finally {
    loading.value = false
  }
}

function showCreateDialog() {
  isEdit.value = false
  form.id = null
  form.subjectId = null
  form.title = ''
  form.type = 'doc'
  form.url = ''
  form.description = ''
  dialogVisible.value = true
}

function showEditDialog(row) {
  isEdit.value = true
  form.id = row.id
  form.subjectId = row.subjectId
  form.title = row.title
  form.type = row.type
  form.url = row.url
  form.description = row.description
  dialogVisible.value = true
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  saving.value = true
  try {
    if (isEdit.value) {
      await updateResource(form)
    } else {
      await createResource(form)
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
    await ElMessageBox.confirm('确定要删除这个资源吗？', '提示', { type: 'warning' })
    await deleteResource(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

function getTypeName(type) {
  const map = { doc: '文档', video: '视频', link: '链接' }
  return map[type] || type
}

function getTypeTag(type) {
  const map = { doc: 'primary', video: 'success', link: 'warning' }
  return map[type] || 'info'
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
</style>
