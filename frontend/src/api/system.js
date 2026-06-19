import request from './request'

// 获取角色列表
export function getRoleList() {
  return request.get('/role/list')
}

// 获取科目列表
export function getSubjectList() {
  return request.get('/subject/list')
}

// 创建科目
export function createSubject(data) {
  return request.post('/subject', data)
}

// 更新科目
export function updateSubject(data) {
  return request.put('/subject', data)
}

// 删除科目
export function deleteSubject(id) {
  return request.delete(`/subject/${id}`)
}
