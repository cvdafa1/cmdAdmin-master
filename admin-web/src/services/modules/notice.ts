import { get, post, put, del } from '../request'

// 通知接口
export interface Notice {
  id: string
  noticeTitle: string
  noticeContent: string
  noticeType: number
  status: string
  publisher: string
  publishTime: string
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

// 通知管理API
export const noticeApi = {
  // 获取通知列表
  getList: async (params: any): Promise<{ rows: Notice[], total: number }> => {
    // 转换前端分页参数为后端Pageable格式
    const transformedParams: any = {
      page: params.pageNum ? params.pageNum - 1 : 0, // 后端page从0开始
      size: params.pageSize || 10,
    }
    
    // 只添加有值的参数
    if (params.title !== undefined && params.title !== '') {
      transformedParams.noticeTitle = params.title
    }
    
    if (params.type !== undefined) {
      transformedParams.noticeType = params.type
    }
    
    // 转换状态参数格式
    if (params.status !== undefined) {
      // 前端状态是数字（1=启用，0=禁用），后端状态是字符串（"0"=启用，"1"=禁用）
      transformedParams.status = params.status === 1 ? "0" : "1"
    }
    
    const response = await get<PageResponse<Notice>>('/system/notice/list', transformedParams)
    
    // 处理后端返回的分页格式（兼容 page.totalElements 和 totalElements 两种格式）
    const dataList = response.content || response.rows || []
    const totalCount = response.page?.totalElements || response.totalElements || response.total || 0
    
    return { rows: dataList, total: totalCount }
  },

  // 保存通知
  save: async (noticeData: any): Promise<Notice> => {
    return post<Notice>('/system/notice/save', noticeData)
  },

  // 删除通知 - 后端期望noticeId作为查询参数
  delete: async (noticeId: string): Promise<void> => {
    return del<void>('/system/notice/delete', { noticeId })
  }
}
