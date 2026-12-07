<template>
  <div class="page-container">
    <div class="toolbar-right">
      <el-tag type="success" effect="dark">
        运行中
      </el-tag>
    </div>

    <div class="content-wrapper">
      <!-- 统计卡片 -->
      <div class="stats-row">
        <div class="stat-card">
          <div class="stat-icon blue">
            <el-icon><Key /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ cacheStats.keyCount }}</div>
            <div class="stat-label">Key总数</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon green">
            <el-icon><Histogram /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ cacheStats.memory }} MB</div>
            <div class="stat-label">内存占用</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon orange">
            <el-icon><TrendCharts /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ cacheStats.hitRate }}%</div>
            <div class="stat-label">命中率</div>
          </div>
        </div>
      </div>

      <!-- 缓存操作 -->
      <div class="action-card">
        <div class="card-header">
          <div class="header-title">
            <el-icon><Tools /></el-icon>
            <span>缓存操作</span>
          </div>
        </div>
        <div class="card-body">
          <div class="action-content">
            <div class="search-box">
              <el-input v-model="cacheKey" placeholder="请输入缓存Key" clearable>
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-button type="primary" @click="handleQueryCache">
                <el-icon><Search /></el-icon>查询
              </el-button>
            </div>
            <el-button type="danger" @click="handleClearAll">
              <el-icon><DeleteFilled /></el-icon>清空全部缓存
            </el-button>
          </div>
        </div>
      </div>

      <!-- 缓存列表 -->
      <div class="table-card">
        <div class="card-header">
          <div class="header-title">
            <el-icon><List /></el-icon>
            <span>缓存列表</span>
          </div>
          <div class="header-actions">
            <el-button type="danger" size="small" :disabled="!selectedKeys.length" @click="handleBatchDelete">
              <el-icon><Delete /></el-icon>批量删除
            </el-button>
            <el-tooltip content="刷新">
              <el-icon class="action-icon" @click="getCacheList"><Refresh /></el-icon>
            </el-tooltip>
          </div>
        </div>
        <div class="card-body">
          <el-table v-loading="loading" :data="cacheList" stripe @selection-change="handleSelectionChange" class="cache-table">
            <el-table-column type="selection" width="55" />
            <el-table-column label="缓存Key" prop="key" min-width="250" show-overflow-tooltip />
            <el-table-column label="缓存值" prop="value" min-width="300" show-overflow-tooltip />
            <el-table-column label="过期时间" prop="expire" width="150" />
            <el-table-column label="类型" prop="type" width="100">
              <template #default="{ row }">
                <el-tag size="small" type="info">{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click="handleView(row)">
                  <el-icon><View /></el-icon>查看
                </el-button>
                <el-button type="danger" link @click="handleDelete(row)">
                  <el-icon><Delete /></el-icon>删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>

    <!-- 查看缓存弹窗 -->
    <el-dialog v-model="viewVisible" title="缓存详情" width="600px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="缓存Key">{{ viewData.key }}</el-descriptions-item>
        <el-descriptions-item label="缓存值">
          <pre class="cache-value">{{ formatValue(viewData.value) }}</pre>
        </el-descriptions-item>
        <el-descriptions-item label="过期时间">{{ viewData.expire }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ viewData.type }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Delete, DeleteFilled, View, Refresh, Collection, Key, Histogram, TrendCharts, Tools, List, CircleCheck } from '@element-plus/icons-vue'
import { cacheApi } from '@/services/api'

const cacheStats = reactive({ keyCount: 0, memory: 0, hitRate: 0 })
const loading = ref(false)
const cacheList = ref<any[]>([])
const selectedKeys = ref<string[]>([])
const cacheKey = ref('')

const viewVisible = ref(false)
const viewData = reactive({ key: '', value: '', expire: '', type: '' })

const handleSelectionChange = (selection: any[]) => {
  selectedKeys.value = selection.map(item => item.key)
}

const formatValue = (value?: string) => {
  if (!value) return ''
  try {
    return JSON.stringify(JSON.parse(value), null, 2)
  } catch {
    return value
  }
}

const getCacheList = async () => {
  loading.value = true
  try {
    const data = await cacheApi.getCacheList()
    cacheList.value = data
    cacheStats.keyCount = data.length
  } catch (error) {
    ElMessage.error('获取缓存列表失败')
  } finally {
    loading.value = false
  }
}

const handleQueryCache = async () => {
  if (!cacheKey.value) {
    ElMessage.warning('请输入缓存Key')
    return
  }
  try {
    const data = await cacheApi.getCacheInfo(cacheKey.value)
    Object.assign(viewData, data)
    viewVisible.value = true
  } catch (error) {
    ElMessage.error('查询缓存失败')
  }
}

const handleView = (row: any) => {
  Object.assign(viewData, { ...row })
  viewVisible.value = true
}

const handleDelete = async (row: any) => {
  ElMessageBox.confirm(`确定要删除缓存 "${row.key}" 吗？`, '提示', { type: 'warning' }).then(async () => {
    try {
      await cacheApi.deleteCache(row.key)
      ElMessage.success('删除成功')
      getCacheList()
    } catch (error) {
      ElMessage.error('删除缓存失败')
    }
  })
}

const handleBatchDelete = async () => {
  if (selectedKeys.value.length === 0) {
    ElMessage.warning('请选择要删除的缓存')
    return
  }
  ElMessageBox.confirm(`确定要删除选中的 ${selectedKeys.value.length} 个缓存吗？`, '提示', { type: 'warning' }).then(async () => {
    try {
      await cacheApi.batchDeleteCache(selectedKeys.value)
      ElMessage.success('批量删除成功')
      getCacheList()
      selectedKeys.value = []
    } catch (error) {
      ElMessage.error('批量删除缓存失败')
    }
  })
}

const handleClearAll = async () => {
  ElMessageBox.confirm('确定要清空全部缓存吗？此操作不可恢复！', '警告', { type: 'warning' }).then(async () => {
    try {
      await cacheApi.clearCache()
      ElMessage.success('已清空全部缓存')
      getCacheList()
    } catch (error) {
      ElMessage.error('清空缓存失败')
    }
  })
}

onMounted(() => {
  getCacheList()
})
</script>

<style scoped lang="scss">
.page-container {
  padding: 20px;
  background-color: var(--bg-secondary);
  min-height: calc(100vh - 60px);

  .toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    padding: 20px;
    background: var(--bg-primary);
    border-radius: 8px;
    box-shadow: var(--shadow-sm);

    .toolbar-left {
      display: flex;
      align-items: baseline;
      gap: 12px;

      .page-title {
        margin: 0;
        font-size: 24px;
        font-weight: 600;
        color: var(--text-primary);
        display: flex;
        align-items: center;
        gap: 8px;
      }

      .page-subtitle {
        color: var(--text-tertiary);
        font-size: 14px;
      }
    }

    .toolbar-right {
      .el-tag {
        font-size: 14px;
        padding: 6px 12px;
      }
    }
  }

  .content-wrapper {
    display: flex;
    flex-direction: column;
    gap: 20px;

    .stats-row {
      display: grid;
      grid-template-columns: repeat(3, 1fr);
      gap: 20px;

      @media (max-width: 768px) {
        grid-template-columns: 1fr;
      }

      .stat-card {
        background: var(--bg-primary);
        border-radius: 8px;
        box-shadow: var(--shadow-sm);
        padding: 24px;
        display: flex;
        align-items: center;
        gap: 16px;

        .stat-icon {
          width: 64px;
          height: 64px;
          border-radius: 12px;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 32px;

          &.blue {
            background: var(--primary-100);
            color: var(--primary-500);
          }

          &.green {
            background: var(--success-50);
            color: var(--success-500);
          }

          &.orange {
            background: var(--warning-50);
            color: var(--warning-500);
          }
        }

        .stat-info {
          .stat-value {
            font-size: 28px;
            font-weight: 700;
            color: var(--text-primary);
          }

          .stat-label {
            font-size: 14px;
            color: var(--text-tertiary);
            margin-top: 4px;
          }
        }
      }
    }

    .action-card,
    .table-card {
      background: var(--bg-primary);
      border-radius: 8px;
      box-shadow: var(--shadow-sm);
      overflow: hidden;

      .card-header {
        padding: 16px 20px;
        border-bottom: 1px solid var(--border-light);
        background: linear-gradient(135deg, var(--bg-secondary) 0%, var(--bg-primary) 100%);
        display: flex;
        justify-content: space-between;
        align-items: center;

        .header-title {
          display: flex;
          align-items: center;
          gap: 10px;
          font-size: 16px;
          font-weight: 600;
          color: var(--text-primary);

          .el-icon {
            font-size: 20px;
            color: var(--color-primary);
          }
        }

        .header-actions {
          display: flex;
          align-items: center;
          gap: 12px;

          .action-icon {
            font-size: 18px;
            cursor: pointer;
            color: var(--text-secondary);

            &:hover {
              color: var(--color-primary);
            }
          }
        }
      }

      .card-body {
        padding: 20px;

        .action-content {
          display: flex;
          justify-content: space-between;
          align-items: center;

          @media (max-width: 768px) {
            flex-direction: column;
            gap: 16px;
            align-items: stretch;
          }

          .search-box {
            display: flex;
            gap: 12px;

            @media (max-width: 768px) {
              flex-direction: column;
            }

            .el-input {
              width: 300px;

              @media (max-width: 768px) {
                width: 100%;
              }
            }
          }
        }

        .cache-table {
          width: 100%;
        }
      }
    }
  }

  .cache-value {
    background: var(--bg-secondary);
    padding: 12px;
    border-radius: 4px;
    max-height: 300px;
    overflow: auto;
    font-size: 13px;
    margin: 0;
    color: var(--text-primary);
  }
}
</style>
