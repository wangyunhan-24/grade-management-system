import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

// 带上 cookie，后端才会认得这个浏览器对应的 session（JSESSIONID）
const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 15000,
  withCredentials: true
})

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 200) {
      return res.data
    }
    if (res.code === 401) {
      localStorage.removeItem('gm_user')
      router.push('/login')
    }
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error) => {
    ElMessage.error(error.message || '网络异常，请稍后再试')
    return Promise.reject(error)
  }
)

export default request
