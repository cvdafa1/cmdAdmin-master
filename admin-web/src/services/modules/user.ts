import { get, post, put, del, patch } from '../request'

// 用户接口
export interface User {
  id: string
  userName: string
  nickName: string
  email: string
  phonenumber: string
  sex: string
  avatar: string
  deptId: string
  roles: { id: string }[]
  posts: { id: string }[]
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

// 用户管理API - RESTful 风格
export const userApi = {
  // 获取用户列表
  getList: async (params: any): Promise<{ rows: User[], total: number }> => {
    // 转换前端分页参数为后端Pageable格式
    const transformedParams: any = {
      page: params.pageNum ? params.pageNum - 1 : 0, // 后端page从0开始
      size: params.pageSize || 10,
    }
    
    // 只添加有值的参数
    if (params.username !== undefined && params.username !== '') {
      transformedParams.userName = params.username
    }
    
    if (params.nickname !== undefined && params.nickname !== '') {
      transformedParams.nickName = params.nickname
    }
    
    // 转换状态参数格式
    if (params.status !== undefined && params.status !== '') {
      transformedParams.status = params.status
    }
    
    // 添加部门ID参数
    if (params.deptId !== undefined && params.deptId !== '') {
      transformedParams.deptId = params.deptId
    }
    
    // RESTful: GET /system/users
    const response = await get<PageResponse<User>>('/system/users', transformedParams)
    
    // 处理后端返回的分页格式
    const dataList = response.content || response.rows || []
    const totalCount = response.page?.totalElements || response.totalElements || response.total || 0
    
    return { rows: dataList, total: totalCount }
  },

  // 获取用户信息
  getInfo: async (userId: string): Promise<User> => {
    // RESTful: GET /system/users/{userId}
    return get<User>(`/system/users/${userId}`)
  },

  // 创建用户
  create: async (user: any): Promise<User> => {
    // RESTful: POST /system/users
    return post<User>('/system/users', user)
  },

  // 更新用户
  update: async (userId: string, user: any): Promise<User> => {
    // RESTful: PUT /system/users/{userId}
    return put<User>(`/system/users/${userId}`, user)
  },

  // 删除用户
  delete: async (userId: string): Promise<void> => {
    // RESTful: DELETE /system/users/{userId}
    return del<void>(`/system/users/${userId}`)
  },

  // 批量删除用户
  batchDelete: async (userIds: string[]): Promise<void> => {
    // RESTful: DELETE /system/users (body 中传递 ID 列表)
    return del<void>('/system/users', userIds)
  },

  // 更新用户状态
  updateStatus: async (userId: string, status: string): Promise<void> => {
    // RESTful: PATCH /system/users/{userId}/status
    return patch<void>(`/system/users/${userId}/status`, status)
  },

  // 根据角色ID获取用户列表（分页）
  getByRoleId: async (roleId: string, params?: { pageNum?: number, pageSize?: number }): Promise<{ rows: User[], total: number }> => {
    const queryParams: any = {
      roleId: roleId
    }
    if (params?.pageNum !== undefined) {
      queryParams.page = params.pageNum - 1 // 后端page从0开始
    }
    if (params?.pageSize !== undefined) {
      queryParams.size = params.pageSize
    }
    // RESTful: GET /system/users?roleId=xxx
    const response = await get<any>('/system/users', queryParams)

    const dataList = response.content || []
    const totalCount = response.page && response.page.totalElements !== undefined 
      ? response.page.totalElements 
      : 0
    
    return { rows: dataList, total: totalCount }
  },

  // 移除用户的角色
  removeRole: async (userId: string, roleId: string): Promise<void> => {
    // RESTful: DELETE /system/users/{userId}/roles/{roleId}
    return del<void>(`/system/users/${userId}/roles/${roleId}`)
  },

  // ========== 以下方法保持兼容旧代码 ==========
  
  // 保存用户（兼容旧代码，自动判断是新增还是修改）
  save: async (user: any): Promise<User> => {
    if (user.id) {
      return userApi.update(user.id, user)
    } else {
      return userApi.create(user)
    }
  },
}
