import api from './index'

/** 用户登录 */
export function login(username, password) {
  return api.post('/user/login', { username, password })
}

/** 用户注册 */
export function register(username, password, email) {
  return api.post('/user/register', { username, password, email })
}

/** 获取用户画像 */
export function getUserProfile(userId) {
  return api.get('/user/profile', { params: { userId } })
}

/** 修改个人信息 */
export function updateProfile(userId, data) {
  return api.put('/user/profile', data, { params: { userId } })
}

/** 修改密码 */
export function updatePassword(userId, data) {
  return api.put('/user/password', data, { params: { userId } })
}

/** 上传头像 */
export function uploadAvatar(userId, base64) {
  return api.post('/user/avatar', { avatar: base64 }, { params: { userId } })
}
