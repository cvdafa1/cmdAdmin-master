<template>
  <div class="page-container">
    <div class="content-wrapper">
      <!-- 搜索区域 -->
      <div class="search-section">
        <el-form :model="queryParams" inline>
          <el-form-item label="关键词">
            <el-input
              v-model="queryParams.keyword"
              placeholder="搜索姓名/邮箱/电话"
              clearable
              style="width: 200px"
            />
          </el-form-item>
          <el-form-item label="部门">
            <el-select v-model="queryParams.department" placeholder="选择部门" clearable style="width: 150px">
              <el-option v-for="dept in departments" :key="dept" :label="dept" :value="dept" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="queryParams.status" placeholder="选择状态" clearable style="width: 120px">
              <el-option v-for="s in statuses" :key="s" :label="s" :value="s" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleQuery">
              <el-icon><Search /></el-icon>搜索
            </el-button>
            <el-button @click="resetQuery">
              <el-icon><Refresh /></el-icon>重置
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 统计信息 -->
      <div class="statistics-section">
        <el-row :gutter="20">
          <el-col :span="4">
            <el-statistic title="总数据量" :value="total" />
          </el-col>
          <el-col :span="4">
            <el-statistic title="已加载" :value="tableData.length" />
          </el-col>
          <el-col :span="4">
            <el-statistic title="当前页" :value="queryParams.pageNum" />
          </el-col>
          <el-col :span="4">
            <el-statistic title="每页条数" :value="queryParams.pageSize" />
          </el-col>
          <el-col :span="4">
            <el-statistic title="平均薪资" :value="avgSalary" prefix="¥" />
          </el-col>
          <el-col :span="4">
            <el-statistic title="在职人数" :value="activeCount" />
          </el-col>
        </el-row>
      </div>

      <!-- 表格区域 -->
      <div class="table-section">
        <div class="table-header">
          <div class="header-left">
            <el-tag type="info">虚拟滚动 - 支持 10000+ 条数据</el-tag>
          </div>
          <div class="header-right">
            <el-tooltip content="刷新">
              <el-icon class="action-icon" @click="getList()"><Refresh /></el-icon>
            </el-tooltip>
          </div>
        </div>

        <div v-loading="loading" class="table-wrapper">
          <div v-if="!tableData || tableData.length === 0" style="text-align: center; padding: 100px; color: #909399">
            <div>暂无数据</div>
            <div style="font-size: 12px; margin-top: 10px; color: #ccc">
              tableData长度: {{ tableData?.length || 0 }}
            </div>
          </div>
          <el-table-v2
            v-else
            :columns="columns"
            :data="tableData"
            :width="1200"
            :height="500"
            :row-height="50"
            :header-height="50"
            fixed
          />
        </div>

        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="queryParams.pageNum"
            v-model:page-size="queryParams.pageSize"
            :page-sizes="[100, 200, 500, 1000]"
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
import { ref, reactive, computed, onMounted, h } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, DataLine } from '@element-plus/icons-vue'
import { virtualScrollApi, type UserData } from '@/services/modules/virtualScroll'

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 100,
  keyword: '',
  department: '',
  status: ''
})

// 数据
const loading = ref(false)
const tableData = ref<UserData[]>([])
const total = ref(0)
const departments = ref<string[]>([])
const statuses = ref<string[]>([])

// 统计计算
const avgSalary = computed(() => {
  if (tableData.value.length === 0) return 0
  const sum = tableData.value.reduce((acc, item) => acc + item.salary, 0)
  return Math.round(sum / tableData.value.length)
})

const activeCount = computed(() => {
  return tableData.value.filter(item => item.status === '在职').length
})

// 表格列定义
const columns = [
  {
    key: 'id',
    dataKey: 'id',
    title: 'ID',
    width: 80,
    align: 'center'
  },
  {
    key: 'name',
    dataKey: 'name',
    title: '姓名',
    width: 120,
    align: 'center'
  },
  {
    key: 'age',
    dataKey: 'age',
    title: '年龄',
    width: 80,
    align: 'center'
  },
  {
    key: 'department',
    dataKey: 'department',
    title: '部门',
    width: 120,
    align: 'center',
    cellRenderer: ({ cellData }: any) => {
      const colorMap: Record<string, string> = {
        '技术部': 'primary',
        '产品部': 'success',
        '运营部': 'warning',
        '市场部': 'danger',
        '人事部': 'info',
        '财务部': '',
        '销售部': 'primary',
        '客服部': 'success'
      }
      return h('el-tag', { type: colorMap[cellData] || 'info', size: 'small' }, cellData)
    }
  },
  {
    key: 'position',
    dataKey: 'position',
    title: '职位',
    width: 120,
    align: 'center'
  },
  {
    key: 'city',
    dataKey: 'city',
    title: '城市',
    width: 100,
    align: 'center'
  },
  {
    key: 'status',
    dataKey: 'status',
    title: '状态',
    width: 100,
    align: 'center',
    cellRenderer: ({ cellData }: any) => {
      const typeMap: Record<string, string> = {
        '在职': 'success',
        '离职': 'danger',
        '试用期': 'warning',
        '休假': 'info'
      }
      return h('el-tag', { type: typeMap[cellData] || 'info', size: 'small' }, cellData)
    }
  },
  {
    key: 'salary',
    dataKey: 'salary',
    title: '薪资',
    width: 120,
    align: 'center',
    cellRenderer: ({ cellData }: any) => `¥${cellData.toLocaleString()}`
  },
  {
    key: 'phone',
    dataKey: 'phone',
    title: '电话',
    width: 140,
    align: 'center'
  },
  {
    key: 'email',
    dataKey: 'email',
    title: '邮箱',
    width: 200,
    align: 'center'
  },
  {
    key: 'joinDate',
    dataKey: 'joinDate',
    title: '入职日期',
    width: 180,
    align: 'center'
  },
  {
    key: 'performance',
    dataKey: 'performance',
    title: '绩效',
    width: 100,
    align: 'center',
    cellRenderer: ({ cellData }: any) => {
      const score = cellData
      let type = 'success'
      if (score < 60) type = 'danger'
      else if (score < 80) type = 'warning'
      return h('el-progress', {
        percentage: score,
        status: type === 'danger' ? 'exception' : undefined,
        'stroke-width': 10,
        style: { width: '80px' }
      })
    }
  }
]

// 加载数据
const getList = async () => {
  loading.value = true
  try {
    const res = await virtualScrollApi.getList({
      pageNum: queryParams.pageNum,
      pageSize: queryParams.pageSize,
      keyword: queryParams.keyword,
      department: queryParams.department,
      status: queryParams.status
    })
    tableData.value = res.rows
    total.value = res.total
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 加载筛选选项
const loadOptions = async () => {
  try {
    const [deptRes, statusRes] = await Promise.all([
      virtualScrollApi.getDepartments(),
      virtualScrollApi.getStatuses()
    ])
    departments.value = deptRes
    statuses.value = statusRes
  } catch (error) {
    console.error('加载选项失败:', error)
  }
}

// 搜索
const handleQuery = () => {
  queryParams.pageNum = 1
  getList()
}

// 重置
const resetQuery = () => {
  queryParams.keyword = ''
  queryParams.department = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  getList()
}

onMounted(() => {
  getList()
  loadOptions()
})
</script>

<style scoped lang="scss">
.page-container {
  padding: 20px;
  background-color: #f0f2f5;
  min-height: calc(100vh - 60px);
  .content-wrapper {
    display: flex;
    flex-direction: column;
    gap: 16px;

    .search-section {
      background: #fff;
      border-radius: 8px;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
      padding: 20px;
    }

    .statistics-section {
      background: #fff;
      border-radius: 8px;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
      padding: 20px;
    }

    .table-section {
      flex: 1;
      background: #fff;
      border-radius: 8px;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
      display: flex;
      flex-direction: column;

      .table-header {
        padding: 16px 20px;
        border-bottom: 1px solid #ebeef5;
        display: flex;
        justify-content: space-between;
        align-items: center;

        .header-left {
          display: flex;
          gap: 10px;
        }

        .header-right {
          .action-icon {
            font-size: 18px;
            cursor: pointer;
            color: #606266;

            &:hover {
              color: #409eff;
            }
          }
        }
      }

      .table-wrapper {
        flex: 1;
        height: 600px;
      }

      .pagination-wrapper {
        display: flex;
        justify-content: flex-end;
        padding: 16px 20px;
        border-top: 1px solid #ebeef5;
      }
    }
  }
}
</style>
