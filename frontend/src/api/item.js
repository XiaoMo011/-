import api from './index'

/** 获取物品详情 */
export function getItemDetail(id) {
  return api.get(`/item/${id}`)
}

/** 获取相似物品 */
export function getSimilarItems(id, limit = 6) {
  return api.get(`/item/${id}/similar`, { params: { limit } })
}

/** 搜索物品 */
export function searchItems(keyword, limit = 20) {
  return api.get('/item/search', { params: { keyword, limit } })
}

/** 获取热门物品 */
export function getHotItems(limit = 10) {
  return api.get('/item/hot', { params: { limit } })
}

/** 获取物品评论 */
export function getItemReviews(itemId) {
  return api.get(`/item/${itemId}/reviews`)
}

/** 发表评论 */
export function addItemReview(itemId, data) {
  return api.post(`/item/${itemId}/review`, data)
}

/** 获取书架状态 */
export function getShelfStatus(itemId, userId) {
  return api.get(`/item/${itemId}/shelf-status`, { params: { userId } })
}

/** 设置书架状态 */
export function setShelfStatus(itemId, data) {
  return api.post(`/item/${itemId}/shelf`, data)
}

/** 获取书架列表 */
export function getShelfList(userId, status) {
  return api.get('/item/shelf/list', { params: { userId, status } })
}
