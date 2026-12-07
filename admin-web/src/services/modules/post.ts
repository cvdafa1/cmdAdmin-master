import { get, post, put, del, patch } from '../request'

// 岗位接口
export interface Post {
  id: string
  postName: string
  postCode: string
  postSort: number
  status: string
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

// 岗位管理API - RESTful 风格
export const postApi = {
  // 获取岗位列表
  getList: async (params: any): Promise<{ rows: Post[], total: number }> => {
    // 转换前端分页参数为后端Pageable格式
    const transformedParams: any = {
      page: params.pageNum ? params.pageNum - 1 : 0, // 后端page从0开始
      size: params.pageSize || 10,
    }
    
    // 只添加有值的参数
    if (params.name !== undefined && params.name !== '') {
      transformedParams.postName = params.name
    }
    
    if (params.code !== undefined && params.code !== '') {
      transformedParams.postCode = params.code
    }
    
    // 转换状态参数格式
    if (params.status !== undefined) {
      // 前端状态是数字（1=启用，0=禁用），后端状态是字符串（"0"=启用，"1"=禁用）
      transformedParams.status = params.status === 1 ? "0" : "1"
    }
    
    // RESTful: GET /system/posts
    const response = await get<PageResponse<Post>>('/system/posts', transformedParams)
    
    // 处理后端返回的分页格式（兼容 page.totalElements 和 totalElements 两种格式）
    let dataList = response.content || response.rows || []
    
    // 转换后端状态格式为前端格式
    // 后端: "0"=启用, "1"=禁用
    // 前端开关: "0"=启用(开), "1"=禁用(关)
    dataList = dataList.map((item: Post) => ({
      ...item,
      status: item.status === "0" ? "0" : "1"
    }))
    
    const totalCount = response.page?.totalElements || response.totalElements || response.total || 0
    
    return { rows: dataList, total: totalCount }
  },

  // 根据岗位ID获取岗位信息
  getInfo: async (postId: string): Promise<Post> => {
    // RESTful: GET /system/posts/{postId}
    return get<Post>(`/system/posts/${postId}`)
  },

  // 创建岗位
  create: async (postData: any): Promise<Post> => {
    // RESTful: POST /system/posts
    return post<Post>('/system/posts', postData)
  },

  // 更新岗位
  update: async (postId: string, postData: any): Promise<Post> => {
    // RESTful: PUT /system/posts/{postId}
    return put<Post>(`/system/posts/${postId}`, postData)
  },

  // 删除岗位
  delete: async (postId: string): Promise<void> => {
    // RESTful: DELETE /system/posts/{postId}
    return del<void>(`/system/posts/${postId}`)
  },

  // 批量删除岗位
  batchDelete: async (postIds: string[]): Promise<void> => {
    // RESTful: DELETE /system/posts (body 中传递 ID 列表)
    return del<void>('/system/posts', postIds)
  },

  // 更新岗位状态
  updateStatus: async (postId: string, status: string): Promise<void> => {
    // RESTful: PATCH /system/posts/{postId}/status
    return patch<void>(`/system/posts/${postId}/status`, status)
  },

  // ========== 以下方法保持兼容旧代码 ==========

  // 保存岗位（兼容旧代码，自动判断是新增还是修改）
  save: async (postData: any): Promise<Post> => {
    if (postData.id) {
      return postApi.update(postData.id, postData)
    } else {
      return postApi.create(postData)
    }
  },
}
