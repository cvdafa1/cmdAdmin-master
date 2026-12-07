<template>
  <div class="page-container">
    <div class="section-header">
      <div class="header-main">
        <div class="title-area">
          <el-icon :size="22" class="title-icon"><Bell /></el-icon>
          <div class="title-text">
            <span class="main-title">通知公告</span>
            <span class="sub-title">管理系统通知和公告信息</span>
          </div>
        </div>

        <!-- 搜索区域 -->
        <div class="search-area">
          <el-input
            v-model="queryParams.title"
            placeholder="公告标题"
            clearable
            class="search-input"
            @keyup.enter="handleQuery"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select v-model="queryParams.type" placeholder="类型" clearable class="search-select" popper-append-to-body>
            <el-option label="通知" :value="1" />
            <el-option label="公告" :value="2" />
          </el-select>
          <el-select v-model="queryParams.status" placeholder="状态" clearable class="search-select" popper-append-to-body>
            <el-option label="已发布" :value="1" />
            <el-option label="草稿" :value="0" />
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
        <el-button v-permission="'system:notice:save'" type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增
        </el-button>
        <el-button v-permission="'system:notice:delete'" type="danger" :disabled="!selectedIds.length" @click="handleBatchDelete">
          <el-icon><Delete /></el-icon>删除
        </el-button>
        <el-tooltip content="刷新">
          <el-icon class="action-icon" @click="getList"><Refresh /></el-icon>
        </el-tooltip>
      </div>
    </div>

    <!-- 表格区域 -->
    <div class="table-section">
      <el-table
        v-loading="loading"
        :data="tableData"
        stripe
        @selection-change="handleSelectionChange"
        class="notice-table"
      >
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column label="公告标题" prop="title" min-width="200" show-overflow-tooltip />
        <el-table-column label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.type === 1 ? 'primary' : 'success'" size="small">
              {{ row.type === 1 ? '通知' : '公告' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="发布人" prop="publisher" width="120" />
        <el-table-column label="发布时间" min-width="180">
          <template #default="{ row }">
            {{ formatDate(row.publishTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">
              <el-icon><View /></el-icon>查看
            </el-button>
            <el-button v-permission="'system:notice:save'" type="primary" link @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>修改
            </el-button>
            <el-button v-permission="'system:notice:publish'" v-if="row.status === 0" type="primary" link @click="handlePublish(row)">
              <el-icon><Promotion /></el-icon>发布
            </el-button>
            <el-button v-permission="'system:notice:delete'" type="danger" link @click="handleDelete(row)">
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

    <!-- 新增/修改弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="公告类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio :value="1">通知</el-radio>
            <el-radio :value="2">公告</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="公告内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="6" placeholder="请输入公告内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">保存</el-button>
        <el-button v-if="!form.id || form.status === '0'" type="success" @click="handleSubmitAndPublish">保存并发布</el-button>
      </template>
    </el-dialog>

    <!-- 查看弹窗 -->
    <el-dialog v-model="viewVisible" title="公告详情" width="600px">
      <div class="notice-detail">
        <h3 class="notice-title">{{ viewData.title }}</h3>
        <div class="notice-meta">
          <el-tag :type="viewData.type === 1 ? 'primary' : 'success'" size="small">
            {{ viewData.type === 1 ? '通知' : '公告' }}
          </el-tag>
          <span class="meta-item">
            <el-icon><User /></el-icon>
            发布人: {{ viewData.publisher }}
          </span>
          <span class="meta-item">
            <el-icon><Clock /></el-icon>
            发布时间: {{ viewData.publishTime }}
          </span>
        </div>
        <div class="notice-content">{{ viewData.content }}</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Delete, Edit, Bell, View, Promotion, User, Clock } from '@element-plus/icons-vue'
import { useSystemStore } from '@/stores/system'
import type { Notice } from '@/stores/system'

const systemStore = useSystemStore()

const queryParams = reactive({ pageNum: 1, pageSize: 10, title: '', type: undefined as number | undefined, status: undefined as number | undefined })
const loading = ref(false)
const tableData = ref<Notice[]>([])
const total = ref(0)
const selectedIds = ref<string[]>([])

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const form = reactive<Partial<Notice>>({
  id: '',
  title: '',
  content: '',
  type: 1,
  status: '0'
})
const rules = { title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }], content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }] }

const viewVisible = ref(false)
const viewData = reactive<Partial<Notice>>({})

const getList = async () => {
  loading.value = true
  const res = await systemStore.noticeQuery(queryParams)
  tableData.value = res.rows
  total.value = res.total
  loading.value = false
}

const handleQuery = () => { queryParams.pageNum = 1; getList() }
const resetQuery = () => { queryParams.title = ''; queryParams.type = undefined; queryParams.status = undefined; handleQuery() }
const handleSelectionChange = (selection: Notice[]) => { selectedIds.value = selection.map(item => item.id) }

const handleAdd = () => {
  dialogTitle.value = '新增公告'
  Object.assign(form, { id: '', title: '', content: '', type: 1, status: '0' })
  dialogVisible.value = true
}

const handleEdit = (row: Notice) => {
  dialogTitle.value = '修改公告'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

const handleView = (row: Notice) => {
  Object.assign(viewData, { ...row })
  viewVisible.value = true
}

const handlePublish = async (row: Notice) => {
  await systemStore.noticeUpdate({ id: row.id, status: '1' })
  ElMessage.success('发布成功')
  getList()
}

const handleDelete = (row: Notice) => {
  ElMessageBox.confirm(`确定要删除公告 "${row.title}" 吗？`, '提示', { type: 'warning' }).then(async () => {
    await systemStore.noticeDelete([row.id])
    ElMessage.success('删除成功')
    getList()
  })
}

const handleBatchDelete = () => {
  ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 个公告吗？`, '提示', { type: 'warning' }).then(async () => {
    await systemStore.noticeDelete(selectedIds.value)
    ElMessage.success('批量删除成功')
    getList()
  })
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    if (form.id) {
      await systemStore.noticeUpdate(form)
      ElMessage.success('修改成功')
    } else {
      await systemStore.noticeAdd(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    getList()
  })
}

const handleSubmitAndPublish = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    const data = { ...form, status: '1' }
    if (form.id) {
      await systemStore.noticeUpdate(data)
    } else {
      await systemStore.noticeAdd(data)
    }
    ElMessage.success('发布成功')
    dialogVisible.value = false
    getList()
  })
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

onMounted(() => getList())
</script>

<style scoped lang="scss">
.page-container {
  padding: 20px;
  background-color: var(--bg-primary);
  min-height: calc(100vh - 60px);

  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    padding: 20px 24px;
    background: var(--card-bg);
    border-radius: 12px;
    box-shadow: var(--shadow-sm);

    .header-main {
      display: flex;
      align-items: center;
      gap: 32px;
      flex: 1;

      .title-area {
        display: flex;
        align-items: center;
        gap: 12px;

        .title-icon {
          color: var(--primary-color);
        }

        .title-text {
          display: flex;
          flex-direction: column;
          gap: 4px;

          .main-title {
            font-size: 20px;
            font-weight: 600;
            color: var(--text-primary);
          }

          .sub-title {
            font-size: 13px;
            color: var(--text-secondary);
          }
        }
      }

      .search-area {
        display: flex;
        align-items: center;
        gap: 10px;

        .search-input,
        .search-select {
          width: 150px;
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
          color: var(--primary-color);
          background: var(--primary-50);
        }
      }
    }
  }

  .table-section {
    background: var(--card-bg);
    border-radius: 12px;
    box-shadow: var(--shadow-sm);
    display: flex;
    flex-direction: column;
    overflow: hidden;

    .notice-table {
      flex: 1;

      :deep(.el-table__header-wrapper) {
        th {
          background-color: var(--bg-secondary);
          font-weight: 600;
          color: var(--text-primary);
        }
      }
    }

    .pagination-wrapper {
      display: flex;
      justify-content: flex-end;
      padding: 16px 24px;
      border-top: 1px solid var(--border-light);
      background: var(--bg-secondary);
    }
  }

  .notice-detail {
    .notice-title {
      margin: 0 0 16px 0;
      font-size: 20px;
      font-weight: 600;
      color: var(--text-primary);
    }

    .notice-meta {
      display: flex;
      align-items: center;
      gap: 16px;
      margin-bottom: 20px;
      padding-bottom: 16px;
      border-bottom: 1px solid var(--border-light);

      .meta-item {
        display: flex;
        align-items: center;
        gap: 4px;
        color: var(--text-secondary);
        font-size: 14px;

        .el-icon {
          color: var(--text-tertiary);
        }
      }
    }

    .notice-content {
      line-height: 1.8;
      white-space: pre-wrap;
      color: var(--text-primary);
      font-size: 14px;
    }
  }
}

@media (max-width: 1200px) {
  .page-container {
    .section-header {
      flex-direction: column;
      align-items: flex-start;
      gap: 16px;

      .header-main {
        flex-direction: column;
        align-items: flex-start;
        width: 100%;

        .search-area {
          width: 100%;
          flex-wrap: wrap;
        }
      }

      .header-actions {
        width: 100%;
        justify-content: flex-end;
      }
    }
  }
}
</style>
