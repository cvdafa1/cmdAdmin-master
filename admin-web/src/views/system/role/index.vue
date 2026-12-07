<template>
  <div class="role-management">
    <!-- 左侧角色列表 -->
    <div class="role-sidebar">
      <div class="sidebar-header">
        <h3 class="sidebar-title">角色列表</h3>
        <el-button type="primary" size="small" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          添加
        </el-button>
      </div>
      <div class="role-list">
        <div
          v-for="role in roleList"
          :key="role.id"
          class="role-item"
          :class="{ active: currentRole?.id === role.id, disabled: role.status === '1' }"
          @click="selectRole(role)"
        >
          <div class="role-info-row">
            <span class="role-name">{{ role.name }}</span>
            <el-tag v-if="role.status === '1'" type="danger" size="small">停用</el-tag>
          </div>
          <el-dropdown trigger="click" @command="(cmd: string) => handleCommand(cmd, role)">
            <el-icon class="more-icon"><MoreFilled /></el-icon>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="edit">编辑</el-dropdown-item>
                <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </div>

    <!-- 右侧权限配置 -->
    <div class="role-content">
      <div v-if="currentRole" class="content-wrapper">
        <!-- 角色信息头部 -->
        <div class="content-header">
          <div class="role-info">
            <h2 class="role-title">{{ currentRole.name }}</h2>
            <el-tag v-if="currentRole.code" size="small" type="info">{{ currentRole.code }}</el-tag>
          </div>
          <el-button type="primary" @click="handleSavePermission">
            <el-icon><Check /></el-icon>
            保存
          </el-button>
        </div>

        <!-- 标签页 -->
        <el-tabs v-model="activeTab" class="permission-tabs" @tab-change="handleTabChange">
          <el-tab-pane label="功能权限" name="menu">
            <div class="permission-desc">设置角色对应的功能操作、后台管理权限</div>
            <div class="permission-tree">
              <el-tree
                ref="menuTreeRef"
                :data="menuTreeData"
                node-key="id"
                show-checkbox
                default-expand-all
                :default-checked-keys="checkedMenus"
                :props="{ label: 'name', children: 'children' }"
                @check="handleMenuCheck"
                @check-change="handleCheckChange"
              >
                <template #default="{ node, data }">
                  <div class="tree-node">
                    <span class="node-label">{{ node.label }}</span>
                    <!-- 按钮权限复选框组 -->
                    <div v-if="data.buttons && data.buttons.length > 0" class="button-perms">
                      <el-checkbox-group v-model="checkedButtons[data.id]">
                        <el-checkbox
                          v-for="btn in data.buttons"
                          :key="btn.id"
                          :value="btn.id"
                          @change="(val: boolean) => handleButtonChange(val, data, btn)"
                          @click.stop
                        >
                          {{ btn.name }}
                        </el-checkbox>
                      </el-checkbox-group>
                    </div>
                  </div>
                </template>
              </el-tree>
            </div>
          </el-tab-pane>

          <el-tab-pane label="数据范围" name="dataScope">
            <div class="data-scope-content">
              <el-radio-group v-model="dataScope" vertical>
                <el-radio value="1">全部数据权限</el-radio>
                <el-radio value="2">自定义数据权限</el-radio>
                <el-radio value="3">本部门数据权限</el-radio>
                <el-radio value="4">本部门及以下数据权限</el-radio>
                <el-radio value="5">仅本人数据权限</el-radio>
              </el-radio-group>
              <div v-if="dataScope === '2'" class="dept-tree-wrapper">
                <el-tree
                  ref="deptTreeRef"
                  :data="deptTreeData"
                  node-key="id"
                  show-checkbox
                  :default-checked-keys="checkedDepts"
                  :props="{ label: 'name', children: 'children' }"
                />
              </div>
            </div>
          </el-tab-pane>

          <el-tab-pane label="用户列表" name="users">
            <div class="user-list-content">
              <el-table :data="roleUsers" stripe v-loading="usersLoading">
                <el-table-column type="selection" width="55" />
                <el-table-column label="用户名" prop="username" />
                <el-table-column label="昵称" prop="nickname" />
                <el-table-column label="手机号" prop="phone" />
                <el-table-column label="状态" width="100">
                  <template #default="{ row }">
                    <DictTag :value="row.status" dictType="sys_user_status" />
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="100">
                  <template #default="{ row }">
                    <el-button type="danger" link @click="removeUser(row)">移除</el-button>
                  </template>
                </el-table-column>
              </el-table>
              <!-- 分页 -->
              <div class="pagination-wrapper">
                <el-pagination
                  v-model:current-page="userPageNum"
                  v-model:page-size="userPageSize"
                  :page-sizes="[10, 20, 50, 100]"
                  :total="userTotal"
                  layout="total, sizes, prev, pager, next, jumper"
                  @size-change="handleUserSizeChange"
                  @current-change="handleUserCurrentChange"
                />
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>

      <!-- 空状态 -->
      <div v-else class="empty-state">
        <el-empty description="请选择左侧角色查看权限配置" />
      </div>
    </div>

    <!-- 新增/编辑角色弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑角色' : '新增角色'"
      width="500px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="角色名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色编码" prop="code">
          <el-input v-model="form.code" placeholder="请输入角色编码" />
        </el-form-item>
        <el-form-item label="描述" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="'0'">启用</el-radio>
            <el-radio :value="'1'">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, MoreFilled, Check } from '@element-plus/icons-vue'
import { useSystemStore } from '@/stores/system'
import { menuApi } from '@/services/modules/menu'
import { userApi } from '@/services/modules/user'
import { roleApi } from '@/services/modules/role'
import type { Role, Dept } from '@/stores/system'
import DictTag from '@/components/Dict/DictTag.vue'

const systemStore = useSystemStore()

// 角色列表
const roleList = ref<Role[]>([])
const currentRole = ref<Role | null>(null)

// 标签页
const activeTab = ref('menu')

// 菜单树
const menuTreeData = ref<any[]>([])
const menuTreeRef = ref()
const checkedMenus = ref<string[]>([])
const checkedButtons = ref<Record<string, string[]>>({})

// 标志位：是否正在通过代码设置勾选状态，避免循环触发
let isSettingChecked = false

// 数据范围
const dataScope = ref('1')
const deptTreeData = ref<Dept[]>([])
const deptTreeRef = ref()
const checkedDepts = ref<string[]>([])

// 角色用户
const roleUsers = ref<any[]>([])
const usersLoading = ref(false)
const userPageNum = ref(1)
const userPageSize = ref(10)
const userTotal = ref(0)

// 弹窗
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const form = reactive<Partial<Role>>({
  name: '',
  code: '',
  remark: '',
  status: '1'
})

const rules = {
  name: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入角色编码', trigger: 'blur' }]
}

// 获取角色列表（不分页）
const fetchRoleList = async () => {
  try {
    const res = await systemStore.roleQuery({})
    roleList.value = res.rows
    // 默认选中第一个角色
    if (roleList.value.length > 0 && !currentRole.value) {
      selectRole(roleList.value[0])
    }
  } catch (error) {
    ElMessage.error('获取角色列表失败')
  }
}

// 选择角色
const selectRole = async (role: Role) => {
  currentRole.value = role
  activeTab.value = 'menu'

  // 重置权限数据
  checkedMenus.value = []
  checkedButtons.value = {}
  dataScope.value = '1'
  checkedDepts.value = []

  // 重置用户列表数据
  roleUsers.value = []
  userPageNum.value = 1
  userTotal.value = 0

  // 加载菜单树
  await loadMenuTree()

  // 加载角色权限
  await loadRolePermission(role.id)

  // 加载数据范围权限
  await loadRoleDataScope(role.id)

  // 用户列表在切换到该标签页时再加载
}

// 加载菜单树
const loadMenuTree = async () => {
  try {
    // 使用新的接口，后端已经处理好按钮作为属性的结构
    const res = await menuApi.getTreeForRole()
    menuTreeData.value = res
  } catch (error) {
    console.error('加载菜单失败', error)
  }
}

// 加载角色权限
const loadRolePermission = async (roleId: string) => {
  try {
    const menuIds = await systemStore.roleGetMenu(roleId)

    // 分离菜单ID和按钮ID
    const menuIdSet = new Set<string>()
    const buttonIdSet = new Set<string>()

    // 遍历菜单树，收集所有按钮ID
    const collectButtonIds = (menus: any[]) => {
      for (const menu of menus) {
        if (menu.buttons && menu.buttons.length > 0) {
          for (const btn of menu.buttons) {
            buttonIdSet.add(btn.id)
          }
        }
        if (menu.children && menu.children.length > 0) {
          collectButtonIds(menu.children)
        }
      }
    }
    collectButtonIds(menuTreeData.value)

    // 分离菜单和按钮
    for (const id of menuIds) {
      if (buttonIdSet.has(id)) {
        // 是按钮，找到对应的父菜单
        findParentAndAddButton(id)
      } else {
        // 是菜单
        menuIdSet.add(id)
      }
    }

    checkedMenus.value = Array.from(menuIdSet)

    // 根据子菜单选中状态，自动勾选父菜单
    const allCheckedIds = new Set<string>(checkedMenus.value)
    checkParentMenus(menuTreeData.value, allCheckedIds)
    checkedMenus.value = Array.from(allCheckedIds)

    // 设置树选中状态
    await nextTick()
    if (menuTreeRef.value) {
      menuTreeRef.value.setCheckedKeys(checkedMenus.value)
    }
  } catch (error) {
    console.error('加载角色权限失败', error)
  }
}

// 递归检查并勾选父菜单
const checkParentMenus = (menus: any[], checkedIds: Set<string>): boolean => {
  let hasCheckedChild = false

  for (const menu of menus) {
    let currentChecked = checkedIds.has(menu.id)

    // 递归检查子菜单
    if (menu.children && menu.children.length > 0) {
      const childHasChecked = checkParentMenus(menu.children, checkedIds)
      if (childHasChecked) {
        // 如果子菜单有选中的，自动勾选父菜单
        checkedIds.add(menu.id)
        currentChecked = true
      }
    }

    // 检查是否有选中的按钮
    if (menu.buttons && menu.buttons.length > 0) {
      const hasSelectedButtons = checkedButtons.value[menu.id] && checkedButtons.value[menu.id].length > 0
      if (hasSelectedButtons) {
        checkedIds.add(menu.id)
        currentChecked = true
      }
    }

    if (currentChecked) {
      hasCheckedChild = true
    }
  }

  return hasCheckedChild
}

// 找到按钮对应的父菜单并添加到checkedButtons
const findParentAndAddButton = (buttonId: string) => {
  const findInMenus = (menus: any[]): boolean => {
    for (const menu of menus) {
      if (menu.buttons && menu.buttons.length > 0) {
        for (const btn of menu.buttons) {
          if (btn.id === buttonId) {
            if (!checkedButtons.value[menu.id]) {
              checkedButtons.value[menu.id] = []
            }
            if (!checkedButtons.value[menu.id].includes(buttonId)) {
              checkedButtons.value[menu.id].push(buttonId)
            }
            return true
          }
        }
      }
      if (menu.children && menu.children.length > 0) {
        if (findInMenus(menu.children)) {
          return true
        }
      }
    }
    return false
  }
  findInMenus(menuTreeData.value)
}

// 加载角色用户
const loadRoleUsers = async (roleId: string) => {
  usersLoading.value = true
  try {
    const res = await systemStore.getUsersByRole(roleId, {
      pageNum: userPageNum.value,
      pageSize: userPageSize.value
    })
    roleUsers.value = res.rows || []
    userTotal.value = res.total || 0
  } catch (error) {
    console.error('加载角色用户失败', error)
    roleUsers.value = []
    userTotal.value = 0
  } finally {
    usersLoading.value = false
  }
}

// 用户分页大小变化
const handleUserSizeChange = (size: number) => {
  userPageSize.value = size
  userPageNum.value = 1
  if (currentRole.value) {
    loadRoleUsers(currentRole.value.id)
  }
}

// 用户页码变化
const handleUserCurrentChange = (page: number) => {
  userPageNum.value = page
  if (currentRole.value) {
    loadRoleUsers(currentRole.value.id)
  }
}

// 处理标签页切换
const handleTabChange = (tabName: string) => {
  if (tabName === 'users' && currentRole.value && roleUsers.value.length === 0) {
    // 切换到用户列表标签页且数据为空时，加载用户数据
    loadRoleUsers(currentRole.value.id)
  }
}

// 处理菜单勾选状态变化（父子联动）
const handleCheckChange = (data: any, isChecked: boolean) => {
  // 如果是通过代码设置勾选状态，不处理
  if (isSettingChecked) {
    return
  }

  // 只处理叶子节点（没有子菜单的菜单）的按钮
  if (!data.children || data.children.length === 0) {
    if (isChecked) {
      // 勾选当前菜单的按钮
      if (data.buttons && data.buttons.length > 0) {
        checkedButtons.value[data.id] = data.buttons.map((btn: any) => btn.id)
      }
    } else {
      // 取消勾选时，取消当前菜单的按钮
      if (data.buttons && data.buttons.length > 0) {
        checkedButtons.value[data.id] = []
      }
    }
  }
  // 注意：不处理父目录的按钮，因为父目录的状态变化是由子节点引起的
}

// 处理按钮勾选变化
const handleButtonChange = (isChecked: boolean, menu: any, button: any) => {
  if (isChecked) {
    // 设置标志位，避免触发 handleCheckChange
    isSettingChecked = true
    // 勾选按钮时，自动勾选父菜单
    menuTreeRef.value?.setChecked(menu.id, true, false)
    // 重置标志位
    nextTick(() => {
      isSettingChecked = false
    })
  } else {
    // 取消勾选按钮时，延迟检查是否还有选中的按钮或子菜单
    // 使用 nextTick 确保 checkedButtons 已经更新
    nextTick(() => {
      checkAndUncheckParent(menu)
    })
  }
}

// 检查父菜单是否需要取消勾选
const checkAndUncheckParent = (menu: any) => {
  // 检查当前菜单是否还有选中的按钮
  const hasSelectedButtons = checkedButtons.value[menu.id] && checkedButtons.value[menu.id].length > 0

  // 检查是否有选中的子菜单
  let hasSelectedChildren = false
  if (menu.children && menu.children.length > 0) {
    const checkedKeys = menuTreeRef.value?.getCheckedKeys() || []
    for (const child of menu.children) {
      if (checkedKeys.includes(child.id)) {
        hasSelectedChildren = true
        break
      }
    }
  }

  // 如果没有选中的按钮和子菜单，取消勾选当前菜单
  if (!hasSelectedButtons && !hasSelectedChildren) {
    menuTreeRef.value?.setChecked(menu.id, false, false)
  }
}

// 处理菜单勾选（el-tree的check事件）
const handleMenuCheck = (data: any, checked: any) => {
  // 这个事件在check-change之后触发，用于处理一些额外的逻辑
}

// 处理命令
const handleCommand = (command: string, role: Role) => {
  if (command === 'edit') {
    handleEdit(role)
  } else if (command === 'delete') {
    handleDelete(role)
  }
}

// 新增角色
const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: '',
    name: '',
    code: '',
    remark: '',
    status: 1
  })
  dialogVisible.value = true
}

// 编辑角色
const handleEdit = (role: Role) => {
  isEdit.value = true
  Object.assign(form, { ...role })
  dialogVisible.value = true
}

// 删除角色
const handleDelete = (role: Role) => {
  ElMessageBox.confirm(`确定要删除角色 "${role.name}" 吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await systemStore.roleDelete([role.id])
      ElMessage.success('删除成功')
      fetchRoleList()
    } catch (error: any) {
      ElMessage.error(error.message || '删除失败')
    }
  })
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    try {
      if (isEdit.value && form.id) {
        await systemStore.roleUpdate(form)
        ElMessage.success('修改成功')
      } else {
        await systemStore.roleAdd(form)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      fetchRoleList()
    } catch (error) {
      console.error('保存失败', error)
    }
  })
}

// 保存权限
const handleSavePermission = async () => {
  if (!currentRole.value) return

  try {
    // 根据当前激活的标签页决定保存什么权限
    if (activeTab.value === 'menu') {
      // 保存功能权限
      // 获取选中的菜单
      const checkedKeys = menuTreeRef.value?.getCheckedKeys() || []
      const halfCheckedKeys = menuTreeRef.value?.getHalfCheckedKeys() || []
      const allMenuIds = [...checkedKeys, ...halfCheckedKeys]

      // 获取选中的按钮
      const buttonIds: string[] = []
      Object.values(checkedButtons.value).forEach(ids => {
        buttonIds.push(...(ids as string[]))
      })

      // 合并菜单和按钮权限
      const allPermissionIds = [...allMenuIds, ...buttonIds]

      await systemStore.roleSaveMenu(currentRole.value.id, allPermissionIds)
      ElMessage.success('功能权限保存成功')
    } else if (activeTab.value === 'dataScope') {
      // 保存数据范围权限
      const selectedDeptIds = dataScope.value === '2'
        ? deptTreeRef.value?.getCheckedKeys() || []
        : []

      await systemStore.roleSaveDataScope(currentRole.value.id, dataScope.value, selectedDeptIds)
      ElMessage.success('数据范围保存成功')
    }
  } catch (error) {
    ElMessage.error('保存权限失败')
  }
}

// 加载角色数据范围权限
const loadRoleDataScope = async (roleId: string) => {
  try {
    const res = await systemStore.roleGetDataScope(roleId)
    dataScope.value = res.dataScope || '1'
    checkedDepts.value = res.deptIds || []

    // 设置部门树选中状态
    await nextTick()
    if (deptTreeRef.value && checkedDepts.value.length > 0) {
      deptTreeRef.value.setCheckedKeys(checkedDepts.value)
    }
  } catch (error) {
    console.error('加载数据范围权限失败', error)
  }
}

// 移除用户
const removeUser = async (user: any) => {
  if (!currentRole.value) return
  
  try {
    await ElMessageBox.confirm(`确定要将 "${user.username}" 从该角色中移除吗？`, '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    
    // 调用 API 移除用户角色
    await userApi.removeRole(user.id, currentRole.value.id)
    
    ElMessage.success('移除成功')
    
    // 重新加载用户列表
    loadRoleUsers(currentRole.value.id)
  } catch (error: any) {
    // 用户取消或操作失败
    if (error !== 'cancel') {
      console.error('移除用户失败', error)
    }
  }
}

// 加载部门树
const loadDeptTree = async () => {
  try {
    const res = await systemStore.deptQuery()
    deptTreeData.value = res.rows
  } catch (error) {
    console.error('加载部门树失败', error)
  }
}

onMounted(() => {
  fetchRoleList()
  loadDeptTree()
})
</script>

<style scoped lang="scss">
.role-management {
  display: flex;
  height: calc(100vh - 100px);
  background-color: var(--bg-secondary);
  gap: 16px;
  padding: 16px;

  // 左侧角色列表
  .role-sidebar {
    width: 240px;
    background: var(--bg-primary);
    border-radius: 8px;
    box-shadow: var(--shadow-sm);
    display: flex;
    flex-direction: column;

    .sidebar-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 16px;
      border-bottom: 1px solid var(--border-light);

      .sidebar-title {
        margin: 0;
        font-size: 16px;
        font-weight: 600;
        color: var(--text-primary);
      }
    }

    .role-list {
      flex: 1;
      overflow-y: auto;
      padding: 8px;

      .role-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 12px 16px;
        border-radius: 6px;
        cursor: pointer;
        transition: all 0.3s;
        margin-bottom: 4px;

        &:hover {
          background-color: var(--bg-secondary);
        }

        &.active {
          background-color: var(--primary-100);
          color: var(--color-primary);

          .role-name {
            color: var(--color-primary);
            font-weight: 500;
          }
        }

        &.disabled {
          opacity: 0.6;

          .role-name {
            text-decoration: line-through;
            color: var(--text-tertiary);
          }
        }

        .role-info-row {
          display: flex;
          align-items: center;
          gap: 8px;
        }

        .role-name {
          font-size: 14px;
          color: var(--text-secondary);
        }

        .more-icon {
          font-size: 16px;
          color: var(--text-tertiary);
          cursor: pointer;
          padding: 4px;
          border-radius: 4px;

          &:hover {
            background-color: var(--bg-tertiary);
            color: var(--text-secondary);
          }
        }
      }
    }
  }

  // 右侧权限配置
  .role-content {
    flex: 1;
    background: var(--bg-primary);
    border-radius: 8px;
    box-shadow: var(--shadow-sm);
    overflow: hidden;

    .content-wrapper {
      height: 100%;
      display: flex;
      flex-direction: column;

      .content-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 16px 20px;
        border-bottom: 1px solid var(--border-light);

        .role-info {
          display: flex;
          align-items: center;
          gap: 12px;

          .role-title {
            margin: 0;
            font-size: 18px;
            font-weight: 600;
            color: var(--text-primary);
          }
        }
      }

      .permission-tabs {
        flex: 1;
        display: flex;
        flex-direction: column;

        :deep(.el-tabs__header) {
          margin: 0;
          padding: 0 20px;
          border-bottom: 1px solid var(--border-light);
        }

        :deep(.el-tabs__content) {
          flex: 1;
          overflow: auto;
          padding: 20px;
        }

        .permission-desc {
          color: var(--text-tertiary);
          font-size: 14px;
          margin-bottom: 16px;
        }

        .permission-tree {
          max-height: calc(100vh - 280px);
          overflow-y: auto;

          .tree-node {
            display: flex;
            align-items: flex-start;
            flex-wrap: wrap;
            gap: 16px;

            .node-label {
              font-weight: 500;
              color: var(--text-primary);
              white-space: nowrap;
              padding-top: 4px;
            }

            .button-perms {
              display: flex;
              flex-wrap: wrap;
              gap: 8px;
              flex: 1;
              min-width: 0;

              :deep(.el-checkbox) {
                margin-right: 16px;
              }
            }
          }

          :deep(.el-tree-node__content) {
            height: auto;
            min-height: 32px;
            padding: 8px 0;
          }
        }

        .data-scope-content {
          padding: 20px;

          .el-radio-group {
            display: flex;
            flex-direction: column;
            gap: 16px;
          }

          .dept-tree-wrapper {
            margin-top: 20px;
            padding: 16px;
            background-color: var(--bg-secondary);
            border-radius: 8px;
          }
        }

        .user-list-content {
          padding: 20px;

          .pagination-wrapper {
            display: flex;
            justify-content: flex-end;
            padding: 16px 0;
            border-top: 1px solid var(--border-light);
            margin-top: 16px;
          }
        }
      }
    }

    .empty-state {
      height: 100%;
      display: flex;
      align-items: center;
      justify-content: center;
    }
  }
}
</style>
