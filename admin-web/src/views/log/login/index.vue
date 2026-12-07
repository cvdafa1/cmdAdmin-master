<template>
  <div class="page-container">
    <div class="content-wrapper">
      <!-- 表格区域 -->
      <div class="table-section">
        <!-- 头部：标题 + 搜索 + 操作 -->
        <div class="section-header">
          <div class="header-main">
            <div class="title-area">
              <el-icon :size="22" class="title-icon"><Key /></el-icon>
              <div class="title-text">
                <span class="main-title">登录日志</span>
                <span class="sub-title">查看用户登录历史记录</span>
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
                v-model="queryParams.ip"
                placeholder="IP地址"
                clearable
                class="search-input"
                @keyup.enter="handleQuery"
              >
                <template #prefix>
                  <el-icon><Monitor /></el-icon>
                </template>
              </el-input>
              <el-select v-model="queryParams.status" placeholder="状态" clearable class="search-select">
                <el-option label="成功" :value="1" />
                <el-option label="失败" :value="0" />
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
            <el-button v-permission="'system:log:login:clear'" type="warning" @click="handleClear">
              <el-icon><DeleteFilled /></el-icon>清空
            </el-button>
            <el-tooltip content="刷新">
              <el-icon class="action-icon" @click="getList"><Refresh /></el-icon>
            </el-tooltip>
          </div>
        </div>

        <el-table v-loading="loading" :data="tableData" stripe class="log-table">
          <el-table-column label="用户名" prop="username" width="120" />
          <el-table-column label="IP地址" prop="ip" width="130" />
          <el-table-column label="登录地点" prop="location" width="120" />
          <el-table-column label="浏览器" prop="browser" min-width="150" />
          <el-table-column label="操作系统" prop="os" width="120" />
          <el-table-column label="状态" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                {{ row.status === 1 ? '成功' : '失败' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="提示消息" prop="msg" min-width="150" show-overflow-tooltip />
          <el-table-column label="登录时间" width="180">
            <template #default="{ row }">
              {{ formatDate(row.loginTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right" align="center">
            <template #default="{ row }">
              <el-button type="primary" link @click="handleView(row)">
                <el-icon><View /></el-icon>详情
              </el-button>
              <el-button v-permission="'system:log:login:delete'" type="danger" link @click="handleDelete(row)">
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

    <el-dialog v-model="viewVisible" title="登录日志详情" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="用户名">{{ viewData.username }}</el-descriptions-item>
        <el-descriptions-item label="IP地址">{{ viewData.ip }}</el-descriptions-item>
        <el-descriptions-item label="登录地点">{{ viewData.location }}</el-descriptions-item>
        <el-descriptions-item label="浏览器">{{ viewData.browser }}</el-descriptions-item>
        <el-descriptions-item label="操作系统">{{ viewData.os }}</el-descriptions-item>
        <el-descriptions-item label="登录状态">
          <el-tag :type="viewData.status === 0 ? 'danger' : 'success'">
            {{ viewData.status === 0 ? '失败' : '成功' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="提示消息">{{ viewData.msg }}</el-descriptions-item>
        <el-descriptions-item label="登录时间">{{ formatDate(viewData.loginTime || '') }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, DeleteFilled, Delete, View, Key, User, Monitor } from '@element-plus/icons-vue'
import { useSystemStore } from '@/stores/system'
import type { LoginLog } from '@/stores/system'

const systemStore = useSystemStore()

const queryParams = reactive({ pageNum: 1, pageSize: 10, username: '', ip: '', status: undefined as number | undefined })
const loading = ref(false)
const tableData = ref<LoginLog[]>([])
const total = ref(0)

const viewVisible = ref(false)
const viewData = reactive<Partial<LoginLog>>({})

const getList = async () => {
  loading.value = true
  const res = await systemStore.loginLogQuery(queryParams)
  tableData.value = res.rows
  total.value = res.total
  loading.value = false
}

const handleQuery = () => { queryParams.pageNum = 1; getList() }
const resetQuery = () => { queryParams.username = ''; queryParams.ip = ''; queryParams.status = undefined; handleQuery() }

const handleView = (row: LoginLog) => {
  Object.assign(viewData, { ...row })
  viewVisible.value = true
}

const handleDelete = (row: LoginLog) => {
  ElMessageBox.confirm(`确定要删除该登录日志吗？`, '提示', { type: 'warning' }).then(async () => {
    await systemStore.loginLogDelete([row.id])
    ElMessage.success('删除成功')
    getList()
  })
}

const handleClear = () => {
  ElMessageBox.confirm('确定要清空所有登录日志吗？', '提示', { type: 'warning' }).then(() => {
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

onMounted(() => getList())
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
  
  .search-input,
  .search-select {
    width: 140px;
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
    
    .search-input,
    .search-select {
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
