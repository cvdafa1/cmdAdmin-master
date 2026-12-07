import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/login/index.vue'),
      meta: { public: true }
    },
    {
      path: '/',
      name: 'Layout',
      component: () => import('@/views/layout/index.vue'),
      // 静态路由：仪表盘、个人中心和系统设置，不需要后端权限，默认每个人都有
      children: [
        {
          path: 'dashboard',
          name: 'Dashboard',
          component: () => import('@/views/dashboard/index.vue'),
          meta: { title: '仪表盘' }
        },
        {
          path: 'profile',
          name: 'Profile',
          component: () => import('@/views/profile/index.vue'),
          meta: { title: '个人中心' }
        },
        {
          path: 'settings',
          name: 'Settings',
          component: () => import('@/views/settings/index.vue'),
          meta: { title: '系统设置' }
        }
      ]
    }
  ]
})

// 标记是否正在加载路由，防止重复加载
let isLoadingRoutes = false

// 路由守卫
router.beforeEach(async (to, from, next) => {
  // 直接从localStorage获取token，避免在非组件环境中使用useAuthStore()
  const token = localStorage.getItem('token')

  // 公开页面直接放行
  if (to.meta.public) {
    next()
    return
  }
  
  // 没有token，跳转到登录页
  if (!token) {
    next('/login')
    return
  }
  
  // 有token，获取authStore
  const authStore = useAuthStore()

  // 如果正在加载路由，等待加载完成（使用Promise和超时机制替代while循环）
  if (isLoadingRoutes) {
    const waitForRoutes = (timeout = 5000): Promise<boolean> => {
      return new Promise((resolve) => {
        const startTime = Date.now()
        const check = () => {
          if (!isLoadingRoutes) {
            resolve(true)
            return
          }
          if (Date.now() - startTime > timeout) {
            resolve(false)
            return
          }
          setTimeout(check, 100)
        }
        check()
      })
    }
    
    const loaded = await waitForRoutes()
    if (loaded && authStore.routersLoaded) {
      next({ ...to, replace: true })
      return
    } else {
      next('/login')
      return
    }
  }

  // 如果路由还没加载，先加载路由
  if (!authStore.routersLoaded) {
    isLoadingRoutes = true
    try {
      await authStore.getRouters()
      
      // 动态路由已加载，现在需要重新导航
      // 检查目标路由是否存在
      try {
        const resolved = router.resolve(to.path)
        // 如果路由存在（不是Login），正常导航
        if (resolved.name !== 'Login') {
          next({ ...to, replace: true })
          return
        }
      } catch (e) {
        // 路由不存在
      }
      
      // 如果访问的是根路径或路由不存在，重定向到第一个动态路由
      const firstRoute = authStore.routers[0]
      if (firstRoute) {
        next({ path: '/' + firstRoute.path, replace: true })
        return
      }
      
      // 没有可用路由，去登录页
      next('/login')
      return
    } catch (error) {
      next('/login')
      return
    } finally {
      isLoadingRoutes = false
    }
  }
  
  // 路由已加载，检查是否是根路径
  if (to.path === '/') {
    const firstRoute = authStore.routers[0]
    if (firstRoute) {
      next({ path: '/' + firstRoute.path, replace: true })
      return
    } else {
      // 没有可用路由，去登录页
      next('/login')
      return
    }
  }
  
  // 检查当前路由是否存在
  try {
    const resolved = router.resolve(to.path)
    // 如果匹配到了Login但路径不是/login，说明是404
    if (resolved.name === 'Login' && to.path !== '/login') {
      // 重定向到第一个可用路由
      const firstRoute = authStore.routers[0]
      if (firstRoute) {
        next({ path: '/' + firstRoute.path, replace: true })
        return
      }
    }
  } catch (e) {
    // 路由解析失败，重定向到第一个可用路由
    const firstRoute = authStore.routers[0]
    if (firstRoute) {
      next({ path: '/' + firstRoute.path, replace: true })
      return
    }
  }
  
  next()
})

// 添加全局错误处理
router.onError((error) => {
  console.error('Router error:', error)
})

export default router
