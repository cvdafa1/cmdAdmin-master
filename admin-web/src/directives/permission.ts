import { useAuthStore } from '@/stores/auth'
import type { Directive, DirectiveBinding } from 'vue'

/**
 * 权限指令 v-permission
 * 用法：
 *   v-permission="'system:user:save'" - 有权限时显示，无权限时移除元素
 *   v-permission:disabled="'system:user:save'" - 有权限时正常，无权限时禁用
 *   v-permission.hide="'system:user:save'" - 有权限时显示，无权限时隐藏（display: none）
 */

// 存储每个元素的点击处理器，用于清理
const clickHandlers = new WeakMap<HTMLElement, (e: Event) => void>()

const checkPermission = (value: string | string[]): boolean => {
  const authStore = useAuthStore()
  const permissions = authStore.userInfo?.permissions || []
  
  if (Array.isArray(value)) {
    return value.some(perm => permissions.includes(perm))
  }
  return permissions.includes(value)
}

// 创建点击阻止处理器
const createClickHandler = () => (e: Event) => {
  e.stopPropagation()
  e.preventDefault()
}

// 应用禁用样式
const applyDisabledStyle = (el: HTMLElement) => {
  el.classList.add('is-disabled')
  el.style.opacity = '0.6'
  el.style.cursor = 'not-allowed'
  el.setAttribute('disabled', 'true')
}

// 移除禁用样式
const removeDisabledStyle = (el: HTMLElement) => {
  el.classList.remove('is-disabled')
  el.style.opacity = ''
  el.style.cursor = ''
  el.removeAttribute('disabled')
}

// 清理事件监听器
const cleanupClickHandler = (el: HTMLElement) => {
  const handler = clickHandlers.get(el)
  if (handler) {
    el.removeEventListener('click', handler, true)
    clickHandlers.delete(el)
  }
}

const permissionDirective: Directive = {
  mounted(el: HTMLElement, binding: DirectiveBinding) {
    const { value, arg, modifiers } = binding
    const hasPermission = checkPermission(value)
    
    if (hasPermission) {
      // 有权限，正常显示
      return
    }
    
    // 无权限时的处理
    if (arg === 'disabled' || modifiers.disabled) {
      // 禁用模式：添加禁用样式和禁用点击
      applyDisabledStyle(el)
      
      // 创建并存储点击处理器
      const handler = createClickHandler()
      clickHandlers.set(el, handler)
      el.addEventListener('click', handler, true)
    } else if (arg === 'hide' || modifiers.hide) {
      // 隐藏模式：使用 display: none
      el.style.display = 'none'
    } else {
      // 默认模式：从 DOM 中移除
      el.parentNode?.removeChild(el)
    }
  },
  
  updated(el: HTMLElement, binding: DirectiveBinding) {
    const { value, arg, modifiers } = binding
    const hasPermission = checkPermission(value)
    
    if (hasPermission) {
      // 有权限，确保元素显示
      el.style.display = ''
      removeDisabledStyle(el)
      // 清理事件监听器
      cleanupClickHandler(el)
    } else {
      // 无权限，重新应用限制
      if (arg === 'disabled' || modifiers.disabled) {
        applyDisabledStyle(el)
        // 如果还没有事件处理器，添加一个
        if (!clickHandlers.has(el)) {
          const handler = createClickHandler()
          clickHandlers.set(el, handler)
          el.addEventListener('click', handler, true)
        }
      } else if (arg === 'hide' || modifiers.hide) {
        el.style.display = 'none'
      }
    }
  },
  
  unmounted(el: HTMLElement) {
    // 组件卸载时清理事件监听器，防止内存泄漏
    cleanupClickHandler(el)
  }
}

export default permissionDirective
