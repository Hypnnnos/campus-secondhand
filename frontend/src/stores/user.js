import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { getProfile, loginApi } from '../api'

export const useUserStore = defineStore('user', () => {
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

  async function login(form) {
    const data = await loginApi(form)
    token.value = data.token
    user.value = data.user
    persist()
    return data.user
  }

  async function loadProfile() {
    if (!token.value) return null
    const data = await getProfile()
    user.value = data
    persist()
    return data
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  return { token, user, isLogin, role, isAdmin, isMerchant, login, loadProfile, logout }
})
