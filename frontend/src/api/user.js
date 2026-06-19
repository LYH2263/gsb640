import request from './request'

// 登录
export function login(data) {
  return request.post('/auth/login', data)
}

// 获取用户信息
export function getUserInfo() {
  return request.get('/auth/info')
}

// 获取用户列表
export function getUserList(params) {
  return request.get('/user/page', { params })
}

// 创建用户
export function createUser(data) {
  return request.post('/user', data)
}

// 更新用户
export function updateUser(data) {
  return request.put('/user', data)
}

// 删除用户
export function deleteUser(id) {
  return request.delete(`/user/${id}`)
}

// 获取个人信息
export function getProfile() {
  return request.get('/user/profile')
}

// 更新个人信息
export function updateProfile(data) {
  return request.put('/user/profile', data)
}

// 修改密码
export function updatePassword(data) {
  return request.put('/user/password', data)
}
