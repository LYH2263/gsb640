import request from './request'

// 随机获取练习题
export function getRandomQuestion(params) {
  return request.get('/practice/random', { params })
}

// 提交答案
export function submitAnswer(data) {
  return request.post('/practice/submit', data)
}

// 获取错题列表
export function getWrongQuestionList(params) {
  return request.get('/practice/wrong/page', { params })
}

// 删除错题
export function removeWrongQuestion(id) {
  return request.delete(`/practice/wrong/${id}`)
}

// 获取错题详情
export function getWrongQuestionDetail(id) {
  return request.get(`/practice/wrong/${id}/question`)
}

// 获取练习统计
export function getPracticeStatistics() {
  return request.get('/practice/statistics')
}
