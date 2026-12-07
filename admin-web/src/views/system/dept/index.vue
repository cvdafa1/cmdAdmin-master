<template>
  <div class="page-container">
    <div class="content-wrapper">
      <!-- 表格区域 -->
      <div class="table-section">
        <!-- 头部：标题 + 操作 -->
        <div class="section-header">
          <div class="title-area">
            <el-icon :size="22" class="title-icon"><OfficeBuilding /></el-icon>
            <div class="title-text">
              <span class="main-title">部门管理</span>
              <span class="sub-title">管理系统部门组织结构</span>
            </div>
          </div>
          
          <!-- 操作按钮 -->
          <div class="header-actions">
            <el-button v-permission="'system:dept:save'" type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>新增
            </el-button>
            <el-button text @click="expandAll">
              <el-icon><ArrowDown /></el-icon>展开
            </el-button>
            <el-button text @click="collapseAll">
              <el-icon><ArrowUp /></el-icon>折叠
            </el-button>
            <el-tooltip content="刷新">
              <el-icon class="action-icon" @click="getList"><Refresh /></el-icon>
            </el-tooltip>
          </div>
        </div>

        <el-table
          ref="tableRef"
          v-loading="loading"
          :data="deptTreeData"
          row-key="id"
          :tree-props="{ children: 'children' }"
          stripe
          class="dept-table"
        >
          <el-table-column label="部门名称" prop="name" min-width="200" />
          <el-table-column label="负责人" prop="leader" width="120" />
          <el-table-column label="联系电话" prop="phone" width="150" />
          <el-table-column label="邮箱" prop="email" min-width="180" />
          <el-table-column label="排序" prop="sort" width="80" align="center" />
          <el-table-column label="状态" width="80" align="center">
            <template #default="{ row }">
              <el-switch
                v-model="row.status"
                :active-value="'0'"
                :inactive-value="'1'"
                @change="handleStatusChange(row)"
              />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right" align="center">
            <template #default="{ row }">
              <el-button v-permission="'system:dept:save'" type="primary" link @click="handleEdit(row)">
                <el-icon><Edit /></el-icon>修改
              </el-button>
              <el-button v-permission="'system:dept:delete'" type="danger" link @click="handleDelete(row)">
                <el-icon><Delete /></el-icon>删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="上级部门">
          <el-tree-select
            v-model="form.parentId"
            :data="deptOptions"
            :props="{ label: 'name', value: 'id' }"
            placeholder="请选择上级部门"
            clearable
            popper-append-to-body
          />
        </el-form-item>
        <el-form-item label="部门名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入部门名称" />
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="form.leader" placeholder="请输入负责人" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="1" />
        </el-form-item>
        <el-form-item label="状态">
          <DictRadio v-model="form.status" dictType="sys_dept_status" />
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
import { Plus, Edit, Delete, OfficeBuilding, Refresh, ArrowDown, ArrowUp } from '@element-plus/icons-vue'
import { useSystemStore } from '@/stores/system'
import type { Dept } from '@/stores/system'
import DictRadio from '@/components/Dict/DictRadio.vue'

const systemStore = useSystemStore()

const loading = ref(false)
const deptTreeData = ref<any[]>([])
const deptOptions = ref<any[]>([])
const tableRef = ref()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()

const form = reactive<Partial<Dept>>({
  id: '',
  name: '',
  parentId: '',
  sort: 1,
  leader: '',
  phone: '',
  email: '',
  status: '1'
})

const rules = {
  name: [{ required: true, message: '请输入部门名称', trigger: 'blur' }]
}

const getList = async () => {
  loading.value = true
  const res = await systemStore.deptQuery()
  deptTreeData.value = res.rows

  const buildDeptOptions = (deptList: any[]): any[] => {
    let options: any[] = []
    deptList.forEach(dept => {
      options.push({
        id: dept.id,
        name: dept.name,
        children: dept.children ? buildDeptOptions(dept.children) : []
      })
    })
    return options
  }

  deptOptions.value = [{ id: '', name: '顶级部门' }, ...buildDeptOptions(res.rows)]
  loading.value = false
}

const getAllRowIds = (data: any[]): string[] => {
  let ids: string[] = []
  data.forEach(row => {
    ids.push(row.id)
    if (row.children && row.children.length > 0) {
      ids = ids.concat(getAllRowIds(row.children))
    }
  })
  return ids
}

const expandAll = () => {
  if (tableRef.value && deptTreeData.value.length > 0) {
    const expandRows = (rows: any[]) => {
      rows.forEach(row => {
        tableRef.value?.toggleRowExpansion(row, true)
        if (row.children && row.children.length > 0) {
          expandRows(row.children)
        }
      })
    }
    expandRows(deptTreeData.value)
  }
}

const collapseAll = () => {
  if (tableRef.value && deptTreeData.value.length > 0) {
    const collapseRows = (rows: any[]) => {
      rows.forEach(row => {
        tableRef.value?.toggleRowExpansion(row, false)
        if (row.children && row.children.length > 0) {
          collapseRows(row.children)
        }
      })
    }
    collapseRows(deptTreeData.value)
  }
}

const handleStatusChange = async (row: Dept) => {
  await systemStore.deptUpdate({ id: row.id, status: row.status })
  ElMessage.success('状态更新成功')
}

const handleAdd = () => {
  dialogTitle.value = '新增部门'
  Object.assign(form, {
    id: '',
    name: '',
    parentId: '',
    sort: 1,
    leader: '',
    phone: '',
    email: '',
    status: '1'
  })
  dialogVisible.value = true
}

const handleEdit = (row: Dept) => {
  dialogTitle.value = '修改部门'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

const handleDelete = (row: Dept) => {
  ElMessageBox.confirm(`确定要删除部门 "${row.name}" 吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    await systemStore.deptDelete([row.id])
    ElMessage.success('删除成功')
    getList()
  })
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    if (form.id) {
      await systemStore.deptUpdate(form)
      ElMessage.success('修改成功')
    } else {
      await systemStore.deptAdd(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    getList()
  })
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
  flex-direction: column;
}

.table-section {
  background: var(--bg-primary);
  border-radius: var(--radius-xl);
  border: 1px solid var(--border-light);
  box-shadow: var(--shadow-sm);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.section-header {
  padding: 20px 24px;
  border-bottom: 1px solid var(--border-light);
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
  background: linear-gradient(135deg, var(--bg-secondary) 0%, var(--bg-primary) 100%);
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

.dept-table {
  flex: 1;
  padding: 0 4px;
}

@media (max-width: 768px) {
  .section-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .header-actions {
    width: 100%;
    justify-content: flex-end;
    flex-wrap: wrap;
  }
}
</style>
