import { get, post, put, del, patch } from '../request'

// 角色接口
export interface Role {
  id: string
  roleName: string
  roleKey: string
  remark: string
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

// 角色管理API - RESTful 风格
export const roleApi = {
  // 获取角色列表（分页）
  getList: async (params: any): Promise<{ rows: Role[], total: number }> => {
    // 转换前端分页参数为后端Pageable格式
    const transformedParams: any = {
      page: params.pageNum ? params.pageNum - 1 : 0, // 后端page从0开始
      size: params.pageSize || 10,
    }
    
    // 只添加有值的参数
    if (params.name !== undefined && params.name !== '') {
      transformedParams.roleName = params.name
    }
    
    if (params.code !== undefined && params.code !== '') {
      transformedParams.roleKey = params.code
    }
    
    // 转换状态参数格式
    if (params.status !== undefined) {
      // 前端状态是数字（1=启用，0=禁用），后端状态是字符串（"0"=启用，"1"=禁用）
      transformedParams.status = params.status === 1 ? "0" : "1"
    }
    
    // RESTful: GET /system/roles
    const response = await get<PageResponse<Role>>('/system/roles', transformedParams)
    
    // 处理后端返回的分页格式（兼容 page.totalElements 和 totalElements 两种格式）
    const dataList = response.content || response.rows || []
    const totalCount = response.page?.totalElements || response.totalElements || response.total || 0
    
    return { rows: dataList, total: totalCount }
  },

  // 获取所有角色列表（不分页）
  getAll: async (params: any = {}): Promise<Role[]> => {
    const transformedParams: any = {}
    
    // 只添加有值的参数
    if (params.name !== undefined && params.name !== '') {
      transformedParams.roleName = params.name
    }
    
    if (params.code !== undefined && params.code !== '') {
      transformedParams.roleKey = params.code
    }
    
    // 转换状态参数格式
    if (params.status !== undefined) {
      transformedParams.status = params.status === 1 ? "0" : "1"
    }
    
    // RESTful: GET /system/roles
    const response = await get<Role[]>('/system/roles', transformedParams)
    return response || []
  },

  // 获取角色信息
  getInfo: async (roleId: string): Promise<Role> => {
    // RESTful: GET /system/roles/{roleId}
    return get<Role>(`/system/roles/${roleId}`)
  },

  // 创建角色
  create: async (role: any): Promise<Role> => {
    // RESTful: POST /system/roles
    return post<Role>('/system/roles', role)
  },

  // 更新角色
  update: async (roleId: string, role: any): Promise<Role> => {
    // RESTful: PUT /system/roles/{roleId}
    return put<Role>(`/system/roles/${roleId}`, role)
  },

  // 删除角色
  delete: async (roleId: string): Promise<void> => {
    // RESTful: DELETE /system/roles/{roleId}
    return del<void>(`/system/roles/${roleId}`)
  },

  // 批量删除角色
  batchDelete: async (roleIds: string[]): Promise<void> => {
    // RESTful: DELETE /system/roles (body 中传递 ID 列表)
    return del<void>('/system/roles', roleIds)
  },

  // 更新角色状态
  updateStatus: async (roleId: string, status: string): Promise<void> => {
    // RESTful: PATCH /system/roles/{roleId}/status
    return patch<void>(`/system/roles/${roleId}/status`, status)
  },

  // 获取角色菜单权限
  getMenu: async (roleId: string): Promise<string[]> => {
    // RESTful: GET /system/roles/{roleId}/menus
    return get<string[]>(`/system/roles/${roleId}/menus`)
  },

  // 保存角色菜单权限
  saveMenu: async (roleId: string, menuIds: string[]): Promise<void> => {
    // RESTful: PUT /system/roles/{roleId}/menus
    return put<void>(`/system/roles/${roleId}/menus`, { menuIds })
  },

  // 获取角色数据范围权限
  getDataScope: async (roleId: string): Promise<{ dataScope: string, deptIds: string[] }> => {
    // RESTful: GET /system/roles/{roleId}/dataScope
    return get<{ dataScope: string, deptIds: string[] }>(`/system/roles/${roleId}/dataScope`)
  },

  // 保存角色数据范围权限
  saveDataScope: async (roleId: string, dataScope: string, deptIds: string[]): Promise<void> => {
    // RESTful: PUT /system/roles/{roleId}/dataScope
    return put<void>(`/system/roles/${roleId}/dataScope`, { dataScope, deptIds })
  },

  // ========== 以下方法保持兼容旧代码 ==========

  // 保存角色（兼容旧代码，自动判断是新增还是修改）
  save: async (role: any): Promise<Role> => {
    if (role.id) {
      return roleApi.update(role.id, role)
    } else {
      return roleApi.create(role)
    }
  },
}
