import { get, post, put, del } from '@/services/request'

// 表格数据类型
export interface LuckysheetData {
  id?: string
  sheetName: string
  sheetData: string  // JSON字符串
  description?: string
  createBy?: string
  createTime?: string
  updateBy?: string
  updateTime?: string
  remark?: string
}

// Spring Data Page 响应类型
interface PageResponse<T> {
  content?: T[]
  totalElements?: number
  totalPages?: number
  size?: number
  number?: number
}

// Luckysheet API
export const luckysheetApi = {
  // 获取表格列表（分页）
  getList: async (params: {
    pageNum?: number
    pageSize?: number
    keyword?: string
  }): Promise<{ rows: LuckysheetData[]; total: number }> => {
    const response = await get<PageResponse<LuckysheetData>>('/example/luckysheet/list', {
      pageNum: params.pageNum || 1,
      pageSize: params.pageSize || 10,
      keyword: params.keyword
    })
    return { rows: response.content || [], total: response.totalElements || 0 }
  },

  // 获取所有表格
  getAll: async (): Promise<LuckysheetData[]> => {
    const response = await get<LuckysheetData[]>('/example/luckysheet/all')
    return response || []
  },

  // 根据ID获取表格
  getById: async (id: string): Promise<LuckysheetData> => {
    const response = await get<LuckysheetData>(`/example/luckysheet/${id}`)
    return response
  },

  // 保存表格
  save: async (data: LuckysheetData): Promise<LuckysheetData> => {
    const response = await post<LuckysheetData>('/example/luckysheet/save', data)
    return response
  },

  // 更新表格
  update: async (id: string, data: LuckysheetData): Promise<LuckysheetData> => {
    const response = await put<LuckysheetData>(`/example/luckysheet/update/${id}`, data)
    return response
  },

  // 删除表格
  delete: async (id: string): Promise<void> => {
    await del(`/example/luckysheet/delete/${id}`)
  },

  // 批量删除表格
  deleteBatch: async (ids: string[]): Promise<void> => {
    await del('/example/luckysheet/delete', ids)
  }
}
