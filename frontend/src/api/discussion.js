import request from './request'

// 获取讨论列表
export function getDiscussionList(params) {
  return request.get('/discussion/page', { params })
}

// 获取讨论详情
export function getDiscussion(id) {
  return request.get(`/discussion/${id}`)
}

// 创建讨论
export function createDiscussion(data) {
  return request.post('/discussion', data)
}

// 删除讨论
export function deleteDiscussion(id) {
  return request.delete(`/discussion/${id}`)
}

// 获取回复列表
export function getReplies(discussionId) {
  return request.get(`/discussion/${discussionId}/replies`)
}

// 创建回复
export function createReply(data) {
  return request.post('/discussion/reply', data)
}

// 删除回复
export function deleteReply(id) {
  return request.delete(`/discussion/reply/${id}`)
}
