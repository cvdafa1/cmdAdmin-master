<template>
  <div class="page-container">
    <div class="content-wrapper">
      <!-- 表格区域 -->
      <div class="table-section">
        <!-- 头部：标题 + 搜索 + 操作 -->
        <div class="section-header">
          <div class="header-main">
            <div class="title-area">
              <el-icon :size="22" class="title-icon"><User /></el-icon>
              <div class="title-text">
                <span class="main-title">岗位管理</span>
                <span class="sub-title">管理系统岗位信息</span>
              </div>
            </div>
            
            <!-- 搜索区域 -->
            <div class="search-area">
              <el-input
                v-model="queryParams.name"
                placeholder="岗位名称"
                clearable
                class="search-input"
                @keyup.enter="handleQuery"
              >
                <template #prefix>
                  <el-icon><User /></el-icon>
                </template>
              </el-input>
              <el-input
                v-model="queryParams.code"
                placeholder="岗位编码"
                clearable
                class="search-input"
                @keyup.enter="handleQuery"
              >
                <template #prefix>
                  <el-icon><Key /></el-icon>
                </template>
              </el-input>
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
            <el-button v-permission="'system:post:save'" type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>新增
            </el-button>
            <el-button v-permission="'system:post:delete'" type="danger" :disabled="!selectedIds.length" @click="handleBatchDelete">
              <el-icon><Delete /></el-icon>删除
            </el-button>
            <el-tooltip content="刷新">
              <el-icon class="action-icon" @click="getList()"><Refresh /></el-icon>
            </el-tooltip>
          </div>
        </div>

        <el-table
          v-loading="loading"
          :data="tableData"
          stripe
          @selection-change="handleSelectionChange"
          class="post-table"
        >
          <el-table-column type="selection" width="55" />
          <el-table-column label="岗位名称" prop="name" min-width="150" />
          <el-table-column label="岗位编码" prop="code" min-width="150" />
          <el-table-column label="排序" prop="sort" width="80" align="center" />
          <el-table-column label="状态" width="80" align="center">
            <template #default="{ row }">
              <el-switch
                v-model="row.status"
                active-value="0"
                inactive-value="1"
                @change="handleStatusChange(row)"
              />
            </template>
          </el-table-column>
          <el-table-column label="创建时间" width="180">
            <template #default="{ row }">
              {{ formatDate(row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right" align="center">
            <template #default="{ row }">
              <el-button v-permission="'system:post:save'" type="primary" link @click="handleEdit(row)">
                <el-icon><Edit /></el-icon>修改
              </el-button>
              <el-button v-permission="'system:post:delete'" type="danger" link @click="handleDelete(row)">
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
            @size-change="getList()"
            @current-change="getList()"
          />
        </div>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="岗位名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入岗位名称" />
        </el-form-item>
        <el-form-item label="岗位编码" prop="code">
          <el-input v-model="form.code" placeholder="请输入岗位编码" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="1" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio value="0">启用</el-radio>
            <el-radio value="1">禁用</el-radio>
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Delete, Edit, User, Key } from '@element-plus/icons-vue'
import { useSystemStore } from '@/stores/system'
import type { Post } from '@/stores/system'
import { postApi } from '@/services/modules/post'

const systemStore = useSystemStore()

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  name: '',
  code: ''
})

const loading = ref(false)
const tableData = ref<Post[]>([])
const total = ref(0)
const selectedIds = ref<string[]>([])

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const form = reactive<Partial<Post>>({
  name: '',
  code: '',
  sort: 1,
  status: '0'  // 默认启用
})

const rules = {
  name: [{ required: true, message: '请输入岗位名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入岗位编码', trigger: 'blur' }]
}

const getList = async (onlyPagination = false) => {
  loading.value = true
  try {
    const params = onlyPagination ? {
      pageNum: queryParams.pageNum,
      pageSize: queryParams.pageSize
    } : queryParams
    const res = await systemStore.postQuery(params)
    tableData.value = res.rows
    total.value = res.total
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNum = 1
  getList()
}

const resetQuery = () => {
  queryParams.name = ''
  queryParams.code = ''
  handleQuery()
}

const handleSelectionChange = (selection: Post[]) => {
  selectedIds.value = selection.map(item => item.id)
}

const handleStatusChange = async (row: Post) => {
  await postApi.updateStatus(row.id, row.status)
  ElMessage.success('状态更新成功')
}

const handleAdd = () => {
  dialogTitle.value = '新增岗位'
  Object.assign(form, { id: '', name: '', code: '', sort: 1, status: '0' })  // 默认启用
  dialogVisible.value = true
}

const handleEdit = (row: Post) => {
  dialogTitle.value = '修改岗位'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

const handleDelete = (row: Post) => {
  ElMessageBox.confirm(`确定要删除岗位 "${row.name}" 吗？`, '提示', { type: 'warning' }).then(async () => {
    await systemStore.postDelete([row.id])
    ElMessage.success('删除成功')
    getList()
  })
}

const handleBatchDelete = () => {
  ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 个岗位吗？`, '提示', { type: 'warning' }).then(async () => {
    await systemStore.postDelete(selectedIds.value)
    ElMessage.success('批量删除成功')
    getList()
  })
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    if (form.id) {
      await systemStore.postUpdate(form)
      ElMessage.success('修改成功')
    } else {
      await systemStore.postAdd(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    getList()
  })
}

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

onMounted(() => {
  getList(true)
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
  gap: 20px;
  flex-wrap: wrap;
  background: linear-gradient(135deg, var(--bg-secondary) 0%, var(--bg-primary) 100%);
}

.header-main {
  display: flex;
  align-items: center;
  gap: 32px;
  flex: 1;
  flex-wrap: wrap;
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
  gap: 10px;
  flex-wrap: wrap;
  
  .search-input {
    width: 160px;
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

.post-table {
  flex: 1;
  padding: 0 4px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding: 16px 24px;
  border-top: 1px solid var(--border-light);
  background: var(--bg-secondary);
}

@media (max-width: 768px) {
  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .header-main {
    flex-direction: column;
    align-items: flex-start;
    width: 100%;
  }
  
  .search-area {
    width: 100%;
    
    .search-input {
      flex: 1;
      min-width: 120px;
    }
  }
  
  .header-actions {
    width: 100%;
    justify-content: flex-end;
  }
}
</style>
