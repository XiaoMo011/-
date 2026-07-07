import api from './index'

/** 仪表盘 */
export function getDashboard() {
  return api.get('/admin/algorithm/dashboard')
}

/** 用户管理 */
export function getUsers(page = 1, size = 10, keyword = '') {
  return api.get('/admin/users', { params: { page, size, keyword } })
}
export function deleteUser(id) {
  return api.delete(`/admin/users/${id}`)
}

/** 物品管理 */
export function addItem(item) {
  return api.post('/admin/items', item)
}
export function updateItem(id, item) {
  return api.put(`/admin/items/${id}`, item)
}
export function deleteItem(id) {
  return api.delete(`/admin/items/${id}`)
}

/** 算法管理 */
export function trainModel() {
  return api.post('/admin/algorithm/train', null, { timeout: 120000 })
}
export function getEvaluation() {
  return api.get('/admin/algorithm/evaluate')
}
export function getAlgoConfig() {
  return api.get('/admin/algorithm/config')
}
export function updateAlgoConfig(config) {
  return api.put('/admin/algorithm/config', config)
}
