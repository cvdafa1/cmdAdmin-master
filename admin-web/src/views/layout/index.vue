<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '72px' : '260px'" class="layout-aside">
      <div class="layout-logo">
        <div class="logo-icon">
          <el-icon :size="24"><Management /></el-icon>
        </div>
        <span v-show="!isCollapse" class="logo-text">企业管理系统</span>
      </div>
      
      <el-scrollbar class="layout-menu-scroll">
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          :collapse-transition="false"
          router
          class="layout-menu"
          background-color="transparent"
          text-color="#94a3b8"
          active-text-color="#fff"
        >
          <sidebar-item
            v-for="route in menuRoutes"
            :key="route.path"
            :item="route"
            :base-path="route.path"
          />
        </el-menu>
      </el-scrollbar>
    </el-aside>
    
    <el-container>
      <!-- 顶部导航 -->
      <el-header class="layout-header">
        <div class="header-left">
          <div class="collapse-btn" @click="toggleCollapse">
            <el-icon :size="20">
              <Fold v-if="!isCollapse" />
              <Expand v-else />
            </el-icon>
          </div>
          
          <!-- 面包屑 -->
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">
              <el-icon :size="14" style="margin-right: 4px;"><HomeFilled /></el-icon>
              首页
            </el-breadcrumb-item>
            <el-breadcrumb-item v-for="item in breadcrumbs" :key="item.path" :to="item.path">
              {{ item.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="header-right">
          <!-- 搜索 -->
          <div class="header-search" @click="openSearchDialog">
            <el-icon :size="18"><Search /></el-icon>
          </div>

          <!-- 全屏 -->
          <div class="header-icon" @click="toggleFullscreen">
            <el-icon :size="18"><FullScreen /></el-icon>
          </div>

          <!-- 通知 -->
          <el-badge :value="3" class="header-badge" type="danger">
            <div class="header-icon" @click="showNotice = true">
              <el-icon :size="18"><Bell /></el-icon>
            </div>
          </el-badge>
          
          <!-- 用户下拉 -->
          <el-dropdown @command="handleCommand" class="user-dropdown">
            <div class="user-info">
              <el-avatar :size="36" :src="authStore.userInfo?.avatar" class="user-avatar" />
              <div v-show="!isCollapse" class="user-meta">
                <span class="user-name">{{ authStore.userInfo?.nickName || '管理员' }}</span>
              </div>
              <el-icon class="user-arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu class="user-dropdown-menu">
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  <span>个人中心</span>
                </el-dropdown-item>
                <el-dropdown-item command="settings">
                  <el-icon><Setting /></el-icon>
                  <span>系统设置</span>
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  <span>退出登录</span>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <!-- 标签页 -->
      <div class="layout-tabs">
        <div class="tabs-list">
          <div
            v-for="tag in visitedViews"
            :key="tag.path"
            class="tab-item"
            :class="{ active: tag.path === $route.path }"
            @click="$router.push(tag.path)"
          >
            <el-icon :size="14" class="tab-icon"><Document /></el-icon>
            <span class="tab-title">{{ tag.title }}</span>
            <el-icon class="tab-close" @click.stop="closeTab(tag)"><Close /></el-icon>
          </div>
        </div>
      </div>
      
      <!-- 主内容区 -->
      <el-main class="layout-main" style="position: relative;">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
        <cmd-loading :visible="loadingStore.isLoading" />
      </el-main>
    </el-container>
    
    <!-- 通知抽屉 -->
    <el-drawer v-model="showNotice" title="系统通知" size="380px" class="notice-drawer">
      <div class="notice-header">
        <div class="notice-tabs">
          <div class="notice-tab active">全部 (5)</div>
          <div class="notice-tab">未读 (3)</div>
          <div class="notice-tab">已读 (2)</div>
        </div>
        <el-button type="primary" link size="small">全部标记为已读</el-button>
      </div>
      <div class="notice-list">
        <div v-for="i in 5" :key="i" class="notice-item" :class="{ unread: i <= 3 }">
          <div class="notice-icon" :class="`type-${i % 3}`">
            <el-icon :size="20"><Bell /></el-icon>
          </div>
          <div class="notice-content">
            <div class="notice-title">
              {{ i === 1 ? '系统维护通知' : i === 2 ? '新功能上线' : '安全提醒' }}
            </div>
            <div class="notice-desc">
              {{ i === 1 ? '系统将于今晚22:00进行维护升级，预计耗时2小时' : 
                 i === 2 ? '全新数据分析功能已上线，快来体验吧' : 
                 '检测到您的账号在新设备登录，请确认是否为本人操作' }}
            </div>
            <div class="notice-time">2024-01-29 10:00</div>
          </div>
          <div v-if="i <= 3" class="notice-dot"></div>
        </div>
      </div>
    </el-drawer>

    <!-- 菜单搜索对话框 -->
    <el-dialog
      v-model="searchDialogVisible"
      title="菜单搜索"
      width="500px"
      :show-close="false"
      class="search-dialog"
      destroy-on-close
    >
      <el-input
        v-model="searchKeyword"
        placeholder="请输入菜单名称搜索..."
        clearable
        size="large"
        @input="handleSearch"
        @keyup.enter="handleSearchEnter"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>

      <div class="search-results">
        <div
          v-for="(item, index) in searchResults"
          :key="item.path"
          class="search-result-item"
          :class="{ active: selectedIndex === index }"
          @click="handleSelect(item)"
          @mouseenter="selectedIndex = index"
        >
          <div class="result-icon">
            <el-icon :size="18">
              <component :is="getMenuIcon(item.icon)" />
            </el-icon>
          </div>
          <div class="result-info">
            <div class="result-title">{{ item.title }}</div>
            <div class="result-path">{{ item.path }}</div>
          </div>
          <el-icon v-if="selectedIndex === index" class="result-arrow"><ArrowRight /></el-icon>
        </div>

        <el-empty v-if="searchKeyword && searchResults.length === 0" description="未找到匹配的菜单" />
      </div>

      <div class="search-tips">
        <span class="tip-item"><kbd>↑</kbd> <kbd>↓</kbd> 选择</span>
        <span class="tip-item"><kbd>Enter</kbd> 确认</span>
        <span class="tip-item"><kbd>Esc</kbd> 关闭</span>
      </div>
    </el-dialog>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Fold,
  Expand,
  FullScreen,
  Bell,
  ArrowDown,
  ArrowRight,
  User,
  Setting,
  SwitchButton,
  Close,
  Search,
  Management,
  HomeFilled,
  Document,
  View,
  UserFilled,
  Menu,
  OfficeBuilding,
  Postcard,
  Collection,
  Tools,
  Key,
  Mouse,
  Warning,
  Monitor,
  Cpu,
  Refresh,
  Timer
} from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import { useLoadingStore } from '@/stores/loading'
import SidebarItem from './components/SidebarItem.vue'
import CmdLoading from '@/components/CmdLoading/index.vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const loadingStore = useLoadingStore()

// 侧边栏折叠
const isCollapse = ref(false)
const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

// 当前激活菜单
const activeMenu = computed(() => route.path)

// 菜单路由
const menuRoutes = computed(() => {
  // 优先使用已加载的路由数据
  if (authStore.routersLoaded && authStore.routers.length > 0) {
    return authStore.routers
  }
  // 当路由数据未加载完成时，返回一个稳定的默认路由，避免菜单闪烁
  return [
    {
      path: 'dashboard',
      name: 'Dashboard',
      component: 'dashboard/index',
      meta: { title: '仪表盘', icon: 'dashboard' },
      children: []
    }
  ]
})

// 面包屑
const breadcrumbs = computed(() => {
  const matched = route.matched.filter(item => item.meta?.title)
  return matched.slice(1).map(item => ({
    path: item.path,
    title: item.meta.title as string
  }))
})

// 访问的标签页
const visitedViews = ref<{ path: string; title: string }[]>([])

watch(() => authStore.routers, (routers) => {
  if (routers && routers.length > 0 && visitedViews.value.length === 0) {
    const firstRoute = routers[0]
    if (firstRoute) {
      visitedViews.value.push({
        path: '/' + firstRoute.path,
        title: firstRoute.meta?.title || '首页'
      })
    }
  }
}, { immediate: true })

watch(() => route.path, () => {
  const { path, meta } = route
  if (meta?.title && !visitedViews.value.find(v => v.path === path)) {
    visitedViews.value.push({ path, title: meta.title as string })
  }
}, { immediate: true })

const closeTab = (tag: { path: string }) => {
  const index = visitedViews.value.findIndex(v => v.path === tag.path)
  visitedViews.value.splice(index, 1)
  if (tag.path === route.path && visitedViews.value.length > 0) {
    router.push(visitedViews.value[Math.min(index, visitedViews.value.length - 1)].path)
  }
}

// 全屏
const toggleFullscreen = () => {
  if (!document.fullscreenElement) {
    document.documentElement.requestFullscreen()
  } else {
    document.exitFullscreen()
  }
}

// 通知
const showNotice = ref(false)

// 菜单搜索
const searchDialogVisible = ref(false)
const searchKeyword = ref('')
const searchResults = ref<{ title: string; path: string; icon: string }[]>([])
const selectedIndex = ref(0)
const allMenus = ref<{ title: string; path: string; icon: string }[]>([])

// 图标映射
const menuIconMap: Record<string, any> = {
  View,
  Setting,
  User,
  UserFilled,
  Menu,
  OfficeBuilding,
  Postcard,
  Collection,
  Tools,
  Bell,
  Document,
  Key,
  Mouse,
  Warning,
  Monitor,
  Cpu,
  Refresh,
  Timer,
  HomeFilled,
  Management
}

const getMenuIcon = (iconName: string) => {
  return menuIconMap[iconName] || View
}

// 递归收集所有菜单
const collectMenus = (routes: any[], parentPath = '') => {
  const menus: { title: string; path: string; icon: string }[] = []
  routes.forEach(route => {
    if (route.meta?.hidden) return
    const fullPath = parentPath + '/' + route.path
    if (route.meta?.title) {
      menus.push({
        title: route.meta.title,
        path: fullPath.replace(/\/+/g, '/'),
        icon: route.meta.icon || 'View'
      })
    }
    if (route.children && route.children.length > 0) {
      menus.push(...collectMenus(route.children, fullPath))
    }
  })
  return menus
}

// 打开搜索对话框
const openSearchDialog = () => {
  searchDialogVisible.value = true
  searchKeyword.value = ''
  searchResults.value = []
  selectedIndex.value = 0
  // 收集所有菜单
  if (allMenus.value.length === 0) {
    allMenus.value = collectMenus(menuRoutes.value)
  }
  // 默认显示所有菜单
  searchResults.value = [...allMenus.value]
  // 聚焦输入框
  setTimeout(() => {
    const input = document.querySelector('.search-dialog input') as HTMLInputElement
    input?.focus()
  }, 100)
}

// 搜索菜单
const handleSearch = () => {
  const keyword = searchKeyword.value.trim().toLowerCase()
  if (!keyword) {
    searchResults.value = [...allMenus.value]
  } else {
    searchResults.value = allMenus.value.filter(menu =>
      menu.title.toLowerCase().includes(keyword) ||
      menu.path.toLowerCase().includes(keyword)
    )
  }
  selectedIndex.value = 0
}

// 选择菜单
const handleSelect = (item: { title: string; path: string }) => {
  router.push(item.path)
  searchDialogVisible.value = false
  searchKeyword.value = ''
}

// 回车确认
const handleSearchEnter = () => {
  if (searchResults.value.length > 0 && selectedIndex.value < searchResults.value.length) {
    handleSelect(searchResults.value[selectedIndex.value])
  }
}

// 键盘导航
const handleKeydown = (e: KeyboardEvent) => {
  if (!searchDialogVisible.value) {
    // Ctrl/Cmd + K 打开搜索
    if ((e.ctrlKey || e.metaKey) && e.key === 'k') {
      e.preventDefault()
      openSearchDialog()
    }
    return
  }

  switch (e.key) {
    case 'ArrowDown':
      e.preventDefault()
      selectedIndex.value = (selectedIndex.value + 1) % searchResults.value.length
      break
    case 'ArrowUp':
      e.preventDefault()
      selectedIndex.value = (selectedIndex.value - 1 + searchResults.value.length) % searchResults.value.length
      break
    case 'Enter':
      e.preventDefault()
      handleSearchEnter()
      break
    case 'Escape':
      e.preventDefault()
      searchDialogVisible.value = false
      break
  }
}

// 监听键盘事件
onMounted(() => {
  window.addEventListener('keydown', handleKeydown)
})

onUnmounted(() => {
  window.removeEventListener('keydown', handleKeydown)
})

const handleCommand = (command: string) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'settings':
      router.push('/settings')
      break
    case 'logout':
      ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        authStore.logout()
        ElMessage.success('已退出登录')
        router.push('/login')
      })
      break
  }
}
</script>

<style scoped lang="scss">
.layout-container {
  height: 100vh;
  background: var(--bg-secondary);
}

// 侧边栏
.layout-aside {
  background: linear-gradient(180deg, #0f172a 0%, #1e293b 50%, #0f172a 100%);
  transition: width 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 4px 0 24px rgba(0, 0, 0, 0.15);
  position: relative;
  z-index: 100;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: 
      radial-gradient(circle at 20% 80%, rgba(99, 102, 241, 0.15) 0%, transparent 50%),
      radial-gradient(circle at 80% 20%, rgba(139, 92, 246, 0.1) 0%, transparent 50%);
    pointer-events: none;
  }
}

.layout-logo {
  height: 72px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  position: relative;
  z-index: 1;
  
  .logo-icon {
    width: 42px;
    height: 42px;
    background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
    box-shadow: 0 4px 14px rgba(99, 102, 241, 0.4);
    transition: all 0.3s ease;
    
    &:hover {
      transform: scale(1.05);
      box-shadow: 0 6px 20px rgba(99, 102, 241, 0.5);
    }
  }
  
  .logo-text {
    font-size: 18px;
    font-weight: 700;
    color: #fff;
    white-space: nowrap;
    letter-spacing: 0.5px;
    background: linear-gradient(135deg, #fff 0%, #94a3b8 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
}

.layout-menu-scroll {
  height: calc(100vh - 72px);
}

.layout-menu {
  border-right: none;
  padding: 12px 8px;
  
  :deep(.el-menu-item), :deep(.el-sub-menu__title) {
    height: 46px;
    line-height: 46px;
    border-radius: 10px;
    margin: 4px 0;
    font-weight: 500;
    transition: all 0.25s ease;
    
    &:hover {
      background: rgba(99, 102, 241, 0.15) !important;
      color: #fff !important;
      transform: translateX(4px);
    }
    
    &.is-active {
      background: linear-gradient(135deg, #6366f1 0%, #7c3aed 100%) !important;
      color: #fff !important;
      box-shadow: 0 4px 14px rgba(99, 102, 241, 0.4);
      
      &::before {
        content: '';
        position: absolute;
        left: 0;
        top: 50%;
        transform: translateY(-50%);
        width: 3px;
        height: 20px;
        background: #fbbf24;
        border-radius: 0 3px 3px 0;
      }
    }
  }
  
  :deep(.el-sub-menu.is-active .el-sub-menu__title) {
    color: #fff !important;
  }
  
  :deep(.el-menu-item .el-icon),
  :deep(.el-sub-menu__title .el-icon) {
    font-size: 18px;
    margin-right: 12px;
  }
}

// 顶部导航
.layout-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--bg-primary);
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  height: 64px;
  padding: 0 24px;
  position: relative;
  z-index: 50;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.collapse-btn {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: var(--text-secondary);
  background: var(--bg-secondary);
  transition: all 0.25s ease;
  
  &:hover {
    color: var(--color-primary);
    background: var(--primary-50);
    transform: scale(1.05);
  }
}

// 面包屑
:deep(.el-breadcrumb) {
  font-size: 14px;
  
  .el-breadcrumb__inner {
    display: flex;
    align-items: center;
    color: var(--text-secondary);
    font-weight: 500;
    
    &.is-link {
      &:hover {
        color: var(--color-primary);
      }
    }
  }
  
  .el-breadcrumb__separator {
    color: var(--text-tertiary);
  }
  
  .el-breadcrumb__item:last-child .el-breadcrumb__inner {
    color: var(--text-primary);
    font-weight: 600;
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.header-search,
.header-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: var(--text-secondary);
  background: transparent;
  transition: all 0.25s ease;
  
  &:hover {
    color: var(--color-primary);
    background: var(--primary-50);
    transform: scale(1.05);
  }
}

.theme-toggle {
  &:hover {
    color: #f59e0b;
    background: #fffbeb;
  }
}

.header-badge {
  :deep(.el-badge__content) {
    background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
    border: none;
    font-weight: 600;
    font-size: 10px;
    height: 18px;
    line-height: 18px;
    padding: 0 6px;
    box-shadow: 0 2px 6px rgba(239, 68, 68, 0.4);
  }
}

// 用户信息
.user-dropdown {
  margin-left: 8px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding: 6px 12px 6px 6px;
  border-radius: 12px;
  transition: all 0.25s ease;
  
  &:hover {
    background: var(--bg-secondary);
  }
  
  .user-avatar {
    border: 2px solid var(--border-light);
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  }
  
  .user-meta {
    display: flex;
    flex-direction: column;
    line-height: 1.3;
  }
  
  .user-name {
    font-size: 14px;
    font-weight: 600;
    color: var(--text-primary);
  }
  
  .user-role {
    font-size: 12px;
    color: var(--text-tertiary);
  }
  
  .user-arrow {
    color: var(--text-tertiary);
    font-size: 12px;
    transition: transform 0.25s ease;
  }
  
  &:hover .user-arrow {
    transform: rotate(180deg);
  }
}

// 用户下拉菜单
:deep(.user-dropdown-menu) {
  padding: 0;
  min-width: 240px;
  border-radius: 16px;
  overflow: hidden;
  background: var(--bg-primary);
  border: 1px solid var(--border-light);
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
  
  .dropdown-header {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 16px;
    background: linear-gradient(135deg, var(--primary-50) 0%, var(--bg-primary) 100%);
    border-bottom: 1px solid var(--border-light);
    
    .dropdown-user-info {
      .dropdown-user-name {
        font-weight: 600;
        color: var(--text-primary);
        font-size: 15px;
      }
      
      .dropdown-user-email {
        font-size: 13px;
        color: var(--text-tertiary);
        margin-top: 2px;
      }
    }
  }
  
  .el-dropdown-menu__item {
    padding: 12px 16px;
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 14px;
    
    .el-icon {
      font-size: 18px;
    }
    
    &:hover {
      background: var(--primary-50);
    }
    
    &.is-divided {
      border-top: 1px solid var(--border-light);
      margin-top: 4px;
      padding-top: 12px;
    }
  }
}

// 标签页
.layout-tabs {
  background: var(--bg-primary);
  border-bottom: 1px solid var(--border-light);
  padding: 8px 24px;
  position: relative;
  z-index: 40;
}

.tabs-list {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.tab-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background: var(--bg-secondary);
  border-radius: 10px;
  font-size: 13px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.25s ease;
  border: 1px solid transparent;
  font-weight: 500;
  
  &:hover {
    background: var(--bg-tertiary);
    color: var(--text-primary);
    border-color: var(--border-light);
  }
  
  &.active {
    background: linear-gradient(135deg, var(--color-primary) 0%, var(--primary-700) 100%);
    color: #fff;
    border-color: transparent;
    box-shadow: 0 4px 12px rgba(99, 102, 241, 0.3);
    
    .tab-close:hover {
      color: #fff;
      background: rgba(255, 255, 255, 0.2);
    }
  }
  
  .tab-icon {
    opacity: 0.7;
  }
  
  .tab-title {
    white-space: nowrap;
  }
  
  .tab-close {
    font-size: 12px;
    width: 16px;
    height: 16px;
    border-radius: 4px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-left: 4px;
    transition: all 0.2s ease;
    
    &:hover {
      color: var(--error-500);
      background: var(--error-50);
    }
  }
}

// 主内容区
.layout-main {
  background: var(--bg-secondary);
  padding: 24px;
  overflow: auto;
}

// 通知抽屉
:deep(.notice-drawer) {
  .el-drawer__header {
    margin-bottom: 0;
    padding: 20px 24px;
    border-bottom: 1px solid var(--border-light);
    
    span {
      font-size: 18px;
      font-weight: 600;
      color: var(--text-primary);
    }
  }
}

.notice-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 24px;
  border-bottom: 1px solid var(--border-light);
}

.notice-tabs {
  display: flex;
  gap: 4px;
  
  .notice-tab {
    padding: 6px 12px;
    border-radius: 8px;
    font-size: 13px;
    font-weight: 500;
    color: var(--text-secondary);
    cursor: pointer;
    transition: all 0.2s ease;
    
    &:hover {
      background: var(--bg-secondary);
      color: var(--text-primary);
    }
    
    &.active {
      background: var(--primary-50);
      color: var(--color-primary);
    }
  }
}

.notice-list {
  padding: 12px;
}

.notice-item {
  display: flex;
  gap: 14px;
  padding: 16px;
  border-radius: 12px;
  margin-bottom: 8px;
  background: var(--bg-primary);
  border: 1px solid transparent;
  transition: all 0.25s ease;
  position: relative;
  
  &:hover {
    border-color: var(--border-light);
    box-shadow: var(--shadow-sm);
    transform: translateX(4px);
  }
  
  &.unread {
    background: linear-gradient(135deg, var(--primary-50) 0%, var(--bg-primary) 100%);
    border-color: var(--primary-200);
  }
}

.notice-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  
  &.type-0 {
    background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
    color: #2563eb;
  }
  
  &.type-1 {
    background: linear-gradient(135deg, #d1fae5 0%, #a7f3d0 100%);
    color: #059669;
  }
  
  &.type-2 {
    background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
    color: #dc2626;
  }
}

.notice-content {
  flex: 1;
  min-width: 0;
}

.notice-title {
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 6px;
  font-size: 14px;
}

.notice-desc {
  font-size: 13px;
  color: var(--text-secondary);
  margin-bottom: 8px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.notice-time {
  font-size: 12px;
  color: var(--text-tertiary);
}

.notice-dot {
  width: 8px;
  height: 8px;
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  border-radius: 50%;
  box-shadow: 0 0 0 2px var(--bg-primary);
  flex-shrink: 0;
}

// 页面过渡动画
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s ease;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

// 搜索对话框样式
:deep(.search-dialog) {
  .el-dialog__header {
    margin-bottom: 16px;
    padding: 20px 24px 0;
    border-bottom: none;

    .el-dialog__title {
      font-size: 16px;
      font-weight: 600;
      color: var(--text-primary);
    }
  }

  .el-dialog__body {
    padding: 0 24px 20px;
  }

  .search-results {
    max-height: 320px;
    overflow-y: auto;
    margin-top: 12px;

    &::-webkit-scrollbar {
      width: 4px;
    }

    &::-webkit-scrollbar-thumb {
      background: var(--border-light);
      border-radius: 2px;
    }
  }

  .search-result-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px;
    border-radius: 10px;
    cursor: pointer;
    transition: all 0.2s ease;
    margin-bottom: 4px;

    &:hover,
    &.active {
      background: var(--primary-50);
    }

    &.active {
      .result-title {
        color: var(--color-primary);
      }
    }

    .result-icon {
      width: 36px;
      height: 36px;
      border-radius: 8px;
      background: var(--bg-secondary);
      display: flex;
      align-items: center;
      justify-content: center;
      color: var(--text-secondary);
      flex-shrink: 0;
    }

    .result-info {
      flex: 1;
      min-width: 0;

      .result-title {
        font-size: 14px;
        font-weight: 500;
        color: var(--text-primary);
        margin-bottom: 2px;
      }

      .result-path {
        font-size: 12px;
        color: var(--text-tertiary);
      }
    }

    .result-arrow {
      color: var(--color-primary);
      font-size: 14px;
    }
  }

  .search-tips {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 16px;
    margin-top: 16px;
    padding-top: 16px;
    border-top: 1px solid var(--border-light);

    .tip-item {
      font-size: 12px;
      color: var(--text-tertiary);
      display: flex;
      align-items: center;
      gap: 4px;

      kbd {
        padding: 2px 6px;
        background: var(--bg-secondary);
        border: 1px solid var(--border-light);
        border-radius: 4px;
        font-family: monospace;
        font-size: 11px;
      }
    }
  }
}
</style>