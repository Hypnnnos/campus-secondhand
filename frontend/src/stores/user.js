/**
 * 【文件职责】Pinia 用户状态：token、当前用户、登录/退出/加载资料
 * 【学习提示】重点看导出的函数、请求参数和错误处理。
 */
import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { getProfile, loginApi } from '../api'

export const useUserStore = defineStore('user', () => {
  // token 和 user 都持久化到 localStorage，刷新页面不丢登录状态
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))

  const isLogin = computed(() => !!token.value)
  const role = computed(() => user.value?.role || '')
  const isAdmin = computed(() => role.value === 'ADMIN')
  const isMerchant = computed(() => role.value === 'MERCHANT')

  function persist() {
    localStorage.setItem('token', token.value)
    localStorage.setItem('user', JSON.stringify(user.value))
  }

  // 登录：调后端拿 token + user，写内存和 localStorage
  async function login(form) {
    const data = await loginApi(form)
    token.value = data.token
    user.value = data.user
    persist()
    return data.user
  }

  // 刷新页面后重新拉一次用户资料，保证积分/等级是最新的
  async function loadProfile() {
    if (!token.value) return null
    const data = await getProfile()
    user.value = data
    persist()
    return data
  }

  // 退出：清 token、user 和 localStorage
  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  return { token, user, isLogin, role, isAdmin, isMerchant, login, loadProfile, logout }
})
