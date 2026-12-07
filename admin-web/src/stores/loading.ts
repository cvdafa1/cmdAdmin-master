import { ref } from 'vue'
import { defineStore } from 'pinia'

export const useLoadingStore = defineStore('loading', () => {
  // 是否显示加载状态
  const isLoading = ref(false)
  // 请求计数器
  let requestCount = 0

  // 显示加载
  const showLoading = () => {
    if (requestCount === 0) {
      isLoading.value = true
    }
    requestCount++
  }

  // 隐藏加载
  const hideLoading = () => {
    requestCount--
    if (requestCount <= 0) {
      requestCount = 0
      isLoading.value = false
    }
  }

  // 强制关闭加载（用于错误处理）
  const forceHideLoading = () => {
    requestCount = 0
    isLoading.value = false
  }

  return {
    isLoading,
    showLoading,
    hideLoading,
    forceHideLoading
  }
})
