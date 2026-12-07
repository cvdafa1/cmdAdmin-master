<template>
  <div v-if="!item.meta?.hidden">
    <!-- 无子菜单 -->
    <template v-if="hasOneShowingChild(item.children, item)">
      <el-menu-item :index="'/'+resolvePath(onlyOneChild.path)">
        <el-icon v-if="onlyOneChild.meta?.icon">
          <component :is="getIcon(onlyOneChild.meta.icon)" />
        </el-icon>
        <template #title>{{ onlyOneChild.meta?.title }}</template>
      </el-menu-item>
    </template>
    
    <!-- 有子菜单 -->
    <el-sub-menu v-else :index="resolvePath(item.path)">
      <template #title>
        <el-icon v-if="item.meta?.icon">
          <component :is="getIcon(item.meta.icon)" />
        </el-icon>
        <span>{{ item.meta?.title }}</span>
      </template>
      
      <sidebar-item
        v-for="child in item.children"
        :key="child.path"
        :item="child"
        :base-path="resolvePath(child.path)"
      />
    </el-sub-menu>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import {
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
  HomeFilled
} from '@element-plus/icons-vue'

const props = defineProps<{
  item: any
  basePath?: string
}>()

const onlyOneChild = ref<any>(null)

const hasOneShowingChild = (children: any[] = [], parent: any) => {
  const showingChildren = children.filter(item => !item.meta?.hidden)
  
  if (showingChildren.length === 0) {
    onlyOneChild.value = { ...parent, path: '', noShowingChildren: true }
    return true
  }
  
  if (showingChildren.length === 1) {
    onlyOneChild.value = showingChildren[0]
    return true
  }
  
  return false
}

const resolvePath = (routePath: string) => {
  if (!routePath) return props.basePath || ''
  if (routePath.startsWith('/')) return routePath
  const base = props.basePath || ''
  return base ? `${base}/${routePath}` : routePath
}

const iconMap: Record<string, any> = {
  Dashboard: View,
  dashboard: HomeFilled,
  system: Setting,
  user: User,
  role: UserFilled,
  menu: Menu,
  dept: OfficeBuilding,
  post: Postcard,
  dict: Collection,
  param: Tools,
  notice: Bell,
  log: Document,
  login: Key,
  oper: Mouse,
  exception: Warning,
  monitor: Monitor,
  server: Cpu,
  cache: Refresh,
  timer: Timer,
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
  Refresh
}

const getIcon = (iconName: string) => {
  return iconMap[iconName] || View
}
</script>
