import request from './request'

// 管理员统计概览
export function getAdminOverview() {
  return request.get('/statistics/admin/overview')
}

// 教师统计概览
export function getTeacherOverview() {
  return request.get('/statistics/teacher/overview')
}

// 学生统计概览
export function getStudentOverview() {
  return request.get('/statistics/student/overview')
}
