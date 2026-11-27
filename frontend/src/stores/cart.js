/**
 * 【文件职责】Pinia 购物车状态：数量角标、刷新、清空
 * 【学习提示】重点看导出的函数、请求参数和错误处理。
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getCartCount } from '../api'

export const useCartStore = defineStore('cart', () => {
  const count = ref(0)

  async function refresh() {
    try {
      count.value = await getCartCount()
    } catch (e) {
      count.value = 0
    }
  }

  function clear() {
    count.value = 0
  }

  return { count, refresh, clear }
})
