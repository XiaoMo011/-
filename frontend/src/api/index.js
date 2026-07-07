import axios from 'axios'
import { Message } from 'element-ui'

// 创建axios实例
const api = axios.create({
  baseURL: '/api',
  timeout: 30000
})

// 响应拦截器：统一处理错误
api.interceptors.response.use(
  response => {
    const data = response.data
    if (data.code !== 200) {
      Message.error(data.message || '请求失败')
      return Promise.reject(new Error(data.message))
    }
    return data
  },
  error => {
    Message.error('网络错误，请检查后端是否启动')
    return Promise.reject(error)
  }
)

export default api
