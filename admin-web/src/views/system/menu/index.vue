<template>
  <div class="page-container">
    <div class="content-wrapper">
      <!-- 左侧菜单树 -->
      <div class="tree-panel">
        <div class="panel-header">
          <div class="title-area">
            <el-icon :size="18" class="title-icon"><Menu /></el-icon>
            <span class="main-title">菜单结构</span>
          </div>
          <el-tag type="info" size="small">{{ menuCount }} 个</el-tag>
        </div>
        <div class="tree-content">
          <el-tree
            v-loading="loading"
            ref="menuTree"
            :data="menuTreeData"
            node-key="id"
            :props="{ 
              label: 'name',
              children: 'children'
            }"
            @node-click="handleNodeClick"
            highlight-current
            :expand-on-click-node="false"
            default-expand-all
          >
            <template #default="{ node, data }">
              <div class="tree-node" :class="{ active: selectedMenu?.id === data.id }">
                <div class="node-icon">
                  <el-icon v-if="data.icon" :size="16">
                    <component :is="getIcon(data.icon)" />
                  </el-icon>
                  <el-icon v-else :size="16"><Document /></el-icon>
                </div>
                <div class="node-content">
                  <span class="node-name">{{ data.name }}</span>
                  <el-tag 
                    :type="getTypeTag(data.type).type" 
                    size="small"
                    class="node-type"
                  >
                    {{ getTypeTag(data.type).label }}
                  </el-tag>
                </div>
                <div class="node-actions" v-if="selectedMenu?.id === data.id">
                  <el-button v-permission="'system:menu:save'" type="primary" link size="small" @click.stop="handleEdit(data)">
                    <el-icon><Edit /></el-icon>
                  </el-button>
                  <el-button v-permission="'system:menu:delete'" type="danger" link size="small" @click.stop="handleDelete(data)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
              </div>
            </template>
          </el-tree>
        </div>
      </div>

      <!-- 右侧详情面板 -->
      <div class="detail-panel">
        <div class="panel-header">
          <div class="title-area">
            <el-icon :size="18" class="title-icon"><Setting /></el-icon>
            <div class="title-text">
              <span class="main-title">菜单详情</span>
              <span class="sub-title">查看或编辑菜单信息</span>
            </div>
          </div>
          <el-button v-permission="'system:menu:save'" type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增菜单
          </el-button>
        </div>
        
        <div class="panel-content">
          <div v-if="!selectedMenu" class="empty-state">
            <div class="empty-illustration">
              <el-icon :size="64" color="var(--text-tertiary)"><Menu /></el-icon>
            </div>
            <h3>选择一个菜单</h3>
            <p>点击左侧菜单树中的项目查看或编辑详情</p>
          </div>
          
          <div v-else class="menu-detail">
            <div class="detail-header">
              <div class="header-title">
                <el-icon :size="22" v-if="form.icon">
                  <component :is="getIcon(form.icon)" />
                </el-icon>
                <span>{{ form.name || '新增菜单' }}</span>
                <el-tag :type="getTypeTag(form.type).type" size="small" v-if="form.type">
                  {{ getTypeTag(form.type).label }}
                </el-tag>
              </div>
              <div class="header-actions" v-if="!selectedMenu?.isNew">
                <el-button v-permission="'system:menu:delete'" type="danger" link @click="handleDelete(selectedMenu)">
                  <el-icon><Delete /></el-icon>删除
                </el-button>
              </div>
            </div>

            <el-form ref="formRef" :model="form" :rules="getRules(form.type || 'C')" label-width="90px" class="detail-form">
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="菜单名称" prop="name">
                    <el-input v-model="form.name" placeholder="请输入菜单名称" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="上级菜单">
                    <el-tree-select
                      v-model="form.parentId"
                      :data="menuOptions"
                      node-key="id"
                      :props="{ label: 'name', children: 'children' }"
                      placeholder="请选择上级菜单"
                      clearable
                      :filterable="true"
                      :check-strictly="true"
                      style="width: 100%"
                      popper-append-to-body
                    />
                  </el-form-item>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="菜单类型" prop="type">
                    <el-radio-group v-model="form.type" class="menu-type-radio">
                      <el-radio-button value="C">
                        <el-icon><Folder /></el-icon>
                        目录
                      </el-radio-button>
                      <el-radio-button value="M">
                        <el-icon><Document /></el-icon>
                        菜单
                      </el-radio-button>
                      <el-radio-button value="F">
                        <el-icon><Mouse /></el-icon>
                        按钮
                      </el-radio-button>
                    </el-radio-group>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="菜单图标" v-if="form.type !== 'F'">
                    <el-popover
                      v-model:visible="iconPopoverVisible"
                      placement="bottom"
                      width="450"
                      trigger="click"
                    >
                      <template #reference>
                        <el-input
                          v-model="form.icon"
                          placeholder="请选择图标"
                          readonly
                          style="width: 100%"
                        >
                          <template #prefix>
                            <el-icon v-if="form.icon">
                              <component :is="getIcon(form.icon)" />
                            </el-icon>
                          </template>
                          <template #suffix>
                            <el-icon><CaretBottom /></el-icon>
                          </template>
                        </el-input>
                      </template>
                      <div class="icon-selector">
                        <el-input
                          v-model="iconSearchText"
                          placeholder="搜索图标"
                          clearable
                          prefix-icon="Search"
                          style="margin-bottom: 15px"
                        />
                        <div class="icon-categories">
                          <div v-for="category in iconCategories" :key="category.name" class="icon-category">
                            <h4>{{ category.name }}</h4>
                            <div class="icon-grid">
                              <div
                                v-for="icon in category.icons.filter(i => i.toLowerCase().includes(iconSearchText.toLowerCase()))"
                                :key="icon"
                                class="icon-item"
                                :class="{ active: form.icon === icon }"
                                @click="selectIcon(icon)"
                              >
                                <el-icon :size="20"><component :is="getIcon(icon)" /></el-icon>
                                <span>{{ icon }}</span>
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>
                    </el-popover>
                  </el-form-item>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="路由路径" prop="path" v-if="form.type === 'M' || 'C'">
                    <el-input v-model="form.path" placeholder="请输入路由路径" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="排序">
                    <el-input-number v-model="form.sort" :min="0" :max="999" style="width: 100%" />
                  </el-form-item>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="权限标识" v-if="form.type !== 'C'">
                    <el-input v-model="form.permission" placeholder="请输入权限标识" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="组件路径" v-if="form.type === 'M'">
                    <el-input v-model="form.component" placeholder="请输入组件路径" />
                  </el-form-item>
                </el-col>
              </el-row>

              <el-form-item label="状态">
                <el-switch
                  v-model="form.status"
                  :active-value="1"
                  :inactive-value="0"
                  active-text="启用"
                  inactive-text="禁用"
                  inline-prompt
                />
              </el-form-item>

              <el-form-item>
                <el-button type="primary" @click="handleSubmit">
                  <el-icon><Check /></el-icon>
                  {{ selectedMenu?.isNew ? '保存新增' : '保存修改' }}
                </el-button>
                <el-button @click="handleCancel">
                  <el-icon><Close /></el-icon>
                  取消
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Plus, Edit, Delete, Menu, CaretBottom, Check, Close, Document,
  Setting, User, Lock, Monitor, Warning, InfoFilled, Coin,
  Folder, Edit as EditIcon, Minus, Refresh, HomeFilled, Search,
  Bell, Message, Timer, CircleCheckFilled, CircleCloseFilled, Mouse
} from '@element-plus/icons-vue'
import { useSystemStore } from '@/stores/system'
import type { Menu as MenuType } from '@/stores/system'

const systemStore = useSystemStore()

const loading = ref<boolean>(false)
const menuTreeData = ref<any[]>([])
const menuOptions = ref<any[]>([])
const menuTree = ref()
const selectedMenu = ref<any>(null)

const formRef = ref()

// 图标选择相关
const iconPopoverVisible = ref(false)
const iconSearchText = ref('')

// 图标分类
const iconCategories = [
  {
    name: '系统管理',
    icons: ['Setting', 'Menu', 'User', 'Lock']
  },
  {
    name: '监控告警',
    icons: ['Monitor', 'Warning', 'InfoFilled', 'Bell', 'Message']
  },
  {
    name: '数据管理',
    icons: ['Coin', 'Document', 'Folder', 'EditIcon', 'Search']
  },
  {
    name: '操作工具',
    icons: ['Plus', 'Minus', 'Check', 'Close', 'Refresh']
  },
  {
    name: '导航相关',
    icons: ['HomeFilled', 'Menu', 'CaretBottom']
  },
  {
    name: '状态标识',
    icons: ['CircleCheckFilled', 'Warning', 'InfoFilled', 'CircleCloseFilled', 'Timer']
  }
]

const form = reactive<Partial<MenuType>>({
  id: '',
  name: '',
  parentId: '',
  sort: 1,
  path: '',
  component: '',
  icon: '',
  type: 'C',
  permission: '',
  status: '1'
})

const rules = {
  name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择菜单类型', trigger: 'change' }],
  path: [{ required: true, message: '请输入路由路径', trigger: 'blur' }]
}

// 动态验证规则
const getRules = (type: string) => {
  return {
    name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
    type: [{ required: true, message: '请选择菜单类型', trigger: 'change' }],
    path: type === 'M' ? [{ required: true, message: '请输入路由路径', trigger: 'blur' }] : []
  }
}

// 图标映射
const iconMap: Record<string, any> = {
  'Setting': Setting,
  'Menu': Menu,
  'User': User,
  'Lock': Lock,
  'Monitor': Monitor,
  'Warning': Warning,
  'InfoFilled': InfoFilled,
  'Coin': Coin,
  'Document': Document,
  'Folder': Folder,
  'Edit': EditIcon,
  'Delete': Delete,
  'Plus': Plus,
  'Minus': Minus,
  'Check': Check,
  'Close': Close,
  'Refresh': Refresh,
  'HomeFilled': HomeFilled,
  'Search': Search,
  'Bell': Bell,
  'Message': Message,
  'Timer': Timer,
  'CircleCheckFilled': CircleCheckFilled,
  'CircleCloseFilled': CircleCloseFilled,
  'CaretBottom': CaretBottom,
  'Mouse': Mouse
}

const getIcon = (name: string) => iconMap[name] || Document

// 计算菜单总数
const menuCount = computed(() => {
  let count = 0
  const countMenu = (menus: any[]) => {
    menus.forEach(menu => {
      count++
      if (menu.children) countMenu(menu.children)
    })
  }
  countMenu(menuTreeData.value)
  return count
})

// 获取类型标签
const getTypeTag = (type: string | undefined) => {
  const typeMap: Record<string, { type: any; label: string }> = {
    'C': { type: 'warning', label: '目录' },
    'M': { type: 'success', label: '菜单' },
    'F': { type: 'info', label: '按钮' }
  }
  return typeMap[type || ''] || { type: '', label: type || '' }
}

const getList = async () => {
  loading.value = true
  const res = await systemStore.menuQuery()
  menuTreeData.value = res.rows
  
  // 构建菜单选项
  const buildMenuOptions = (menuList: any[]): any[] => {
    let options: any[] = []
    menuList.forEach(menu => {
      if (menu.type === 'C' || menu.type === 'M') {
        const menuOption = {
          id: menu.id,
          name: menu.name,
          children: menu.children ? buildMenuOptions(menu.children) : []
        }
        if (menuOption.children.length > 0 || (menu.type === 'C' || menu.type === 'M')) {
          options.push(menuOption)
        }
      }
    })
    return options
  }
  
  menuOptions.value = [{ id: '', name: '顶级菜单' }, ...buildMenuOptions(res.rows)]
  loading.value = false
}

const handleNodeClick = (data: any) => {
  selectedMenu.value = data
  Object.assign(form, { ...data })
}

const handleEdit = (data: any) => {
  selectedMenu.value = data
  Object.assign(form, { ...data })
}

const handleAdd = () => {
  selectedMenu.value = { id: '', isNew: true }
  Object.assign(form, {
    id: '',
    name: '',
    path: '',
    component: '',
    icon: '',
    parentId: selectedMenu.value?.id || '',
    sort: 1,
    type: 'C',
    permission: '',
    status: 1
  })
}

const handleCancel = () => {
  selectedMenu.value = null
}

const handleDelete = (row: MenuType) => {
  ElMessageBox.confirm(
    `确定要删除菜单 "${row.name}" 吗？删除后无法恢复！`, 
    '删除确认', 
    {
      type: 'warning',
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      confirmButtonClass: 'el-button--danger'
    }
  ).then(async () => {
    await systemStore.menuDelete([row.id])
    ElMessage.success('删除成功')
    selectedMenu.value = null
    getList()
  })
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    const isNew = selectedMenu.value?.isNew
    await systemStore.saveMenu(form)
    ElMessage.success(isNew ? '新增成功' : '修改成功')
    if (isNew) {
      selectedMenu.value = null
    }
    getList()
  })
}

// 选择图标
const selectIcon = (icon: string) => {
  form.icon = icon
  iconPopoverVisible.value = false
}

onMounted(() => {
  getList()
})
</script>

<style scoped lang="scss">
.page-container {
  padding: 20px;
  background-color: var(--bg-secondary);
  min-height: calc(100vh - 120px);
}

.content-wrapper {
  display: flex;
  gap: 20px;
  height: calc(100vh - 160px);
}

.tree-panel {
  width: 320px;
  background: var(--bg-primary);
  border-radius: var(--radius-xl);
  border: 1px solid var(--border-light);
  box-shadow: var(--shadow-sm);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  flex-shrink: 0;

  .panel-header {
    padding: 16px 20px;
    border-bottom: 1px solid var(--border-light);
    display: flex;
    justify-content: space-between;
    align-items: center;
    background: linear-gradient(135deg, var(--bg-secondary) 0%, var(--bg-primary) 100%);

    .title-area {
      display: flex;
      align-items: center;
      gap: 10px;
      
      .title-icon {
        color: var(--color-primary);
      }
      
      .main-title {
        font-size: 15px;
        font-weight: 600;
        color: var(--text-primary);
      }
    }
  }

  .tree-content {
    flex: 1;
    overflow-y: auto;
    padding: 12px;

    .tree-node {
      display: flex;
      align-items: center;
      padding: 8px 12px;
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.25s ease;
      width: 100%;

      &:hover, &.active {
        background-color: var(--primary-50);
      }

      .node-icon {
        margin-right: 8px;
        color: var(--color-primary);
      }

      .node-content {
        flex: 1;
        display: flex;
        align-items: center;
        gap: 8px;

        .node-name {
          font-size: 14px;
          color: var(--text-primary);
        }

        .node-type {
          font-size: 12px;
        }
      }

      .node-actions {
        display: flex;
        gap: 4px;
        opacity: 0;
        transition: opacity 0.25s ease;
      }

      &:hover .node-actions {
        opacity: 1;
      }
    }
  }
}

.detail-panel {
  flex: 1;
  background: var(--bg-primary);
  border-radius: var(--radius-xl);
  border: 1px solid var(--border-light);
  box-shadow: var(--shadow-sm);
  display: flex;
  flex-direction: column;
  overflow: hidden;

  .panel-header {
    padding: 16px 24px;
    border-bottom: 1px solid var(--border-light);
    display: flex;
    justify-content: space-between;
    align-items: center;
    background: linear-gradient(135deg, var(--bg-secondary) 0%, var(--bg-primary) 100%);

    .title-area {
      display: flex;
      align-items: center;
      gap: 12px;
      
      .title-icon {
        color: var(--color-primary);
      }
      
      .title-text {
        display: flex;
        flex-direction: column;
        gap: 2px;
        
        .main-title {
          font-size: 16px;
          font-weight: 600;
          color: var(--text-primary);
        }
        
        .sub-title {
          font-size: 12px;
          color: var(--text-tertiary);
        }
      }
    }
  }

  .panel-content {
    flex: 1;
    overflow-y: auto;
    padding: 24px;

    .empty-state {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      height: 100%;
      color: var(--text-tertiary);

      .empty-illustration {
        margin-bottom: 24px;
      }

      h3 {
        margin: 0 0 8px 0;
        font-size: 18px;
        color: var(--text-secondary);
      }

      p {
        margin: 0;
        font-size: 14px;
      }
    }

    .menu-detail {
      .detail-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 24px;
        padding-bottom: 16px;
        border-bottom: 1px solid var(--border-light);

        .header-title {
          display: flex;
          align-items: center;
          gap: 12px;
          font-size: 18px;
          font-weight: 600;
          color: var(--text-primary);
        }
      }

      .detail-form {
        :deep(.el-form-item__label) {
          font-weight: 500;
        }
      }
    }
  }
}

.icon-selector {
  max-height: 400px;
  overflow-y: auto;

  .icon-categories {
    .icon-category {
      margin-bottom: 20px;

      h4 {
        margin: 0 0 12px 0;
        font-size: 14px;
        color: var(--text-secondary);
        font-weight: 500;
        padding-left: 8px;
        border-left: 3px solid var(--color-primary);
      }

      .icon-grid {
        display: grid;
        grid-template-columns: repeat(6, 1fr);
        gap: 8px;

        .icon-item {
          display: flex;
          flex-direction: column;
          align-items: center;
          padding: 12px 8px;
          border-radius: 8px;
          cursor: pointer;
          transition: all 0.25s ease;
          background-color: var(--bg-secondary);

          &:hover {
            background-color: var(--primary-50);
            transform: translateY(-2px);
          }

          &.active {
            background-color: var(--color-primary);
            color: #fff;

            span {
              color: #fff;
            }
          }

          span {
            margin-top: 4px;
            font-size: 12px;
            color: var(--text-secondary);
          }
        }
      }
    }
  }
}

/* 菜单类型选择器样式 */
.menu-type-radio {
  :deep(.el-radio-button__inner) {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 8px 16px;
    font-weight: 500;
    border-color: var(--border-light);
    color: var(--text-secondary);
    background: var(--bg-primary);
    transition: all 0.25s ease;

    &:hover {
      color: var(--color-primary);
      background: var(--primary-50);
    }
  }

  :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
    background: linear-gradient(135deg, var(--color-primary) 0%, var(--primary-700) 100%);
    border-color: var(--color-primary);
    color: white;
    box-shadow: var(--shadow-md);
  }

  :deep(.el-radio-button:first-child .el-radio-button__inner) {
    border-radius: var(--radius-md) 0 0 var(--radius-md);
  }

  :deep(.el-radio-button:last-child .el-radio-button__inner) {
    border-radius: 0 var(--radius-md) var(--radius-md) 0;
  }
}

@media (max-width: 1200px) {
  .content-wrapper {
    flex-direction: column;
    height: auto;
  }
  
  .tree-panel {
    width: 100%;
    max-height: 300px;
  }
  
  .detail-panel {
    min-height: 500px;
  }
}
</style>
