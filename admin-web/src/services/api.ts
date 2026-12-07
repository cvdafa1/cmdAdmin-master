import { UserInfo, LoginParams } from '@/stores/auth'
import { ElNotification } from 'element-plus'

// API基础配置
const API_BASE_URL = '/api'

// 响应类型
interface ApiResponse<T> {
  code: number
  message: string
  data: T
  timestamp?: number
}

// 分页响应类型
interface PageResponse<T> {
  rows: T[]
  total: number
  // 兼容Spring Data JPA格式
  content?: T[]
  totalElements?: number
}

// Spring Data JPA 分页响应类型
interface SpringPageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
  sort: any
  numberOfElements: number
  first: boolean
  last: boolean
}

// 转换 Spring Data JPA 分页响应为前端分页响应
function transformPageResponse<T>(response: SpringPageResponse<T>): PageResponse<T> {
  return {
    rows: response.content,
    total: response.totalElements
  }
}

// 格式化时间戳
function formatTimestamp(timestamp?: number): string {
  const date = timestamp ? new Date(timestamp) : new Date()
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

// 显示错误通知
function showErrorNotification(title: string, message: string, timestamp?: number) {
  const formattedTime = formatTimestamp(timestamp)
  const fullMessage = `${message} (${formattedTime})`
  ElNotification.error({
    title: title,
    message: fullMessage,
    position: 'top-right',
    duration: 3000
  })
}

// 请求方法
async function request<T>(url: string, options: RequestInit = {}, showError: boolean = true): Promise<T> {
  const token = localStorage.getItem('token')
  
  const headers = {
    'Content-Type': 'application/json',
    ...(token ? { 'Authorization': `Bearer ${token}` } : {}),
    ...options.headers,
  }

  try {
    const response = await fetch(`${API_BASE_URL}${url}`, {
      ...options,
      headers,
    })

    if (!response.ok) {
      // 尝试解析后端返回的错误信息
      let errorMessage = ''
      let timestamp: number | undefined
      try {
        const errorData = await response.json()
        errorMessage = errorData.message || errorData.msg || ''
        timestamp = errorData.timestamp
      } catch (e) {
        // 解析失败时使用默认消息
      }

      if (response.status === 401) {
        // 未授权，清除token并跳转到登录页
        if (localStorage.getItem('token')) {
          localStorage.removeItem('token')
          window.location.href = '/login'
        }
        if (showError) {
          showErrorNotification('未授权', errorMessage || '请重新登录', timestamp)
        }
      } else if (response.status === 403) {
        // 403 禁止访问
        if (showError) {
          const formattedTime = formatTimestamp(timestamp)
          const fullMessage = `${errorMessage || '您没有权限执行此操作'} (${formattedTime})`
          ElNotification.warning({
            title: '操作受限',
            message: fullMessage,
            position: 'top-right',
            duration: 5000
          })
        }
      } else {
        if (showError) {
          showErrorNotification('请求失败', errorMessage || `HTTP状态码: ${response.status}`, timestamp)
        }
      }
      throw new Error(errorMessage || `HTTP error! status: ${response.status}`)
    }

    const data: ApiResponse<T> = await response.json()
    
    if (data.code !== 200) {
      // 业务错误，显示提示
      if (showError) {
        showErrorNotification('操作失败', data.message || '请求失败', data.timestamp)
      }
      throw new Error(data.message || '请求失败')
    }

    return data.data
  } catch (error) {
    throw error
  }
}

// 认证相关API
export const authApi = {
  // 登录
  login: async (params: LoginParams) => {
    return request<{
      accessToken: string
      userInfo: UserInfo
      rememberMe: boolean
    }>('/auth/login', {
      method: 'POST',
      body: JSON.stringify(params),
    }, false) // 登录接口自己处理错误提示
  },

  // 获取验证码
  getCaptcha: async () => {
    return request<{
      captchaKey: string
      captchaImage: string
    }>('/auth/captcha', {
      method: 'GET',
    }, false) // 验证码接口不显示错误
  },

  // 获取用户信息
  getUserInfo: async () => {
    return request<UserInfo>('/auth/info', {
      method: 'GET',
    })
  },

  // 登出
  logout: async () => {
    return request<void>('/auth/logout', {
      method: 'POST',
    })
  },

  // 获取前端路由数据
  getRouters: async () => {
    return request<any[]>('/auth/routers', {
      method: 'GET',
    })
  },
}

// 监控相关API
export const monitorApi = {
  // 获取服务器信息
  getServerInfo: async () => {
    return request<any>('/system/monitor/info', {
      method: 'GET',
    })
  },

  // 获取服务器负载
  getServerLoad: async () => {
    return request<any>('/system/monitor/load', {
      method: 'GET',
    })
  },

  // 获取CPU负载
  getCpuLoad: async () => {
    return request<any>('/system/monitor/load/cpu', {
      method: 'GET',
    })
  },

  // 获取内存负载
  getMemoryLoad: async () => {
    return request<any>('/system/monitor/load/memory', {
      method: 'GET',
    })
  },

  // 获取磁盘负载
  getDiskLoad: async () => {
    return request<any>('/system/monitor/load/disk', {
      method: 'GET',
    })
  },
}

// 缓存相关API
export const cacheApi = {
  // 获取缓存列表
  getCacheList: async (pattern?: string) => {
    return request<any[]>('/system/cache/list' + (pattern ? `?pattern=${encodeURIComponent(pattern)}` : ''), {
      method: 'GET',
    })
  },

  // 获取缓存详情
  getCacheInfo: async (key: string) => {
    return request<any>(`/system/cache/info?key=${encodeURIComponent(key)}`, {
      method: 'GET',
    })
  },

  // 删除缓存
  deleteCache: async (key: string) => {
    return request<void>(`/system/cache/delete?key=${encodeURIComponent(key)}`, {
      method: 'DELETE',
    })
  },

  // 批量删除缓存
  batchDeleteCache: async (keys: string[]) => {
    return request<void>('/system/cache/batchDelete', {
      method: 'DELETE',
      body: JSON.stringify(keys),
    })
  },

  // 清空缓存
  clearCache: async () => {
    return request<void>('/system/cache/clear', {
      method: 'DELETE',
    })
  },
}

// 导出请求方法
export { request }
