<template>
  <div class="resource-list">
    <el-card>
      <template #header>
        <span>学习资源</span>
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
        <el-table-column prop="title" label="资源名称" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)">{{ getTypeName(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="downloadCount" label="下载次数" width="100" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getResourceList, incrementDownload } from '../../api/resource'
import { getSubjectList } from '../../api/system'

const resources = ref([])
const subjects = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)

const filters = reactive({
  subjectId: null,
  type: ''
})

async function loadData() {
  loading.value = true
  try {
    const res = await getResourceList({
      page: page.value,
      size: size.value,
      subjectId: filters.subjectId,
      type: filters.type
    })
    resources.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('加载资源列表失败:', error)
  } finally {
    loading.value = false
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

function handleView(row) {
  incrementDownload(row.id)
  if (row.url) {
    window.open(row.url, '_blank')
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
.filter-bar {
  display: flex;
  margin-bottom: 20px;
}
</style>
