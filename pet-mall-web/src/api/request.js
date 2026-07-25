import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

// 图片地址补全
export const BASE_URL = ''
export function imgUrl(path) {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return BASE_URL + path
}

request.interceptors.request.use(config => {
  const token = localStorage.getItem('pet_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  res => {
    const data = res.data
    if (data.code === 200) return data
    if (data.code === 401) {
      localStorage.removeItem('pet_token')
      localStorage.removeItem('pet_user')
      ElMessage.error(data.message || '请先登录')
      router.push('/login')
      return Promise.reject(new Error(data.message))
    }
    ElMessage.error(data.message || '操作失败')
    return Promise.reject(new Error(data.message))
  },
  err => {
    ElMessage.error('网络异常，请检查后端服务是否启动')
    return Promise.reject(err)
  }
)

export default request
