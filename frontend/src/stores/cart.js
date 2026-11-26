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
