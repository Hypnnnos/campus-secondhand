/**
 * 【文件职责】Axios 封装：baseURL、请求加 token、响应解包与 401 处理
 * 【学习提示】重点看导出的函数、请求参数和错误处理。
 */
import axios from 'axios'
import { ElMessage } from 'element-plus'

// 创建 Axios 实例：所有请求都以 /api 开头，超时 20 秒
const request = axios.create({
  baseURL: '/api',
  timeout: 20000
})

// 请求拦截器：每次请求前自动把 localStorage 里的 token 加到 Authorization 头
request.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器：统一解包 {code,message,data}，code!=200 弹错误，401 清 token 跳登录
request.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && body.code === 200) {
      return body.data
    }
    ElMessage.error(body?.message || '请求失败')
    return Promise.reject(new Error(body?.message || '请求失败'))
  },
  (error) => {
    const status = error.response?.status
    const message = error.response?.data?.message || error.message || '网络异常'
    // token 过期/无效：清掉本地登录信息，跳到登录页
    if (status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      if (window.location.pathname !== '/login') {
        window.location.href = '/login'
      }
    }
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default request
