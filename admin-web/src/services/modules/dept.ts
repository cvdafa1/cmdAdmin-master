import { get, post, put, del } from '../request'

// 部门接口
export interface Dept {
  id: string
  deptName: string
  parentId: string
  orderNum: number
  leader: string
  phone: string
  email: string
  status: string
  createTime: string
  children?: Dept[]
}

// 部门管理API - RESTful 风格
export const deptApi = {
  // 获取部门列表
  getList: async (): Promise<Dept[]> => {
    // RESTful: GET /system/depts
    return get<Dept[]>('/system/depts')
  },

  // 根据部门ID获取部门信息
  getInfo: async (deptId: string): Promise<Dept> => {
    // RESTful: GET /system/depts/{deptId}
    return get<Dept>(`/system/depts/${deptId}`)
  },

  // 创建部门
  create: async (dept: any): Promise<Dept> => {
    // RESTful: POST /system/depts
    return post<Dept>('/system/depts', dept)
  },

  // 更新部门
  update: async (deptId: string, dept: any): Promise<Dept> => {
    // RESTful: PUT /system/depts/{deptId}
    return put<Dept>(`/system/depts/${deptId}`, dept)
  },

  // 删除部门
  delete: async (deptId: string): Promise<void> => {
    // RESTful: DELETE /system/depts/{deptId}
    return del<void>(`/system/depts/${deptId}`)
  },

  // 批量删除部门
  batchDelete: async (deptIds: string[]): Promise<void> => {
    // RESTful: DELETE /system/depts (body 中传递 ID 列表)
    return del<void>('/system/depts', deptIds)
  },

  // ========== 以下方法保持兼容旧代码 ==========

  // 保存部门（兼容旧代码，自动判断是新增还是修改）
  save: async (dept: any): Promise<Dept> => {
    if (dept.id) {
      return deptApi.update(dept.id, dept)
    } else {
      return deptApi.create(dept)
    }
  },
}
