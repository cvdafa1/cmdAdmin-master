<template>
  <div class="page-container">
    <div class="content-wrapper">
      <!-- 表格区域 -->
      <div class="table-section">
        <!-- 头部：标题 + 搜索 + 操作 -->
        <div class="section-header">
          <div class="header-main">
            <div class="title-area">
              <el-icon :size="22" class="title-icon"><Document /></el-icon>
              <div class="title-text">
                <span class="main-title">数据权限示例</span>
                <span class="sub-title">演示 @DataScope 注解的使用</span>
              </div>
            </div>
            
            <!-- 搜索区域 -->
            <div class="search-area">
              <el-input
                v-model="queryParams.orderNo"
                placeholder="订单编号"
                clearable
                class="search-input"
                @keyup.enter="handleQuery"
              >
                <template #prefix>
                  <el-icon><Document /></el-icon>
                </template>
              </el-input>
              <el-input
                v-model="queryParams.customerName"
                placeholder="客户名称"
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
            <el-tooltip content="刷新">
              <el-icon class="action-icon" @click="getList()"><Refresh /></el-icon>
            </el-tooltip>
          </div>
        </div>

        <el-table
          v-loading="loading"
          :data="tableData"
          stripe
          class="order-table"
        >
          <el-table-column type="index" label="序号" width="60" align="center" />
          <el-table-column label="订单编号" prop="orderNo" min-width="140" />
          <el-table-column label="客户名称" prop="customerName" width="120" />
          <el-table-column label="订单金额" width="120">
            <template #default="{ row }">
              <span style="color: #f56c6c; font-weight: bold;">¥{{ row.amount?.toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="所属部门" width="120">
            <template #default="{ row }">
              <el-tag size="small">{{ row.deptName }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="创建人" prop="createByName" width="100" />
          <el-table-column label="创建时间" width="180">
            <template #default="{ row }">
              {{ formatDate(row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="备注" prop="remark" show-overflow-tooltip />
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Document, User } from '@element-plus/icons-vue'
import { useDemoStore } from '@/stores/demo'

const demoStore = useDemoStore()

const queryParams = reactive({ pageNum: 1, pageSize: 10, orderNo: '', customerName: '' })
const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)

const getList = async (onlyPagination = false) => {
  loading.value = true
  try {
    const params = onlyPagination ? {
      pageNum: queryParams.pageNum,
      pageSize: queryParams.pageSize
    } : queryParams
    
    const res = await demoStore.getOrderList(params)
    tableData.value = res.rows
    total.value = res.total
  } catch (error) {
    ElMessage.error('加载订单失败')
  } finally {
    loading.value = false
  }
}

const handleQuery = () => { queryParams.pageNum = 1; getList() }
const resetQuery = () => { queryParams.orderNo = ''; queryParams.customerName = ''; handleQuery() }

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

.order-table {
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
