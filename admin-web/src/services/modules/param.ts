import { get, post, put, del } from '../request'

// 参数接口
export interface Param {
  id: string
  paramName: string
  paramKey: string
  paramValue: string
  status: string
  remark: string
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

// 参数管理API
export const paramApi = {
  // 获取参数列表
  getList: async (params: any): Promise<{ rows: Param[], total: number }> => {
    // 转换前端分页参数为后端Pageable格式
    const transformedParams: any = {
      page: params.pageNum ? params.pageNum - 1 : 0, // 后端page从0开始
      size: params.pageSize || 10,
    }
    
    // 只添加有值的参数
    if (params.name !== undefined && params.name !== '') {
      transformedParams.paramName = params.name
    }
    
    if (params.key !== undefined && params.key !== '') {
      transformedParams.paramKey = params.key
    }
    
    // 转换状态参数格式
    if (params.status !== undefined) {
      // 前端状态是数字（1=启用，0=禁用），后端状态是字符串（"0"=启用，"1"=禁用）
      transformedParams.status = params.status === 1 ? "0" : "1"
    }
    
    const response = await get<PageResponse<Param>>('/system/param/list', transformedParams)
    
    // 处理后端返回的分页格式（兼容 page.totalElements 和 totalElements 两种格式）
    const dataList = response.content || response.rows || []
    const totalCount = response.page?.totalElements || response.totalElements || response.total || 0
    
    return { rows: dataList, total: totalCount }
  },

  // 保存参数
  save: async (param: any): Promise<Param> => {
    return post<Param>('/system/param/save', param)
  },

  // 删除参数 - 后端期望paramId作为查询参数
  delete: async (paramId: string): Promise<void> => {
    return del<void>('/system/param/delete', { paramId })
  }
}
