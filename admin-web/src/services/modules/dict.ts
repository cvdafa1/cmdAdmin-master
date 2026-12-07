import { get, post, put, del } from '../request'

// 字典类型接口
export interface DictType {
  id: string
  dictName: string
  dictType: string
  status: string
  sortOrder: number
  createBy: string
  createTime: string
  remark: string
}

// 字典数据接口
export interface DictData {
  id: string
  dictTypeId: string
  dictLabel: string
  dictValue: string
  status: string
  sortOrder: number
  isDefault: string
  createBy: string
  createTime: string
  remark: string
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

// 字典管理API
export const dictApi = {
  // 字典类型相关
  type: {
    // 获取字典类型列表
    getList: async (params: any): Promise<{ rows: DictType[], total: number }> => {
      // 转换前端分页参数为后端Pageable格式
      const transformedParams: any = {
        page: params.pageNum ? params.pageNum - 1 : 0, // 后端page从0开始
        size: params.pageSize || 10,
      }
      
      // 只添加有值的参数
      if (params.name !== undefined && params.name !== '') {
        transformedParams.dictName = params.name
      }
      
      if (params.code !== undefined && params.code !== '') {
        transformedParams.dictType = params.code
      }
      
      // 转换状态参数格式
      if (params.status !== undefined) {
        // 前端状态是数字（1=启用，0=禁用），后端状态是字符串（"0"=启用，"1"=禁用）
        transformedParams.status = params.status === 1 ? "0" : "1"
      }
      
      const response = await get<PageResponse<DictType>>('/system/dict/type/list', transformedParams)
      
      // 处理后端返回的分页格式（兼容 page.totalElements 和 totalElements 两种格式）
      const dataList = response.content || response.rows || []
      const totalCount = response.page?.totalElements || response.totalElements || response.total || 0
      
      return { rows: dataList, total: totalCount }
    },

    // 获取字典类型详情
    getInfo: async (dictTypeId: string): Promise<DictType> => {
      return get<DictType>('/system/dict/type/info', { dictTypeId })
    },

    // 保存字典类型
    save: async (dictType: Partial<DictType>): Promise<DictType> => {
      return post<DictType>('/system/dict/type/save', dictType)
    },

    // 删除字典类型 - 后端期望dictTypeId作为查询参数
    delete: async (dictTypeId: string): Promise<void> => {
      return del<void>('/system/dict/type/delete', { dictTypeId })
    },

    // 刷新字典类型缓存
    refreshCache: async (): Promise<void> => {
      return post<void>('/system/dict/type/refreshCache')
    },
  },

  // 字典数据相关
  item: {
    // 根据字典类型ID获取字典数据列表
    getListByTypeId: async (dictTypeId: string): Promise<DictData[]> => {
      return get<DictData[]>('/system/dict/item/list', { dictTypeId })
    },

    // 根据字典类型编码获取字典数据列表
    getListByType: async (dictType: string): Promise<DictData[]> => {
      return get<DictData[]>('/system/dict/item/listByType', { dictType })
    },

    // 获取字典数据详情
    getInfo: async (dictItemId: string): Promise<DictData> => {
      return get<DictData>('/system/dict/item/info', { dictItemId })
    },

    // 保存字典数据
    save: async (dictData: Partial<DictData>): Promise<DictData> => {
      return post<DictData>('/system/dict/item/save', dictData)
    },

    // 删除字典数据 - 后端期望dictItemId作为查询参数
    delete: async (dictItemId: string): Promise<void> => {
      return del<void>('/system/dict/item/delete', { dictItemId })
    },

    // 批量删除字典数据 - 后端期望ids作为请求体
    batchDelete: async (dictItemIds: string[]): Promise<void> => {
      return del<void>('/system/dict/item/batchDelete', dictItemIds)
    },

    // 根据字典类型编码和字典值获取字典标签
    getLabel: async (dictType: string, dictValue: string): Promise<string> => {
      return get<string>('/system/dict/item/getLabel', { dictType, dictValue })
    },

    // 刷新字典数据缓存
    refreshCache: async (dictType: string): Promise<void> => {
      return post<void>('/system/dict/item/refreshCache', {}, { params: { dictType } })
    },
  },
}
