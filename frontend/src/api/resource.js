import request from './request'

// 获取资源列表
export function getResourceList(params) {
  return request.get('/resource/page', { params })
}

// 获取资源详情
export function getResource(id) {
  return request.get(`/resource/${id}`)
}

// 创建资源
export function createResource(data) {
  return request.post('/resource', data)
}

// 更新资源
export function updateResource(data) {
  return request.put('/resource', data)
}

// 删除资源
export function deleteResource(id) {
  return request.delete(`/resource/${id}`)
}

// 增加下载次数
export function incrementDownload(id) {
  return request.post(`/resource/${id}/download`)
}
