<template>
  <div class="discussion-detail">
    <el-card class="main-card">
      <div class="discussion-header">
        <h2>{{ discussion.title }}</h2>
        <div class="discussion-meta">
          <span><el-icon><User /></el-icon> {{ discussion.userName }}</span>
          <span><el-icon><View /></el-icon> {{ discussion.viewCount }} 浏览</span>
          <span><el-icon><ChatDotRound /></el-icon> {{ discussion.replyCount }} 回复</span>
          <span><el-icon><Clock /></el-icon> {{ formatTime(discussion.createTime) }}</span>
        </div>
      </div>
      
      <div class="discussion-content">
        {{ discussion.content }}
      </div>
      
      <el-divider />
      
      <div class="replies-section">
        <h3>全部回复 ({{ replies.length }})</h3>
        
        <div v-for="(reply, index) in replies" :key="reply.id" class="reply-item">
          <div class="reply-header">
            <span class="reply-user">{{ reply.userName }}</span>
            <span class="reply-floor">#{{ index + 1 }}</span>
          </div>
          <div class="reply-content">{{ reply.content }}</div>
          <div class="reply-time">{{ formatTime(reply.createTime) }}</div>
        </div>
        
        <el-empty v-if="replies.length === 0" description="暂无回复" />
      </div>
      
      <el-divider />
      
      <div class="reply-form">
        <el-input
          v-model="replyContent"
          type="textarea"
          :rows="3"
          placeholder="发表你的回复..."
        />
        <el-button type="primary" @click="handleReply" :loading="replying" style="margin-top: 10px;">
          发表回复
        </el-button>
      </div>
    </el-card>
    
    <el-button @click="goBack" style="margin-top: 20px;">
      <el-icon><ArrowLeft /></el-icon> 返回列表
    </el-button>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getDiscussion, getReplies, createReply } from '../../api/discussion'

const route = useRoute()
const router = useRouter()

const discussion = ref({})
const replies = ref([])
const replyContent = ref('')
const replying = ref(false)

async function loadDiscussion() {
  try {
    const res = await getDiscussion(route.params.id)
    discussion.value = res.data
  } catch (error) {
    console.error('加载讨论详情失败:', error)
  }
}

async function loadReplies() {
  try {
    const res = await getReplies(route.params.id)
    replies.value = res.data
  } catch (error) {
    console.error('加载回复列表失败:', error)
  }
}

async function handleReply() {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  
  replying.value = true
  try {
    await createReply({
      discussionId: route.params.id,
      content: replyContent.value
    })
    ElMessage.success('回复成功')
    replyContent.value = ''
    loadReplies()
    loadDiscussion()
  } catch (error) {
    console.error('回复失败:', error)
  } finally {
    replying.value = false
  }
}

function goBack() {
  router.back()
}

function formatTime(time) {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

onMounted(() => {
  loadDiscussion()
  loadReplies()
})
</script>

<style scoped>
.discussion-detail {
  padding: 20px;
  max-width: 900px;
  margin: 0 auto;
}

.discussion-header h2 {
  margin: 0 0 15px 0;
  color: #333;
}

.discussion-meta {
  display: flex;
  gap: 20px;
  font-size: 14px;
  color: #999;
}

.discussion-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.discussion-content {
  margin-top: 20px;
  line-height: 1.8;
  color: #333;
  white-space: pre-wrap;
}

.replies-section h3 {
  margin: 0 0 20px 0;
  font-size: 16px;
}

.reply-item {
  padding: 15px;
  background: #f9f9f9;
  border-radius: 8px;
  margin-bottom: 15px;
}

.reply-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
}

.reply-user {
  font-weight: 500;
  color: #409eff;
}

.reply-floor {
  color: #999;
  font-size: 13px;
}

.reply-content {
  line-height: 1.6;
  color: #333;
}

.reply-time {
  margin-top: 10px;
  font-size: 12px;
  color: #999;
}

.reply-form {
  margin-top: 20px;
}
</style>
