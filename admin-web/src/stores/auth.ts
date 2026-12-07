import {defineStore} from 'pinia'
import {computed, ref} from 'vue'
import router from '@/router'
import {authApi} from '@/services/api'

export interface UserInfo {
  id: string
  username: string
  userName?: string
  nickName: string
  avatar: string
  email: string
  phonenumber?: string
  phone?: string
  sex?: string
  deptId: string
  roleIds?: string[]
  status: number
  roles?: any[]
  menus?: any[]
  permissions?: string[]
  createTime?: string
}

export interface LoginParams {
  username: string
  password: string
  captcha: string
  captchaKey: string
  rememberMe: boolean
}

// 使用 Vite 的 import.meta.glob 自动扫描所有视图组件
// 这样就不需要手动维护组件映射表了
const viewModules = import.meta.glob('../views/**/*.vue')

// 将文件路径转换为组件路径映射
// 例如: '../views/system/user/index.vue' -> 'system/user/index'
const viewComponents: Record<string, () => Promise<any>> = {}
for (const path in viewModules) {
  // 移除 '../views/' 前缀和 '.vue' 后缀
  const componentPath = path
    .replace(/^\.\.\/views\//, '')
    .replace(/\.vue$/, '')
  viewComponents[componentPath] = viewModules[path] as () => Promise<any>
}

// 从 localStorage 获取用户信息
const getUserInfoFromStorage = (): UserInfo | null => {
  const userInfoStr = localStorage.getItem('userInfo')
  if (userInfoStr) {
    try {
      return JSON.parse(userInfoStr)
    } catch (e) {
      return null
    }
  }
  return null
}

export const useAuthStore = defineStore('auth', () => {
  // State
  const token = ref<string>(localStorage.getItem('token') || '')
  const userInfo = ref<UserInfo | null>(getUserInfoFromStorage())
  const routers = ref<any[]>([])
  const loadingRouters = ref<boolean>(false)
  const routersLoaded = ref<boolean>(false)
  const rememberMe = ref<boolean>(localStorage.getItem('rememberMe') === 'true')

  // Getters
  const isLoggedIn = computed(() => !!token.value)

  // Actions
  const login = async (params: LoginParams): Promise<boolean> => {
    try {
      const response = await authApi.login(params)
      token.value = response.accessToken
      localStorage.setItem('token', token.value)
      userInfo.value = response.userInfo
      rememberMe.value = response.rememberMe || false

      // 保存用户信息到 localStorage
      if (userInfo.value) {
        localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
      }

      // 确保获取完整的用户信息
      if (!userInfo.value) {
        await getUserInfo()
      }

      // 获取前端路由数据并注册
      await getRouters()
      return true
    } catch (error) {
      // 将错误抛出，让调用方处理
      throw error
    }
  }

  const logout = async () => {
    try {
      await authApi.logout()
    } catch (error) {
      // Logout error handling
    } finally {
      token.value = ''
      userInfo.value = null
      routers.value = []
      loadingRouters.value = false
      routersLoaded.value = false
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      // 注意：不清除 rememberMe 相关数据，以便下次登录时恢复
    }
  }

  const getUserInfo = async () => {
    if (token.value && !userInfo.value) {
      try {
          userInfo.value = await authApi.getUserInfo()
        // 保存用户信息到 localStorage
        if (userInfo.value) {
          localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
        }
        // 获取前端路由数据
        await getRouters()
      } catch (error) {
        // Get user info error handling
      }
    }
    return userInfo.value
  }

  // 获取前端路由数据并注册
  const getRouters = async () => {
    if (!token.value) {
      // 如果没有token，直接返回
      return
    }

    // 防止重复加载
    if (loadingRouters.value) {
      return
    }

    // 如果已经加载过，直接返回
    if (routersLoaded.value && routers.value.length > 0) {
      return
    }

    loadingRouters.value = true

    try {
      // 1. 从后端获取路由数据
      const routerData = await authApi.getRouters()

      // 2. 添加仪表盘作为默认路由（排在第一位）
      const dashboardRouter = {
        path: 'dashboard',
        name: 'Dashboard',
        component: 'dashboard/index',
        meta: { title: '仪表盘', icon: 'dashboard' }
      }
      const routersWithDashboard = [dashboardRouter, ...routerData]

      // 3. 转换路由数据（处理component字段）
      const transformedRouters = transformRouterData(routersWithDashboard)

      // 4. 注册路由到router
      registerRouters(transformedRouters)

      // 5. 存储转换后的路由
      routers.value = transformedRouters
      routersLoaded.value = true

    } catch (error) {
      // 加载失败，重置加载状态
      routersLoaded.value = false
    } finally {
      loadingRouters.value = false
    }
  }

  // 转换路由数据：将component字符串转换为动态导入函数
  const transformRouterData = (routerData: any[]): any[] => {
    return routerData.map(router => {
      const transformedRouter = { ...router }

      // 处理component字段
      if (router.component) {
        // 移除开头的斜杠
        let componentPath = router.component.startsWith('/') ? router.component.substring(1) : router.component
        // 移除.vue扩展名（如果有）
        if (componentPath.endsWith('.vue')) {
          componentPath = componentPath.substring(0, componentPath.length - 4)
        }

        // 从预定义的组件映射中获取组件加载函数
        const componentLoader = viewComponents[componentPath]
        if (componentLoader) {
          transformedRouter.component = componentLoader
        } else {
          // 使用空组件作为 fallback
          transformedRouter.component = () => import('../views/dashboard/index.vue')
        }
      }

      // 递归处理子路由
      if (router.children && router.children.length > 0) {
        transformedRouter.children = transformRouterData(router.children)
      }

      return transformedRouter
    })
  }

  // 注册路由到Vue Router
  const registerRouters = (routersToRegister: any[]) => {
    // 获取当前所有路由
    const currentRoutes = router.getRoutes()

    // 移除之前动态注册的所有子路由（保留Layout、Login和静态路由）
    const staticRoutes = ['Dashboard', 'Profile', 'Settings'] // 静态路由名称
    currentRoutes.forEach(route => {
      if (route.name &&
          route.name !== 'Layout' &&
          route.name !== 'Login' &&
          !staticRoutes.includes(route.name as string)) {
        try {
          router.removeRoute(route.name)
        } catch (e) {
          // 忽略移除失败的路由
        }
      }
    })

    // 注册新的动态路由
    routersToRegister.forEach(route => {
      if (route.path) {
        // 确保路由名称唯一
        const routeName = route.name || route.path.replace(/\//g, '-')
        router.addRoute('Layout', {
          ...route,
          name: routeName
        })
      }
    })
  }

  return {
    token,
    userInfo,
    routers,
    loadingRouters,
    routersLoaded,
    rememberMe,
    isLoggedIn,
    login,
    logout,
    getUserInfo,
    getRouters
  }
})
