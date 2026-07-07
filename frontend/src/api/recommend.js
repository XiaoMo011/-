import api from './index'

/** 获取个性化推荐 */
export function getRecommendFeed(userId, limit = 10) {
  return api.get('/recommend/feed', { params: { userId, limit } })
}

/** 提交评分 */
export function submitRating(userId, itemId, score) {
  return api.post('/rating', { itemId, score }, { params: { userId } })
}

/** 获取评分历史 */
export function getMyRatings(userId) {
  return api.get('/rating/my', { params: { userId } })
}

/** 检查是否已评分 */
export function checkRated(userId, itemId) {
  return api.get('/rating/check', { params: { userId, itemId } })
}
