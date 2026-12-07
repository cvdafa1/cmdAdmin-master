<template>
  <div class="page-container">
    <div class="content-wrapper">
      <!-- 左侧部门树 -->
      <div class="dept-panel">
        <div class="panel-header">
          <div class="title-area">
            <el-icon :size="18" class="title-icon"><OfficeBuilding /></el-icon>
            <span class="main-title">部门列表</span>
          </div>
          <el-tooltip content="刷新">
            <el-icon class="action-icon" @click="loadDeptTree"><Refresh /></el-icon>
          </el-tooltip>
        </div>
        <div class="tree-content">
          <el-tree
            ref="deptTreeRef"
            :data="deptTree"
            :props="{ label: 'name', children: 'children' }"
            node-key="id"
            highlight-current
            default-expand-all
            @node-click="handleDeptClick"
          >
            <template #default="{ node }">
              <span class="tree-node">
                <el-icon><OfficeBuilding /></el-icon>
                <span class="node-label">{{ node.label }}</span>
              </span>
            </template>
          </el-tree>
        </div>
      </div>

      <!-- 右侧用户列表 -->
      <div class="user-panel">
        <div class="table-section">
          <!-- 头部：标题 + 搜索 + 操作 -->
          <div class="section-header">
            <div class="header-main">
              <div class="title-area">
                <el-icon :size="22" class="title-icon"><User /></el-icon>
                <div class="title-text">
                  <span class="main-title">用户管理</span>
                  <span class="sub-title">管理系统用户和权限分配</span>
                </div>
              </div>
              
              <!-- 搜索区域 -->
              <div class="search-area">
                <el-input
                  v-model="queryParams.username"
                  placeholder="用户名"
                  clearable
                  class="search-input"
                  @keyup.enter="handleQuery"
                >
                  <template #prefix>
                    <el-icon><User /></el-icon>
                  </template>
                </el-input>
                <el-input
                  v-model="queryParams.nickname"
                  placeholder="昵称"
                  clearable
                  class="search-input"
                  @keyup.enter="handleQuery"
                >
                  <template #prefix>
                    <el-icon><Avatar /></el-icon>
                  </template>
                </el-input>
                <el-select v-model="queryParams.status" placeholder="状态" clearable class="search-select" popper-append-to-body>
                  <el-option label="启用" value="0" />
                  <el-option label="禁用" value="1" />
                </el-select>
                <el-button type="primary" @click="handleQuery">
                  <el-icon><Search /></el-icon>搜索
                </el-button>
                <el-button @click="resetQuery">
                  <el-icon><Refresh /></el-icon>重置
                </el-button>
              </div>
            </div>
            
            <!-- 操作按钮 -->
            <div class="header-actions">
              <el-button v-permission="'system:user:save'" type="primary" @click="handleAdd">
                <el-icon><Plus /></el-icon>新增
              </el-button>
              <el-button v-permission="'system:user:delete'" type="danger" :disabled="!selectedIds.length" @click="handleBatchDelete">
                <el-icon><Delete /></el-icon>删除
              </el-button>
              <el-tooltip content="刷新">
                <el-icon class="action-icon" @click="getList"><Refresh /></el-icon>
              </el-tooltip>
            </div>
          </div>

          <el-table
            v-loading="loading"
            :data="tableData"
            stripe
            @selection-change="handleSelectionChange"
            class="user-table"
          >
            <el-table-column type="selection" width="50" align="center" />
            <el-table-column label="用户名" prop="username" min-width="180" show-overflow-tooltip />
            <el-table-column label="昵称" prop="nickname" min-width="180" show-overflow-tooltip />
            <el-table-column label="手机号" prop="phone" min-width="140" />
            <el-table-column label="状态" width="100" align="center">
              <template #default="{ row }">
                <el-switch
                  v-model="row.status"
                  active-value="0"
                  inactive-value="1"
                  @change="handleStatusChange(row)"
                />
              </template>
            </el-table-column>
            <el-table-column label="创建时间" min-width="180">
              <template #default="{ row }">
                {{ formatDate(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right" align="center">
              <template #default="{ row }">
                <el-button v-permission="'system:user:save'" type="primary" link @click="handleEdit(row)">
                  <el-icon><Edit /></el-icon>修改
                </el-button>
                <el-button v-permission="'system:user:delete'" type="danger" link @click="handleDelete(row)">
                  <el-icon><Delete /></el-icon>删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="queryParams.pageNum"
              v-model:page-size="queryParams.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="getList"
              @current-change="getList"
            />
          </div>
        </div>
      </div>
    </div>

    <!-- 新增/修改弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="form.username" placeholder="请输入用户名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="form.nickname" placeholder="请输入昵称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入手机号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="部门" prop="deptId">
              <el-tree-select
                v-model="form.deptId"
                :data="deptOptions"
                :props="{ label: 'name', value: 'id' }"
                placeholder="请选择部门"
                clearable
                popper-append-to-body
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="岗位" prop="postIds">
              <el-select v-model="form.postIds" multiple placeholder="请选择岗位" style="width: 100%" popper-append-to-body>
                <el-option
                  v-for="item in postOptions"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="角色" prop="roleIds">
          <el-select v-model="form.roleIds" multiple placeholder="请选择角色" style="width: 100%" popper-append-to-body>
            <el-option
              v-for="item in roleOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="性别" prop="sex">
          <DictRadio v-model="form.sex" dictType="sys_user_sex" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <DictRadio v-model="form.status" dictType="sys_user_status" />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Delete, Edit, OfficeBuilding, User, Avatar } from '@element-plus/icons-vue'
import { useSystemStore } from '@/stores/system'
import type { User as UserType } from '@/stores/system'
import { userApi } from '@/services/modules/user'
import DictRadio from '@/components/Dict/DictRadio.vue'

const systemStore = useSystemStore()

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  username: '',
  nickname: '',
  status: undefined as string | undefined,
  deptId: '' as string | undefined
})

// 表格数据
const loading = ref(false)
const tableData = ref<UserType[]>([])
const total = ref(0)
const selectedIds = ref<string[]>([])

// 部门树
const deptTreeRef = ref()
const deptTree = ref<any[]>([])

// 选项数据
const deptOptions = ref<any[]>([])
const roleOptions = ref<any[]>([])
const postOptions = ref<any[]>([])
const optionsLoaded = ref(false)

// 弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const form = reactive<Partial<UserType>>({
  id: '',
  username: '',
  nickname: '',
  email: '',
  phone: '',
  deptId: '',
  postIds: [],
  roleIds: [],
  sex: '1',
  status: '0'
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }]
}

// 加载部门树
const loadDeptTree = async () => {
  const res = await systemStore.deptQuery()
  deptTree.value = res.rows
  deptOptions.value = res.rows
}

// 加载角色和岗位选项（只加载一次）
const loadRoleAndPostOptions = async () => {
  if (optionsLoaded.value) return
  const [roleRes, postRes] = await Promise.all([
    systemStore.roleQuery({}),
    systemStore.postQuery({})
  ])
  roleOptions.value = roleRes.rows
  postOptions.value = postRes.rows
  optionsLoaded.value = true
}

// 点击部门节点
const handleDeptClick = (data: any) => {
  queryParams.deptId = data.id
  queryParams.pageNum = 1
  getList()
}

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: queryParams.pageNum,
      pageSize: queryParams.pageSize,
      username: queryParams.username,
      nickname: queryParams.nickname,
      status: queryParams.status,
      deptId: queryParams.deptId
    }
    const res = await systemStore.userQuery(params)
    tableData.value = res.rows
    total.value = res.total
  } finally {
    loading.value = false
  }
}

// 查询
const handleQuery = () => {
  queryParams.pageNum = 1
  getList()
}

// 重置
const resetQuery = () => {
  queryParams.username = ''
  queryParams.nickname = ''
  queryParams.status = undefined
  queryParams.deptId = ''
  if (deptTreeRef.value) {
    deptTreeRef.value.setCurrentKey(null)
  }
  handleQuery()
}

// 多选
const handleSelectionChange = (selection: UserType[]) => {
  selectedIds.value = selection.map(item => item.id)
}

// 格式化日期
const formatDate = (date: string | Date) => {
  if (!date) return '-'
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  const seconds = String(d.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// 状态变更
const handleStatusChange = async (row: UserType) => {
  await userApi.updateStatus(row.id, row.status)
  ElMessage.success('状态更新成功')
}

// 新增
const handleAdd = async () => {
  await loadRoleAndPostOptions()
  dialogTitle.value = '新增用户'
  Object.assign(form, {
    id: '',
    username: '',
    nickname: '',
    email: '',
    phone: '',
    deptId: '',
    postIds: [],
    roleIds: [],
    sex: '1',
    status: '0'
  })
  dialogVisible.value = true
}

// 修改
const handleEdit = async (row: UserType) => {
  await loadRoleAndPostOptions()
  dialogTitle.value = '修改用户'
  const userInfo = await systemStore.userGetInfo(row.id)
  Object.assign(form, { ...userInfo })
  dialogVisible.value = true
}

// 删除
const handleDelete = (row: UserType) => {
  ElMessageBox.confirm(`确定要删除用户 "${row.username}" 吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    await systemStore.userDelete([row.id])
    ElMessage.success('删除成功')
    getList()
  })
}

// 批量删除
const handleBatchDelete = () => {
  ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 个用户吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    await systemStore.userDelete(selectedIds.value)
    ElMessage.success('批量删除成功')
    getList()
  })
}

// 提交
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    if (form.id) {
      await systemStore.userUpdate(form)
      ElMessage.success('修改成功')
    } else {
      await systemStore.userAdd(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    getList()
  })
}

onMounted(() => {
  loadDeptTree()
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

.dept-panel {
  width: 260px;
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
    
    .action-icon {
      width: 28px;
      height: 28px;
      border-radius: 6px;
      display: flex;
      align-items: center;
      justify-content: center;
      cursor: pointer;
      color: var(--text-secondary);
      transition: all 0.25s ease;
      
      &:hover {
        color: var(--color-primary);
        background: var(--primary-50);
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
      gap: 8px;
      padding: 8px 12px;
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.25s ease;

      &:hover {
        background-color: var(--primary-50);
      }

      .el-icon {
        color: var(--color-primary);
        font-size: 16px;
      }

      .node-label {
        font-size: 14px;
        color: var(--text-primary);
      }
    }
  }
}

.user-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.table-section {
  background: var(--bg-primary);
  border-radius: var(--radius-xl);
  border: 1px solid var(--border-light);
  box-shadow: var(--shadow-sm);
  display: flex;
  flex-direction: column;
  height: 100%;
}

.section-header {
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-light);
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  background: linear-gradient(135deg, var(--bg-secondary) 0%, var(--bg-primary) 100%);
}

.header-main {
  display: flex;
  align-items: center;
  gap: 24px;
  flex: 1;
  min-width: 0;
}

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
      font-size: 18px;
      font-weight: 600;
      color: var(--text-primary);
      line-height: 1.3;
    }
    
    .sub-title {
      font-size: 12px;
      color: var(--text-tertiary);
    }
  }
}

.search-area {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: nowrap;
  flex: 1;
  min-width: 0;

  .search-input {
    flex: 1;
    min-width: 100px;
  }
  
  .search-select {
    width: 80px;
    min-width: 80px;
  }
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  
  .action-icon {
    width: 32px;
    height: 32px;
    border-radius: 8px;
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
    }
  }
}

.user-table {
  flex: 1;
  width: 100%;

  :deep(.el-table__header-wrapper) {
    th {
      background-color: var(--bg-secondary);
      font-weight: 600;
      color: var(--text-primary);
    }
  }

  :deep(.el-table__body-wrapper) {
    td {
      padding: 12px 0;
    }
  }

  :deep(.el-table__inner-wrapper) {
    width: 100%;
  }
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding: 16px 24px;
  border-top: 1px solid var(--border-light);
  background: var(--bg-secondary);
}

@media (max-width: 1200px) {
  .content-wrapper {
    flex-direction: column;
    height: auto;
  }

  .dept-panel {
    width: 100%;
    max-height: 300px;
  }

  .section-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .header-actions {
    width: 100%;
    justify-content: flex-end;
  }
}

@media (max-width: 768px) {
  .search-area {
    .search-input,
    .search-select {
      width: 100%;
    }
  }
}

/* 修复下拉框被遮挡的问题 */
:deep(.el-select-dropdown),
:deep(.el-tree-select-dropdown) {
  z-index: 9999 !important;
}
</style>