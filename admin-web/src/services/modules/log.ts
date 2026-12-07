import { get, post, put, del } from '../request'

// 登录日志接口
export interface LoginLog {
  id: string
  userName: string
  loginIp: string
  loginLocation: string
  browser: string
  os: string
  status: string
  msg: string
  loginTime: string
}

// 操作日志接口
export interface OperLog {
  id: string
  title: string
  method: string
  requestMethod: string
  operName: string
  operUrl: string
  operIp: string
  operLocation: string
  operParam: string
  jsonResult: string
  status: string
  errorMsg: string
  operTime: string
}

// 错误日志接口
export interface ErrorLog {
  id: string
  username: string
  method: string
  requestUri: string
  exception: string
  params: string
  ip: string
  createTime: string
}

// 分页响应类型
export interface PageResponse<T> {
  rows?: T[]
  total?: number
  content?: T[]  // 后端分页格式
  totalElements?: number  // 后端分页格式
  page?: {
    totalElements?: number
  }
}

// 日志管理API
export const logApi = {
  // 获取登录日志列表
  getLoginLogList: async (params: any): Promise<{ rows: LoginLog[], total: number }> => {
    // 转换前端分页参数为后端Pageable格式
    const transformedParams: any = {
      page: params.pageNum ? params.pageNum - 1 : 0, // 后端page从0开始
      size: params.pageSize || 10,
    }
    
    const response = await get<PageResponse<LoginLog> | LoginLog[]>('/system/log/login/list', transformedParams)
    
    // 登录日志返回的是数组，不是分页对象
    if (Array.isArray(response)) {
      return { rows: response, total: response.length }
    }
    
    // 处理后端返回的分页格式（兼容 page.totalElements 和 totalElements 两种格式）
    const dataList = response.content || response.rows || []
    const totalCount = response.page?.totalElements || response.totalElements || response.total || 0
    
    return { rows: dataList, total: totalCount }
  },

  // 获取操作日志列表
  getOperLogList: async (params: any): Promise<{ rows: OperLog[], total: number }> => {
    // 转换前端分页参数为后端Pageable格式
    const transformedParams: any = {
      page: params.pageNum ? params.pageNum - 1 : 0, // 后端page从0开始
      size: params.pageSize || 10,
    }
    
    const response = await get<PageResponse<OperLog> | OperLog[]>('/system/log/oper/list', transformedParams)
    
    // 操作日志返回的是数组，不是分页对象
    if (Array.isArray(response)) {
      return { rows: response, total: response.length }
    }
    
    // 处理后端返回的分页格式（兼容 page.totalElements 和 totalElements 两种格式）
    const dataList = response.content || response.rows || []
    const totalCount = response.page?.totalElements || response.totalElements || response.total || 0
    
    return { rows: dataList, total: totalCount }
  },

  // 获取错误日志列表
  getErrorLogList: async (params: any): Promise<{ rows: ErrorLog[], total: number }> => {
    // 转换前端分页参数为后端Pageable格式
    const transformedParams: any = {
      page: params.pageNum ? params.pageNum - 1 : 0, // 后端page从0开始
      size: params.pageSize || 10,
    }
    
    const response = await get<PageResponse<ErrorLog> | ErrorLog[]>('/system/log/exception/list', transformedParams)
    
    // 错误日志返回的是数组，不是分页对象
    if (Array.isArray(response)) {
      return { rows: response, total: response.length }
    }
    
    // 处理后端返回的分页格式（兼容 page.totalElements 和 totalElements 两种格式）
    const dataList = response.content || response.rows || []
    const totalCount = response.page?.totalElements || response.totalElements || response.total || 0
    
    return { rows: dataList, total: totalCount }
  },

  // 删除登录日志 - 后端期望ids数组作为请求体
  deleteLoginLog: async (ids: string[]): Promise<void> => {
    return del<void>('/system/log/login/batchDelete', ids)
  },

  // 删除操作日志 - 后端期望ids数组作为请求体
  deleteOperLog: async (ids: string[]): Promise<void> => {
    return del<void>('/system/log/oper/batchDelete', ids)
  },

  // 删除错误日志 - 后端期望ids数组作为请求体
  deleteErrorLog: async (ids: string[]): Promise<void> => {
    return del<void>('/system/log/exception/batchDelete', ids)
  }
}
