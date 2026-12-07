import { get } from '@/services/request'

// 用户数据类型
export interface UserData {
  id: string
  name: string
  age: number
  department: string
  position: string
  city: string
  status: string
  salary: number
  phone: string
  email: string
  joinDate: string
  address: string
  performance: number
}

// 分页响应类型
export interface PageResponse<T> {
  rows?: T[]
  total?: number
  content?: T[]  // 后端分页格式
  totalElements?: number  // 后端分页格式
  page?: {
    totalElements?: number
    totalPages?: number
    size?: number
    number?: number
  }
}

// 虚拟滚动表格API
export const virtualScrollApi = {
  // 获取数据列表
  getList: async (params: {
    pageNum?: number
    pageSize?: number
    keyword?: string
    department?: string
    status?: string
  }): Promise<{ rows: UserData[]; total: number }> => {
    // 转换前端分页参数为后端Pageable格式
    const transformedParams: any = {
      page: params.pageNum ? params.pageNum - 1 : 0, // 后端page从0开始
      size: params.pageSize || 100,
    }
    
    if (params.keyword) transformedParams.keyword = params.keyword
    if (params.department) transformedParams.department = params.department
    if (params.status) transformedParams.status = params.status
    
    const response = await get<PageResponse<UserData>>('/example/virtual-scroll/list', transformedParams)
    
    // 处理后端返回的分页格式（兼容 rows/total 和 content/page.totalElements 两种格式）
    const dataList = response.content || response.rows || []
    const totalCount = response.page?.totalElements || response.totalElements || response.total || 0
    
    return { rows: dataList, total: totalCount }
  },

  // 获取部门列表
  getDepartments: async (): Promise<string[]> => {
    const response = await get<string[]>('/example/virtual-scroll/departments')
    return response || []
  },

  // 获取状态列表
  getStatuses: async (): Promise<string[]> => {
    const response = await get<string[]>('/example/virtual-scroll/statuses')
    return response || []
  }
}
