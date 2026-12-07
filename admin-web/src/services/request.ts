import {ElNotification} from 'element-plus'
import {useLoadingStore} from '@/stores/loading'

// API基础配置
const API_BASE_URL = '/api'

// 标记是否正在跳转到登录页，避免重复跳转
let isRedirectingToLogin = false

// 请求配置类型
interface RequestOptions {
    headers?: Record<string, string>
    params?: Record<string, any>
    timeout?: number
}

// 自定义请求错误类
export class RequestError extends Error {
    constructor(
        message: string,
        public statusCode?: number,
        public businessCode?: number
    ) {
        super(message)
        this.name = 'RequestError'
    }
}

// 构建查询字符串
function buildQueryString(params: Record<string, any>): string {
    if (!params) return ''
    const queryParams = new URLSearchParams()
    for (const [key, value] of Object.entries(params)) {
        if (value !== undefined && value !== null && value !== '') {
            queryParams.append(key, String(value))
        }
    }
    return queryParams.toString()
}

// 获取loading store（延迟获取避免循环依赖）
let loadingStore: ReturnType<typeof useLoadingStore> | null = null
const getLoadingStore = () => {
    if (!loadingStore) {
        loadingStore = useLoadingStore()
    }
    return loadingStore
}

// 发送请求的通用方法
async function sendRequest<T>(
  url: string,
  method: string,
  data?: any,
  options: RequestOptions = {}
): Promise<T> {
    // 显示loading
    try {
        getLoadingStore().showLoading()
    } catch (e) {
        // 如果store还没初始化，忽略
    }
    
    const token = localStorage.getItem('token')

    // 构建完整URL
    let fullUrl = `${API_BASE_URL}${url}`

    // 构建请求头
    const headers: Record<string, string> = {
        'Content-Type': 'application/json',
        ...(token ? {'Authorization': `Bearer ${token}`} : {}),
        ...options.headers,
    }

    // 构建请求配置
    const requestConfig: RequestInit = {
        method,
        headers,
        credentials: 'include',
    }

    // 处理请求数据
    if (data) {
        if (method === 'GET') {
            // GET请求：将数据作为查询参数
            const queryString = buildQueryString(data)
            if (queryString) {
                fullUrl += (url.includes('?') ? '&' : '?') + queryString
            }
        } else if (method === 'DELETE') {
            // DELETE请求：根据数据类型决定是作为查询参数还是请求体
            // 如果是数组，作为请求体；如果是对象，作为查询参数
            if (Array.isArray(data)) {
                // 数组作为请求体（批量删除）
                requestConfig.body = JSON.stringify(data)
            } else if (typeof data === 'object') {
                // 对象作为查询参数（单个删除）
                const queryString = buildQueryString(data)
                if (queryString) {
                    fullUrl += (url.includes('?') ? '&' : '?') + queryString
                }
            }
        } else {
            // POST/PUT请求：作为请求体
            requestConfig.body = JSON.stringify(data)
        }
    }

    // 处理options.params（优先级更高，会覆盖data中的同名参数）
    if (options.params) {
        const queryString = buildQueryString(options.params)
        if (queryString) {
            fullUrl += (url.includes('?') ? '&' : '?') + queryString
        }
    }

    try {
        const response = await fetch(fullUrl, requestConfig)
        
        // HTTP 状态码不是 200，直接拦截并提示
        if (!response.ok) {
            // 尝试解析后端返回的错误信息
            let errorMessage = ''
            try {
                const errorData = await response.json()
                errorMessage = errorData.message || errorData.msg || ''
            } catch (e) {
                // 解析失败时使用默认消息
            }

            if (response.status === 401) {
                // 未授权，清除token并跳转到登录页
                if (localStorage.getItem('token') && !isRedirectingToLogin) {
                    isRedirectingToLogin = true
                    localStorage.removeItem('token')
                    // 使用 setTimeout 避免在请求处理过程中立即跳转
                    setTimeout(() => {
                        window.location.href = '/login'
                        // 重置标记，允许后续跳转
                        setTimeout(() => {
                            isRedirectingToLogin = false
                        }, 1000)
                    }, 100)
                }
                ElNotification.error({
                    title: '未授权',
                    message: errorMessage || '请重新登录',
                    position: 'top-right',
                    duration: 3000
                })
            } else if (response.status === 403) {
                // 403 禁止访问（演示环境）
                ElNotification.warning({
                    title: '操作受限',
                    message: errorMessage || '您没有权限执行此操作',
                    position: 'top-right',
                    duration: 5000
                })
            } else {
                ElNotification.error({
                    title: '请求失败',
                    message: errorMessage || `HTTP状态码: ${response.status}`,
                    position: 'top-right',
                    duration: 3000
                })
            }
            // 抛出错误而不是返回 pending Promise
            throw new RequestError(errorMessage || `HTTP error: ${response.status}`, response.status)
        }

        const responseData = await response.json()
        
        // 业务状态码不是 200，直接拦截并提示
        if (responseData.code !== 200) {
            // 格式化时间戳
            const timestamp = responseData.timestamp 
                ? new Date(responseData.timestamp).toLocaleString('zh-CN', {
                    year: 'numeric',
                    month: '2-digit',
                    day: '2-digit',
                    hour: '2-digit',
                    minute: '2-digit',
                    second: '2-digit'
                  })
                : new Date().toLocaleString('zh-CN')
            
            const errorMessage = `${responseData.message || '请求失败'} (${timestamp})`
            ElNotification.error({
                title: '操作失败',
                message: errorMessage,
                position: 'top-right',
                duration: 3000
            })
            // 抛出错误而不是返回 pending Promise
            throw new RequestError(errorMessage, response.status, responseData.code)
        }

        // 只有 HTTP 200 且业务 code 200 才返回数据，继续执行业务
        return responseData.data
    } catch (error) {
        // 如果是自定义错误，直接抛出
        if (error instanceof RequestError) {
            throw error
        }
        // 如果是中止错误，直接抛出
        if (error instanceof Error && error.name === 'AbortError') {
            throw error
        }
        // 其他错误显示提示
        const message = error instanceof TypeError 
            ? '网络连接失败，请检查网络'
            : '请求失败，请稍后重试'
        ElNotification.error({
            title: '网络异常',
            message: message,
            position: 'top-right',
            duration: 3000
        })
        // 抛出错误而不是返回 pending Promise
        throw new RequestError(message)
    } finally {
        // 无论成功还是失败，都隐藏loading
        try {
            getLoadingStore().hideLoading()
        } catch (e) {
            // 如果store还没初始化，忽略
        }
    }
}

// GET请求
export async function get<T>(url: string, params?: Record<string, any>, options?: RequestOptions): Promise<T> {
    return sendRequest<T>(url, 'GET', params, options)
}

// POST请求
export async function post<T>(url: string, data?: any, options?: RequestOptions): Promise<T> {
    return sendRequest<T>(url, 'POST', data, options)
}

// PUT请求
export async function put<T>(url: string, data?: any, options?: RequestOptions): Promise<T> {
    return sendRequest<T>(url, 'PUT', data, options)
}

// DELETE请求
export async function del<T>(url: string, data?: any, options?: RequestOptions): Promise<T> {
    return sendRequest<T>(url, 'DELETE', data, options)
}

// PATCH请求
export async function patch<T>(url: string, data?: any, options?: RequestOptions): Promise<T> {
    return sendRequest<T>(url, 'PATCH', data, options)
}

// 导出所有请求方法
export default {
    get,
    post,
    put,
    patch,
    delete: del
}
