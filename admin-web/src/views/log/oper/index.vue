<template>
  <div class="page-container">
    <div class="content-wrapper">
      <!-- 表格区域 -->
      <div class="table-section">
        <!-- 头部：标题 + 搜索 + 操作 -->
        <div class="section-header">
          <div class="header-main">
            <div class="title-area">
              <el-icon :size="22" class="title-icon"><Operation /></el-icon>
              <div class="title-text">
                <span class="main-title">操作日志</span>
                <span class="sub-title">查看用户操作历史记录</span>
              </div>
            </div>
            
            <!-- 搜索区域 -->
            <div class="search-area">
              <el-input
                v-model="queryParams.title"
                placeholder="操作模块"
                clearable
                class="search-input"
                @keyup.enter="handleQuery"
              >
                <template #prefix>
                  <el-icon><Document /></el-icon>
                </template>
              </el-input>
              <el-input
                v-model="queryParams.operName"
                placeholder="操作人员"
                clearable
                class="search-input"
                @keyup.enter="handleQuery"
              >
                <template #prefix>
                  <el-icon><User /></el-icon>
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
            <el-button v-permission="'system:log:oper:clear'" type="warning" @click="handleClear">
              <el-icon><DeleteFilled /></el-icon>清空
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
          class="log-table"
        >
          <el-table-column label="操作模块" prop="title" min-width="150" />
          <el-table-column label="请求方式" prop="requestMethod" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="getMethodType(row.requestMethod)" size="small">{{ row.requestMethod }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作人员" prop="operName" width="120" />
          <el-table-column label="操作IP" prop="operIp" width="130" />
          <el-table-column label="操作地点" prop="operLocation" width="120" />
          <el-table-column label="状态" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                {{ row.status === 1 ? '成功' : '失败' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作时间" width="180">
            <template #default="{ row }">
              {{ formatDate(row.operTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right" align="center">
            <template #default="{ row }">
              <el-button type="primary" link @click="handleView(row)">
                <el-icon><View /></el-icon>详情
              </el-button>
              <el-button v-permission="'system:log:oper:delete'" type="danger" link @click="handleDelete(row)">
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

    <el-dialog v-model="viewVisible" title="操作日志详情" width="600px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="操作模块">{{ viewData.title }}</el-descriptions-item>
        <el-descriptions-item label="请求方法">{{ viewData.method }}</el-descriptions-item>
        <el-descriptions-item label="请求方式">
          <el-tag :type="getMethodType(viewData.requestMethod)" size="small">{{ viewData.requestMethod }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="操作人员">{{ viewData.operName }}</el-descriptions-item>
        <el-descriptions-item label="操作URL">{{ viewData.operUrl }}</el-descriptions-item>
        <el-descriptions-item label="操作IP">{{ viewData.operIp }}</el-descriptions-item>
        <el-descriptions-item label="操作地点">{{ viewData.operLocation }}</el-descriptions-item>
        <el-descriptions-item label="请求参数">
          <pre class="json-content">{{ formatJson(viewData.operParam) }}</pre>
        </el-descriptions-item>
        <el-descriptions-item label="返回结果">
          <pre class="json-content">{{ formatJson(viewData.jsonResult) }}</pre>
        </el-descriptions-item>
        <el-descriptions-item label="操作状态">
          <el-tag :type="viewData.status === 0 ? 'danger' : 'success'">
            {{ viewData.status === 0 ? '失败' : '成功' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item v-if="viewData.errorMsg" label="错误消息">{{ viewData.errorMsg }}</el-descriptions-item>
        <el-descriptions-item label="操作时间">{{ formatDate(viewData.operTime || '') }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Delete, DeleteFilled, View, Operation, Document, User } from '@element-plus/icons-vue'
import { useSystemStore } from '@/stores/system'
import type { OperLog } from '@/stores/system'

const systemStore = useSystemStore()

const queryParams = reactive({ pageNum: 1, pageSize: 10, title: '', operName: '' })
const loading = ref(false)
const tableData = ref<OperLog[]>([])
const total = ref(0)

const viewVisible = ref(false)
const viewData = reactive<Partial<OperLog>>({})

const getList = async (onlyPagination = false) => {
  loading.value = true
  try {
    const params = onlyPagination ? {
      pageNum: queryParams.pageNum,
      pageSize: queryParams.pageSize
    } : queryParams
    const res = await systemStore.operLogQuery(params)
    tableData.value = res.rows
    total.value = res.total
  } finally {
    loading.value = false
  }
}

const handleQuery = () => { queryParams.pageNum = 1; getList() }
const resetQuery = () => { queryParams.title = ''; queryParams.operName = ''; handleQuery() }

const getMethodType = (method?: string) => {
  const map: Record<string, string> = { GET: 'success', POST: 'primary', PUT: 'warning', DELETE: 'danger' }
  return map[method || ''] || 'info'
}

const formatJson = (json?: string) => {
  if (!json) return ''
  try {
    return JSON.stringify(JSON.parse(json), null, 2)
  } catch {
    return json
  }
}

const handleView = (row: OperLog) => {
  Object.assign(viewData, { ...row })
  viewVisible.value = true
}

const handleDelete = (row: OperLog) => {
  ElMessageBox.confirm(`确定要删除该操作日志吗？`, '提示', { type: 'warning' }).then(async () => {
    await systemStore.operLogDelete([row.id])
    ElMessage.success('删除成功')
    getList()
  })
}

const handleClear = () => {
  ElMessageBox.confirm('确定要清空所有操作日志吗？', '提示', { type: 'warning' }).then(() => {
    ElMessage.success('清空成功')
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

onMounted(() => getList(true))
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

.log-table {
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

.json-content {
  background: var(--bg-secondary);
  padding: 12px;
  border-radius: var(--radius-md);
  max-height: 200px;
  overflow: auto;
  font-size: 12px;
  margin: 0;
  color: var(--text-secondary);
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
