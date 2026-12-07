import { get, post, put, del } from '../request'

// 菜单接口
export interface Menu {
  id: string
  menuName: string
  path: string
  component: string
  icon: string
  parentId: string
  orderNum: number
  menuType: string
  perms: string
  status: string
  createTime: string
  children?: Menu[]
}

// 按钮DTO
export interface ButtonDTO {
  id: string
  name: string
  permission: string
}

// 菜单树DTO（用于角色权限分配）
export interface MenuTreeDTO {
  id: string
  name: string
  type: string
  permission: string
  children?: MenuTreeDTO[]
  buttons?: ButtonDTO[]
}

// 菜单管理API - RESTful 风格
export const menuApi = {
  // 获取所有菜单
  getAll: async (): Promise<Menu[]> => {
    // RESTful: GET /system/menus
    return get<Menu[]>('/system/menus')
  },

  // 根据用户ID获取菜单
  getByUserId: async (userId: string): Promise<Menu[]> => {
    // RESTful: GET /system/menus?userId=xxx
    return get<Menu[]>('/system/menus', { userId })
  },

  // 根据菜单ID获取菜单信息
  getInfo: async (menuId: string): Promise<Menu> => {
    // RESTful: GET /system/menus/{menuId}
    return get<Menu>(`/system/menus/${menuId}`)
  },

  // 创建菜单
  create: async (menu: any): Promise<Menu> => {
    // RESTful: POST /system/menus
    return post<Menu>('/system/menus', menu)
  },

  // 更新菜单
  update: async (menuId: string, menu: any): Promise<Menu> => {
    // RESTful: PUT /system/menus/{menuId}
    return put<Menu>(`/system/menus/${menuId}`, menu)
  },

  // 删除菜单
  delete: async (menuId: string): Promise<void> => {
    // RESTful: DELETE /system/menus/{menuId}
    return del<void>(`/system/menus/${menuId}`)
  },

  // 批量删除菜单
  batchDelete: async (menuIds: string[]): Promise<void> => {
    // RESTful: DELETE /system/menus (body 中传递 ID 列表)
    return del<void>('/system/menus', menuIds)
  },

  // 获取菜单树（用于角色权限分配）- 按钮作为属性返回
  getTreeForRole: async (): Promise<MenuTreeDTO[]> => {
    // RESTful: GET /system/menus/tree/forRole
    return get<MenuTreeDTO[]>('/system/menus/tree/forRole')
  },

  // ========== 以下方法保持兼容旧代码 ==========

  // 保存菜单（兼容旧代码，自动判断是新增还是修改）
  save: async (menu: any): Promise<Menu> => {
    if (menu.id) {
      return menuApi.update(menu.id, menu)
    } else {
      return menuApi.create(menu)
    }
  },
}
