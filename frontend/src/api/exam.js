import request from './request'

// 获取考试列表（教师/管理员）
export function getExamList(params) {
  return request.get('/exam/page', { params })
}

// 获取学生可参加的考试
export function getStudentExamList(params) {
  return request.get('/exam/student/page', { params })
}

// 获取考试详情
export function getExam(id) {
  return request.get(`/exam/${id}`)
}

// 创建考试
export function createExam(data) {
  return request.post('/exam', data)
}

// 更新考试
export function updateExam(data) {
  return request.put('/exam', data)
}

// 删除考试
export function deleteExam(id) {
  return request.delete(`/exam/${id}`)
}

// 发布考试
export function publishExam(id) {
  return request.post(`/exam/${id}/publish`)
}

// 开始考试
export function startExam(id) {
  return request.post(`/exam/${id}/start`)
}

// 获取考试题目
export function getExamDetail(examId, recordId) {
  return request.get(`/exam/${examId}/detail/${recordId}`)
}

// 提交考试
export function submitExam(data) {
  return request.post('/exam/submit', data)
}

// 获取考试记录
export function getExamRecords(params) {
  return request.get('/exam/records', { params })
}

// 获取考试结果
export function getExamResult(recordId) {
  return request.get(`/exam/result/${recordId}`)
}

// 获取考试统计
export function getExamStatistics(examId) {
  return request.get(`/exam/${examId}/statistics`)
}
