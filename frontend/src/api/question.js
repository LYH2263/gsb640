import request from './request'

// 获取题目列表
export function getQuestionList(params) {
  return request.get('/question/page', { params })
}

// 获取题目详情
export function getQuestion(id) {
  return request.get(`/question/${id}`)
}

// 创建题目
export function createQuestion(data) {
  return request.post('/question', data)
}

// 更新题目
export function updateQuestion(data) {
  return request.put('/question', data)
}

// 删除题目
export function deleteQuestion(id) {
  return request.delete(`/question/${id}`)
}

// 随机获取题目
export function getRandomQuestions(params) {
  return request.get('/question/random', { params })
}
