import {defineStore} from 'pinia'
import {ref, computed} from 'vue'
import {userApi} from '@/services/modules/user'
import {roleApi} from '@/services/modules/role'
import {menuApi} from '@/services/modules/menu'
import {deptApi} from '@/services/modules/dept'
import {postApi} from '@/services/modules/post'
import {dictApi} from '@/services/modules/dict'
import {paramApi} from '@/services/modules/param'
import {noticeApi} from '@/services/modules/notice'
import {logApi} from '@/services/modules/log'
import {jobApi} from '@/services/modules/job'

// 用户
export interface User {
    id: string
    username: string
    nickname: string
    email: string
    phone: string
    sex: string
    avatar: string
    deptId: string
    roleIds: string[]
    postIds: string[]  // 岗位改为多选
    status: string
    password?: string
    createTime: string
}

// 角色
export interface Role {
    id: string
    name: string
    code: string
    remark: string
    status: string
    createTime: string
}

// 菜单
export interface Menu {
    id: string
    name: string
    path: string
    component: string
    icon: string
    parentId: string
    sort: number
    type: 'C' | 'M' | 'F'
    permission: string
    status: string
    children?: Menu[]
}

// 部门
export interface Dept {
    id: string
    name: string
    parentId: string
    sort: number
    leader: string
    phone: string
    email: string
    status: string
    children?: Dept[]
}

// 岗位
export interface Post {
    id: string
    name: string
    code: string
    sort: number
    status: string
    createTime: string
}

// 字典类型
export interface DictType {
    id: string
    name: string
    code: string
    status: string
    remark: string
    createTime: string
}

// 字典项
export interface DictData {
    id: string
    dictTypeId: string
    label: string
    value: string
    sort: number
    status: string
    remark: string
}

// 参数
export interface Param {
    id: string
    name: string
    key: string
    value: string
    status: string
    remark: string
    createTime: string
}

// 通知
export interface Notice {
    id: string
    title: string
    content: string
    type: number
    status: string
    publisher: string
    publishTime: string
    createTime: string
}

// 定时任务
export interface Job {
    id: string
    jobName: string
    jobGroup: string
    invokeTarget: string
    cronExpression: string
    misfirePolicy: string
    concurrent: string
    status: string
    remark: string
    createTime: string
}

// 日志
export interface LoginLog {
    id: string
    username: string
    ip: string
    location: string
    browser: string
    os: string
    status: number
    msg: string
    loginTime: string
}

export interface OperLog {
    id: string
    title: string
    method: string
    requestMethod: string
    operName: string
    operUrl: string
    operIp: string
    operLocation: string
    operParam: string
    jsonResult: string
    status: number
    errorMsg: string
    operTime: string
}

export interface ErrorLog {
    id: string
    username: string
    method: string
    requestUri: string
    exception: string
    params: string
    ip: string
    createTime: string
}

export const useSystemStore = defineStore('system', () => {
    // ========== 用户管理 ==========
    const userQuery = async (params: any) => {
        try {
            const response = await userApi.getList(params)
            // 检查response是否存在
            if (!response) {
                return {rows: [], total: 0}
            }

            // 处理后端返回的列表格式响应（兼容 content/totalElements 和 rows/total 两种格式）
            const responseData = response as any
            const dataList = responseData.content || responseData.rows || []
            const totalCount = responseData.totalElements || responseData.total || 0

            // 转换后端用户数据为前端格式
            const transformedRows = dataList.map((user: any) => ({
                id: user.id,
                username: user.userName, // 后端是 userName，前端是 username
                nickname: user.nickName, // 后端是 nickName，前端是 nickname
                email: user.email,
                phone: user.phonenumber, // 后端是 phonenumber，前端是 phone
                gender: user.sex === '0' ? 1 : user.sex === '1' ? 2 : 0, // 后端是 sex 字符串，前端是 gender 数字
                avatar: user.avatar,
                deptId: user.deptId,
                roleIds: user.roles ? user.roles.map((role: any) => role.id) : [], // 后端是 roles 列表，前端是 roleIds 列表
                postIds: user.posts ? user.posts.map((post: any) => post.id) : [], // 后端是 posts 列表，前端是 postIds 列表
                status: user.status, // 后端是 status 字符串，前端也是字符串
                createTime: user.createTime
            }))
            return {rows: transformedRows, total: totalCount || 0}
        } catch (error) {
            return {rows: [], total: 0}
        }
    }

    const userAdd = async (data: Partial<User>) => {
        try {
            // 转换前端用户数据为后端格式
            const transformedData = {
                userName: data.username, // 前端是 username，后端是 userName
                nickName: data.nickname, // 前端是 nickname，后端是 nickName
                email: data.email,
                phonenumber: data.phone, // 前端是 phone，后端是 phonenumber
                sex: data.sex === '0' ? '0' : data.sex === '1' ? '1' : '2', // 前端是 sex 字符串，后端是 sex 字符串
                avatar: data.avatar,
                deptId: data.deptId,
                status: data.status, // 前端是 status 数字，后端是 status 字符串
                posts: (data.postIds || []).map(postId => ({id: postId})), // 前端是 postIds 数组，后端是 posts 数组
                roles: (data.roleIds || []).map(roleId => ({id: roleId})) // 前端是 roleIds 数组，后端是 roles 数组
            }
            return await userApi.save(transformedData)
        } catch (error) {
            throw error
        }
    }

    const userUpdate = async (data: Partial<User>) => {
        try {
            // 转换前端用户数据为后端格式
            const transformedData: any = {
                id: data.id,
                userName: data.username, // 前端是 username，后端是 userName
                nickName: data.nickname, // 前端是 nickname，后端是 nickName
                email: data.email,
                phonenumber: data.phone, // 前端是 phone，后端是 phonenumber
                sex: data.sex, // 前端是 gender 数字，后端是 sex 字符串
                avatar: data.avatar,
                deptId: data.deptId,
                status: data.status, // 前端是 status 数字，后端是 status 字符串
                posts: (data.postIds || []).map(postId => ({id: postId})), // 前端是 postIds 数组，后端是 posts 数组
                roles: (data.roleIds || []).map(roleId => ({id: roleId})) // 前端是 roleIds 数组，后端是 roles 数组
            }
            // 只有在明确提供密码时才包含密码字段
            if (data.password !== undefined && data.password !== null && data.password !== '') {
                transformedData.password = data.password
            }
            return await userApi.save(transformedData)
        } catch (error) {
            throw error
        }
    }

    const userDelete = async (ids: string[]) => {
        try {
            for (const id of ids) {
                await userApi.delete(id)
            }
            return true
        } catch (error) {
            throw error
        }
    }

    const userGetInfo = async (userId: string) => {
        try {
            const user = await userApi.getInfo(userId)
            // 转换后端用户数据为前端格式
            return {
                id: user.id,
                username: user.userName,
                nickname: user.nickName,
                email: user.email,
                phone: user.phonenumber,
                sex: user.sex,
                avatar: user.avatar,
                deptId: user.deptId,
                roleIds: user.roles ? user.roles.map((role: any) => role.id) : [],
                postIds: user.posts ? user.posts.map((post: any) => post.id) : [],
                status: user.status, // 后端是 status 字符串，前端也是字符串
                createTime: user.createTime
            }
        } catch (error) {
            throw error
        }
    }

    // 根据角色ID获取用户列表（分页）
    const getUsersByRole = async (roleId: string, params: { pageNum: number, pageSize: number }) => {
        try {
            const response = await userApi.getByRoleId(roleId, params)
            // 检查response是否存在
            if (!response) {
                return {rows: [], total: 0}
            }

            // 处理后端返回的列表格式响应（兼容 content/totalElements 和 rows/total 两种格式）
            const responseData = response as any
            const dataList = responseData.content || responseData.rows || []
            const totalCount = responseData.totalElements || responseData.total || 0

            // API层已经处理好分页数据，直接转换用户数据格式
            const transformedRows = dataList.map((user: any) => ({
                id: user.id,
                username: user.userName,
                nickname: user.nickName,
                email: user.email,
                phone: user.phonenumber,
                gender: user.sex === '0' ? 1 : user.sex === '1' ? 2 : 0,
                avatar: user.avatar,
                deptId: user.deptId,
                deptName: user.dept?.deptName || '-',
                roleIds: user.roles ? user.roles.map((role: any) => role.id) : [],
                postIds: user.posts ? user.posts.map((post: any) => post.id) : [],
                status: user.status,
                createTime: user.createTime
            }))
            return {rows: transformedRows, total: totalCount || 0}
        } catch (error) {
            return {rows: [], total: 0}
        }
    }

    // ========== 角色管理 ==========
    const roles = ref<Role[]>([])

    const roleQuery = async (params: any) => {
        try {
            // 直接调用不分页接口获取所有角色
            const response = await roleApi.getAll(params)
            // 转换后端角色数据为前端格式
            const transformedRows = response.map((role: any) => ({
                id: role.id,
                name: role.roleName, // 后端是 roleName，前端是 name
                code: role.roleKey, // 后端是 roleKey，前端是 code
                remark: role.remark || role.description, // 后端可能是 remark 或 description，前端使用 remark
                status: role.status, // 后端是 status 字符串，前端是 status 数字
                createTime: role.createTime
            }))
            return {rows: transformedRows, total: transformedRows.length}
        } catch (error) {
            return {rows: [], total: 0}
        }
    }

    const roleAdd = async (data: Partial<Role>) => {
        try {
            // 转换前端角色数据为后端格式
            const transformedData = {
                roleName: data.name, // 前端是 name，后端是 roleName
                roleKey: data.code, // 前端是 code，后端是 roleKey
                remark: data.remark,
                status: data.status  // 前端是 status 字符串，后端是 status 字符串
            }
            return await roleApi.save(transformedData)
        } catch (error) {
            throw error
        }
    }

    const roleUpdate = async (data: Partial<Role>) => {
        try {
            // 转换前端角色数据为后端格式
            const transformedData = {
                id: data.id,
                roleName: data.name, // 前端是 name，后端是 roleName
                roleKey: data.code, // 前端是 code，后端是 roleKey
                remark: data.remark,
                status: data.status  // 前端是 status 数字，后端是 status 字符串
            }
            return await roleApi.save(transformedData)
        } catch (error) {
            throw error
        }
    }

    const roleDelete = async (ids: string[]) => {
        try {
            for (const id of ids) {
                await roleApi.delete(id)
            }
            return true
        } catch (error) {
            throw error
        }
    }

    // 获取角色菜单权限
    const roleGetMenu = async (roleId: string) => {
        try {
            return await roleApi.getMenu(roleId)
        } catch (error) {
            return []
        }
    }

    // 保存角色菜单权限
    const roleSaveMenu = async (roleId: string, menuIds: string[]) => {
        try {
            return await roleApi.saveMenu(roleId, menuIds)
        } catch (error) {
            throw error
        }
    }

    // 获取角色数据范围权限
    const roleGetDataScope = async (roleId: string) => {
        try {
            return await roleApi.getDataScope(roleId)
        } catch (error) {
            return { dataScope: '1', deptIds: [] }
        }
    }

    // 保存角色数据范围权限
    const roleSaveDataScope = async (roleId: string, dataScope: string, deptIds: string[]) => {
        try {
            return await roleApi.saveDataScope(roleId, dataScope, deptIds)
        } catch (error) {
            throw error
        }
    }

    // ========== 菜单管理 ==========
    const menus = ref<Menu[]>([])

    // 递归转换菜单数据
    const transformMenu = (menu: any): Menu => {
        return {
            id: menu.id,
            name: menu.menuName, // 后端是 menuName，前端是 name
            path: menu.path,
            component: menu.component,
            icon: menu.icon,
            parentId: menu.parentId,
            sort: menu.orderNum, // 后端是 orderNum，前端是 sort
            type: menu.menuType as 'C' | 'M' | 'F', // 后端是 menuType，前端是 type
            permission: menu.perms, // 后端是 perms，前端是 permission
            status: menu.status, // 后端是 status 字符串，前端是 status 字符串
            children: menu.children ? menu.children.map((child: any) => transformMenu(child)) : []
        }
    }

    const menuQuery = async (userId?: string) => {
        try {
            if (userId) {
                const menuList = await menuApi.getByUserId(userId)
                // 转换后端菜单数据为前端格式
                const transformedMenuList = menuList.map((menu: any) => transformMenu(menu))
                return {rows: transformedMenuList, total: transformedMenuList.length}
            } else {
                const menuList = await menuApi.getAll()
                // 转换后端菜单数据为前端格式
                const transformedMenuList = menuList.map((menu: any) => transformMenu(menu))
                return {rows: transformedMenuList, total: transformedMenuList.length}
            }
        } catch (error) {
            return {rows: [], total: 0}
        }
    }

    // 统一保存菜单方法（新增/更新）
    const saveMenu = async (data: Partial<Menu>) => {
        try {
            // 转换前端菜单数据为后端格式，传递全部字段
            const transformedData: any = {
                id: data.id || null,
                menuName: data.name || '', // 前端是 name，后端是 menuName
                menuType: data.type || 'C', // 前端是 type，后端是 menuType
                parentId: data.parentId || null,
                path: data.path || null,
                component: data.component || null,
                icon: data.icon || null,
                orderNum: data.sort || 0,
                perms: data.permission || null,
                status: data.status , // 前端是 status 数字，后端是 status 字符串
                visible: '0', // 默认显示
                isFrame: false,
                isCache: false
            }

            return await menuApi.save(transformedData)
        } catch (error) {
            throw error
        }
    }

    const menuDelete = async (ids: string[]) => {
        try {
            for (const id of ids) {
                await menuApi.delete(id)
            }
            return true
        } catch (error) {
            throw error
        }
    }

    // ========== 部门管理 ==========
    const depts = ref<Dept[]>([])

    const transformDeptData = (deptList: any[]): any[] => {
        return deptList.map(dept => {
            const transformedDept = {
                id: dept.id,
                name: dept.deptName, // 后端是 deptName，前端是 name
                parentId: dept.parentId,
                sort: dept.orderNum,
                leader: dept.leader,
                phone: dept.phone,
                email: dept.email,
                status: dept.status, // 保持字符串类型
                children: dept.children ? transformDeptData(dept.children) : []
            }
            return transformedDept
        })
    }

    const deptQuery = async () => {
        try {
            const deptList = await deptApi.getList()
            const transformedDeptList = transformDeptData(deptList)
            return {rows: transformedDeptList, total: transformedDeptList.length}
        } catch (error) {
            return {rows: [], total: 0}
        }
    }

    const deptAdd = async (data: Partial<Dept>) => {
        try {
            // 转换前端部门数据为后端格式
            const transformedData = {
                deptName: data.name, // 前端是 name，后端是 deptName
                parentId: data.parentId,
                orderNum: data.sort,
                leader: data.leader,
                phone: data.phone,
                email: data.email,
                status: data.status  // 前端是 status 字符串，后端是 status 字符串
            }
            return await deptApi.save(transformedData)
        } catch (error) {
            throw error
        }
    }

    const deptUpdate = async (data: Partial<Dept>) => {
        try {
            // 转换前端部门数据为后端格式
            const transformedData = {
                id: data.id,
                deptName: data.name, // 前端是 name，后端是 deptName
                parentId: data.parentId,
                orderNum: data.sort,
                leader: data.leader,
                phone: data.phone,
                email: data.email,
                status: data.status  // 前端是 status 字符串，后端是 status 字符串
            }
            return await deptApi.save(transformedData)
        } catch (error) {
            throw error
        }
    }

    const deptDelete = async (ids: string[]) => {
        try {
            for (const id of ids) {
                await deptApi.delete(id)
            }
            return true
        } catch (error) {
            throw error
        }
    }

    // ========== 岗位管理 ==========
    const posts = ref<Post[]>([])

    const postQuery = async (params: any) => {
        try {
            const response = await postApi.getList(params)
            // 检查response是否存在
            if (!response) {
                return {rows: [], total: 0}
            }

            // 处理后端返回的列表格式响应（兼容 content/totalElements 和 rows/total 两种格式）
            const dataList = (response as any).content || response.rows || []
            const totalCount = (response as any).totalElements || response.total || 0

            // 检查数据列表是否存在
            if (!dataList) {
                return {rows: [], total: 0}
            }

            // 转换后端岗位数据为前端格式
            // 后端: "0"=启用, "1"=禁用
            // 前端开关: "0"=启用(开), "1"=禁用(关)
            const transformedRows = dataList.map((post: any) => ({
                id: post.id,
                name: post.postName, // 后端是 postName，前端是 name
                code: post.postCode, // 后端是 postCode，前端是 code
                sort: post.postSort, // 后端是 postSort，前端是 sort
                status: post.status === '0' ? '0' : '1', // 保持字符串格式
                createTime: post.createTime
            }))
            return {rows: transformedRows, total: totalCount || 0}
        } catch (error) {
            return {rows: [], total: 0}
        }
    }

    const postAdd = async (data: Partial<Post>) => {
        try {
            // 转换前端岗位数据为后端格式，只包含非 null 的字段
            // 前端状态是字符串 "0" 或 "1"，后端也是字符串 "0" 或 "1"
            const transformedData: any = {
                postName: data.name, // 前端是 name，后端是 postName
                postCode: data.code, // 前端是 code，后端是 postCode
                status: data.status  // 前端是 status 字符串，后端也是 status 字符串
            }

            // 只添加非 null 的字段
            if (data.sort !== null && data.sort !== undefined) {
                transformedData.postSort = data.sort
            }

            return await postApi.save(transformedData)
        } catch (error) {
            throw error
        }
    }

    const postUpdate = async (data: Partial<Post>) => {
        try {
            // 转换前端岗位数据为后端格式，只包含非 null 的字段
            // 前端状态是字符串 "0" 或 "1"，后端也是字符串 "0" 或 "1"
            const transformedData: any = {
                id: data.id,
                postName: data.name, // 前端是 name，后端是 postName
                postCode: data.code, // 前端是 code，后端是 postCode
                status: data.status  // 前端是 status 字符串，后端也是 status 字符串
            }

            // 只添加非 null 的字段
            if (data.sort !== null && data.sort !== undefined) {
                transformedData.postSort = data.sort
            }

            return await postApi.save(transformedData)
        } catch (error) {
            throw error
        }
    }

    const postDelete = async (ids: string[]) => {
        try {
            for (const id of ids) {
                await postApi.delete(id)
            }
            return true
        } catch (error) {
            throw error
        }
    }

    // ========== 字典管理 ==========
    const dictTypes = ref<DictType[]>([])
    const dictDatas = ref<DictData[]>([])

    const dictTypeQuery = async (params: any) => {
        try {
            const response = await dictApi.type.getList(params)
            // 检查response是否存在
            if (!response) {
                return {rows: [], total: 0}
            }

            // 处理后端返回的列表格式响应（兼容 content/totalElements 和 rows/total 两种格式）
            const dataList = (response as any).content || response.rows || []
            const totalCount = (response as any).totalElements || response.total || 0

            // 检查数据列表是否存在
            if (!dataList) {
                return {rows: [], total: 0}
            }

            // 转换后端字典类型数据为前端格式
            // 后端: "0"=启用, "1"=禁用
            // 前端: "0"=启用, "1"=禁用
            const transformedRows = dataList.map((dictType: any) => ({
                id: dictType.id,
                name: dictType.dictName, // 后端是 dictName，前端是 name
                code: dictType.dictType, // 后端是 dictType，前端是 code
                status: dictType.status === '0' ? '0' : '1', // 保持字符串格式
                remark: dictType.remark,
                createTime: dictType.createTime
            }))
            return {rows: transformedRows, total: totalCount || 0}
        } catch (error) {
            return {rows: [], total: 0}
        }
    }

    const dictDataQuery = async (params: any) => {
        try {
            const dictDataList = await dictApi.item.getListByTypeId(params.dictTypeId)
            // 检查dictDataList是否存在
            if (!dictDataList) {
                return {rows: [], total: 0}
            }
            // 转换后端字典项数据为前端格式
            // 后端: "0"=启用, "1"=禁用
            // 前端: "0"=启用, "1"=禁用
            const transformedRows = dictDataList.map((dictData: any) => ({
                id: dictData.id,
                dictTypeId: dictData.dictTypeId,
                label: dictData.dictLabel, // 后端是 dictLabel，前端是 label
                value: dictData.dictValue, // 后端是 dictValue，前端是 value
                sort: dictData.sortOrder, // 后端是 sortOrder，前端是 sort
                status: dictData.status === '0' ? '0' : '1', // 保持字符串格式
                remark: dictData.remark
            }))
            return {rows: transformedRows, total: transformedRows.length}
        } catch (error) {
            return {rows: [], total: 0}
        }
    }

    const dictTypeAdd = async (data: Partial<DictType>) => {
        try {
            // 转换前端字典类型数据为后端格式
            const transformedData = {
                dictName: data.name, // 前端是 name，后端是 dictName
                dictType: data.code, // 前端是 code，后端是 dictType
                status: data.status , // 前端是 status 数字，后端是 status 字符串
                remark: data.remark
            }
            return await dictApi.type.save(transformedData)
        } catch (error) {
            throw error
        }
    }

    const dictTypeUpdate = async (data: Partial<DictType>) => {
        try {
            // 转换前端字典类型数据为后端格式
            const transformedData = {
                id: data.id,
                dictName: data.name, // 前端是 name，后端是 dictName
                dictType: data.code, // 前端是 code，后端是 dictType
                status: data.status , // 前端是 status 数字，后端是 status 字符串
                remark: data.remark
            }
            return await dictApi.type.save(transformedData)
        } catch (error) {
            throw error
        }
    }

    const dictDataAdd = async (data: Partial<DictData>) => {
        try {
            // 转换前端字典项数据为后端格式
            const transformedData = {
                dictTypeId: data.dictTypeId,
                dictLabel: data.label, // 前端是 label，后端是 dictLabel
                dictValue: data.value, // 前端是 value，后端是 dictValue
                sortOrder: data.sort, // 前端是 sort，后端是 sortOrder
                status: data.status , // 前端是 status 数字，后端是 status 字符串
                remark: data.remark
            }
            return await dictApi.item.save(transformedData)
        } catch (error) {
            throw error
        }
    }

    const dictDataUpdate = async (data: Partial<DictData>) => {
        try {
            // 转换前端字典项数据为后端格式
            const transformedData = {
                id: data.id,
                dictTypeId: data.dictTypeId,
                dictLabel: data.label, // 前端是 label，后端是 dictLabel
                dictValue: data.value, // 前端是 value，后端是 dictValue
                sortOrder: data.sort, // 前端是 sort，后端是 sortOrder
                status: data.status , // 前端是 status 数字，后端是 status 字符串
                remark: data.remark
            }
            return await dictApi.item.save(transformedData)
        } catch (error) {
            throw error
        }
    }

    const dictTypeDelete = async (ids: string[]) => {
        try {
            for (const id of ids) {
                await dictApi.type.delete(id)
            }
            return true
        } catch (error) {
            throw error
        }
    }

    const dictDataDelete = async (ids: string[]) => {
        try {
            for (const id of ids) {
                await dictApi.item.delete(id)
            }
            return true
        } catch (error) {
            throw error
        }
    }

    // ========== 参数管理 ==========
    const params = ref<Param[]>([])

    const paramQuery = async (paramsQuery: any) => {
        try {
            const response = await paramApi.getList(paramsQuery)
            // 检查response是否存在
            if (!response) {
                return {rows: [], total: 0}
            }

            // 处理后端返回的列表格式响应（兼容 content/totalElements 和 rows/total 两种格式）
            const dataList = (response as any).content || response.rows || []
            const totalCount = (response as any).totalElements || response.total || 0

            // 转换后端参数数据为前端格式
            const transformedRows = dataList.map((param: any) => ({
                id: param.id,
                name: param.paramName, // 后端是 paramName，前端是 name
                key: param.paramKey, // 后端是 paramKey，前端是 key
                value: param.paramValue, // 后端是 paramValue，前端是 value
                status: param.status === '0' ? 1 : 0, // 后端是 status 字符串，前端是 status 数字
                remark: param.remark,
                createTime: param.createTime
            }))
            return {rows: transformedRows, total: totalCount}
        } catch (error) {
            return {rows: [], total: 0}
        }
    }

    const paramAdd = async (data: Partial<Param>) => {
        try {
            // 转换前端参数数据为后端格式
            const transformedData = {
                paramName: data.name, // 前端是 name，后端是 paramName
                paramKey: data.key, // 前端是 key，后端是 paramKey
                paramValue: data.value, // 前端是 value，后端是 paramValue
                status: data.status , // 前端是 status 数字，后端是 status 字符串
                remark: data.remark
            }
            return await paramApi.save(transformedData)
        } catch (error) {
            throw error
        }
    }

    const paramUpdate = async (data: Partial<Param>) => {
        try {
            // 对于更新操作，确保id存在
            if (!data.id) {
                throw new Error('Param id is required for update')
            }
            // 转换前端参数数据为后端格式，只转换存在的字段
            const transformedData: any = {
                id: data.id
            }
            // 只添加存在的字段
            if (data.name !== undefined) {
                transformedData.paramName = data.name // 前端是 name，后端是 paramName
            }
            if (data.key !== undefined) {
                transformedData.paramKey = data.key // 前端是 key，后端是 paramKey
            }
            if (data.value !== undefined) {
                transformedData.paramValue = data.value // 前端是 value，后端是 paramValue
            }
            if (data.status !== undefined) {
                transformedData.status = data.status  // 前端是 status 数字，后端是 status 字符串
            }
            if (data.remark !== undefined) {
                transformedData.remark = data.remark
            }
            const result = await paramApi.save(transformedData)
            return result
        } catch (error) {
            throw error
        }
    }

    const paramDelete = async (ids: string[]) => {
        try {
            for (const id of ids) {
                await paramApi.delete(id)
            }
            return true
        } catch (error) {
            throw error
        }
    }

    // ========== 通知公告 ==========
    const notices = ref<Notice[]>([])

    const noticeQuery = async (params: any) => {
        try {
            const response = await noticeApi.getList(params)
            // 检查response是否存在
            if (!response) {
                return {rows: [], total: 0}
            }

            // 处理后端返回的列表格式响应（兼容 content/totalElements 和 rows/total 两种格式）
            const dataList = (response as any).content || response.rows || []
            const totalCount = (response as any).totalElements || response.total || 0

            // 检查数据列表是否存在
            if (!dataList) {
                return {rows: [], total: 0}
            }

            // 转换后端通知数据为前端格式
            const transformedRows = dataList.map((notice: any) => ({
                id: notice.id,
                title: notice.noticeTitle, // 后端是 noticeTitle，前端是 title
                content: notice.noticeContent, // 后端是 noticeContent，前端是 content
                type: notice.noticeType, // 后端是 noticeType，前端是 type
                status: notice.status === '0' ? 1 : 0, // 后端是 status 字符串，前端是 status 数字
                publisher: notice.publisher,
                publishTime: notice.publishTime,
                createTime: notice.createTime
            }))
            return {rows: transformedRows, total: totalCount || 0}
        } catch (error) {
            return {rows: [], total: 0}
        }
    }

    const noticeAdd = async (data: Partial<Notice>) => {
        try {
            // 转换前端通知数据为后端格式
            const transformedData = {
                noticeTitle: data.title, // 前端是 title，后端是 noticeTitle
                noticeContent: data.content, // 前端是 content，后端是 noticeContent
                noticeType: data.type, // 前端是 type，后端是 noticeType
                status: data.status , // 前端是 status 数字，后端是 status 字符串
                publisher: data.publisher,
                publishTime: data.publishTime
            }
            return await noticeApi.save(transformedData)
        } catch (error) {
            throw error
        }
    }

    const noticeUpdate = async (data: Partial<Notice>) => {
        try {
            // 对于更新操作，确保id存在
            if (!data.id) {
                throw new Error('Notice id is required for update')
            }
            // 转换前端通知数据为后端格式
            const transformedData = {
                id: data.id,
                noticeTitle: data.title, // 前端是 title，后端是 noticeTitle
                noticeContent: data.content, // 前端是 content，后端是 noticeContent
                noticeType: data.type, // 前端是 type，后端是 noticeType
                status: data.status , // 前端是 status 数字，后端是 status 字符串
                publisher: data.publisher,
                publishTime: data.publishTime
            }
            return await noticeApi.save(transformedData)
        } catch (error) {
            throw error
        }
    }

    const noticeDelete = async (ids: string[]) => {
        try {
            for (const id of ids) {
                await noticeApi.delete(id)
            }
            return true
        } catch (error) {
            throw error
        }
    }

    // ========== 日志管理 ==========
    const loginLogs = ref<LoginLog[]>([])
    const operLogs = ref<OperLog[]>([])
    const errorLogs = ref<ErrorLog[]>([])

    const loginLogQuery = async (params: any) => {
        try {
            const response = await logApi.getLoginLogList(params)
            // 检查response是否存在
            if (!response) {
                return {rows: [], total: 0}
            }

            // response 现在已经是 { rows, total } 格式
            const dataList = response.rows || []

            // 转换后端登录日志数据为前端格式
            const transformedRows = dataList.map((loginLog: any) => ({
                id: loginLog.id,
                username: loginLog.userName, // 后端是 userName，前端是 username
                ip: loginLog.loginIp, // 后端是 loginIp，前端是 ip
                location: loginLog.loginLocation, // 后端是 loginLocation，前端是 location
                browser: loginLog.browser,
                os: loginLog.os,
                status: loginLog.status === '0' ? 1 : 0, // 后端是 status 字符串，前端是 status 数字
                msg: loginLog.msg,
                loginTime: loginLog.loginTime
            }))
            return {rows: transformedRows, total: response.total || 0}
        } catch (error) {
            return {rows: [], total: 0}
        }
    }

    const operLogQuery = async (params: any) => {
        try {
            const response = await logApi.getOperLogList(params)
            // 检查response是否存在
            if (!response) {
                return {rows: [], total: 0}
            }

            // response 现在已经是 { rows, total } 格式
            const dataList = response.rows || []

            // 转换后端操作日志数据为前端格式
            const transformedRows = dataList.map((operLog: any) => ({
                id: operLog.id,
                title: operLog.title,
                method: operLog.method,
                requestMethod: operLog.requestMethod,
                operName: operLog.operName,
                operUrl: operLog.operUrl,
                operIp: operLog.operIp,
                operLocation: operLog.operLocation,
                operParam: operLog.operParam,
                jsonResult: operLog.jsonResult,
                status: operLog.status === '0' ? 1 : 0, // 后端是 status 字符串，前端是 status 数字
                errorMsg: operLog.errorMsg,
                operTime: operLog.operTime
            }))
            return {rows: transformedRows, total: response.total || 0}
        } catch (error) {
            return {rows: [], total: 0}
        }
    }

    const errorLogQuery = async (params: any) => {
        try {
            const response = await logApi.getErrorLogList(params)
            // 检查response是否存在
            if (!response) {
                return {rows: [], total: 0}
            }

            // response 现在已经是 { rows, total } 格式
            const dataList = response.rows || []

            // 转换后端错误日志数据为前端格式
            const transformedRows = dataList.map((errorLog: any) => ({
                id: errorLog.id,
                username: errorLog.userName || errorLog.username || errorLog.operName || '-', // 兼容多种字段名
                method: errorLog.method || errorLog.requestMethod || '-',
                requestUri: errorLog.requestUri || errorLog.operUrl || '-',
                exception: errorLog.exception || errorLog.exceptionType || errorLog.errorType || errorLog.errorMsg || '-',
                params: errorLog.params || errorLog.operParam,
                ip: errorLog.ip || errorLog.operIp || '-',
                createTime: errorLog.createTime || errorLog.operTime
            }))
            return {rows: transformedRows, total: response.total || 0}
        } catch (error) {
            return {rows: [], total: 0}
        }
    }

    const loginLogDelete = async (ids: string[]) => {
        try {
            await logApi.deleteLoginLog(ids)
            return true
        } catch (error) {
            throw error
        }
    }

    const operLogDelete = async (ids: string[]) => {
        try {
            await logApi.deleteOperLog(ids)
            return true
        } catch (error) {
            throw error
        }
    }

    const errorLogDelete = async (ids: string[]) => {
        try {
            await logApi.deleteErrorLog(ids)
            return true
        } catch (error) {
            throw error
        }
    }

    // 定时任务
    const jobQuery = async (params: any) => {
        try {
            const res = await jobApi.getList(params)
            return res
        } catch (error) {
            throw error
        }
    }

    const jobAdd = async (data: Partial<Job>) => {
        try {
            const res = await jobApi.add(data)
            return res
        } catch (error) {
            throw error
        }
    }

    const jobUpdate = async (data: Partial<Job>) => {
        try {
            const res = await jobApi.update(data)
            return res
        } catch (error) {
            throw error
        }
    }

    const jobDelete = async (ids: string[]) => {
        try {
            await Promise.all(ids.map(id => jobApi.delete(id)))
            return true
        } catch (error) {
            throw error
        }
    }

    const jobPause = async (id: string) => {
        try {
            await jobApi.pause(id)
            return true
        } catch (error) {
            throw error
        }
    }

    const jobResume = async (id: string) => {
        try {
            await jobApi.resume(id)
            return true
        } catch (error) {
            throw error
        }
    }

    const jobExecute = async (id: string) => {
        try {
            await jobApi.run(id)
            return true
        } catch (error) {
            throw error
        }
    }

    return {
        // 用户
        userQuery,
        userAdd,
        userUpdate,
        userDelete,
        userGetInfo,
        getUsersByRole,
        // 角色
        roleQuery,
        roleAdd,
        roleUpdate,
        roleDelete,
        roleGetMenu,
        roleSaveMenu,
        roleGetDataScope,
        roleSaveDataScope,
        // 菜单
        menuQuery,
        saveMenu,
        menuDelete,
        // 部门
        deptQuery,
        deptAdd,
        deptUpdate,
        deptDelete,
        // 岗位
        postQuery,
        postAdd,
        postUpdate,
        postDelete,
        // 字典
        dictTypeQuery,
        dictDataQuery,
        dictTypeAdd,
        dictTypeUpdate,
        dictDataAdd,
        dictDataUpdate,
        dictTypeDelete,
        dictDataDelete,
        // 参数
        paramQuery,
        paramAdd,
        paramUpdate,
        paramDelete,
        // 通知
        noticeQuery,
        noticeAdd,
        noticeUpdate,
        noticeDelete,
        // 日志
        loginLogQuery,
        operLogQuery,
        errorLogQuery,
        loginLogDelete,
        operLogDelete,
        errorLogDelete,
        // 定时任务
        jobQuery,
        jobAdd,
        jobUpdate,
        jobDelete,
        jobPause,
        jobResume,
        jobExecute
    }
})
