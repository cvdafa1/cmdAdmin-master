<template>
  <div class="page-container">
    <div class="content-wrapper">
      <!-- 表格区域 -->
      <div class="table-section">
        <!-- 头部：标题 + 搜索 + 操作 -->
        <div class="section-header">
          <div class="header-main">
            <div class="title-area">
              <el-icon :size="22" class="title-icon"><Timer /></el-icon>
              <div class="title-text">
                <span class="main-title">定时任务</span>
                <span class="sub-title">管理系统定时任务调度</span>
              </div>
            </div>
            
            <!-- 搜索区域 -->
            <div class="search-area">
              <el-input
                v-model="queryParams.jobName"
                placeholder="任务名称"
                clearable
                class="search-input"
                @keyup.enter="handleQuery"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="queryParams.status" placeholder="状态" clearable class="search-select" popper-append-to-body>
                <el-option label="运行中" :value="0" />
                <el-option label="已暂停" :value="1" />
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
            <el-button v-permission="'system:job:add'" type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>新增
            </el-button>
            <el-button v-permission="'system:job:remove'" type="danger" :disabled="!selectedIds.length" @click="handleBatchDelete">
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
          class="job-table"
        >
          <el-table-column type="selection" width="55" />
          <el-table-column label="任务名称" prop="jobName" min-width="150" />
          <el-table-column label="调用目标" prop="invokeTarget" min-width="200" show-overflow-tooltip />
          <el-table-column label="Cron表达式" prop="cronExpression" width="150" />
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
          <el-table-column label="备注" prop="remark" min-width="150" show-overflow-tooltip />
          <el-table-column label="创建时间" width="150">
            <template #default="{ row }">
              {{ row.createTime ? formatDate(row.createTime) : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="240" fixed="right" align="center">
            <template #default="{ row }">
              <el-button type="primary" link @click="handleExecute(row)">
                <el-icon><VideoPlay /></el-icon>执行
              </el-button>
              <el-button type="primary" link @click="handleViewLog(row)">
                <el-icon><Document /></el-icon>日志
              </el-button>
              <el-button v-permission="'system:job:add'" type="primary" link @click="handleEdit(row)">
                <el-icon><Edit /></el-icon>修改
              </el-button>
              <el-button v-permission="'system:job:remove'" type="danger" link @click="handleDelete(row)">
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="任务名称" prop="jobName">
          <el-input v-model="form.jobName" placeholder="请输入任务名称" />
        </el-form-item>
        <el-form-item label="任务分组" prop="jobGroup">
          <el-input v-model="form.jobGroup" placeholder="请输入任务分组" />
        </el-form-item>
        <el-form-item label="调用目标" prop="invokeTarget">
          <el-input v-model="form.invokeTarget" placeholder="请输入调用目标（类名.方法名）" />
        </el-form-item>
        <el-form-item label="Cron表达式" prop="cronExpression">
          <el-input v-model="form.cronExpression" placeholder="请输入Cron表达式">
            <template #append>
              <el-link type="primary" href="https://cron.qqe2.com/" target="_blank">在线生成</el-link>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="执行策略" prop="misfirePolicy">
          <el-radio-group v-model="form.misfirePolicy">
            <el-radio :value="'1'">立即执行</el-radio>
            <el-radio :value="'2'">执行一次</el-radio>
            <el-radio :value="'3'">放弃执行</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="并发执行" prop="concurrent">
          <el-radio-group v-model="form.concurrent">
            <el-radio :value="'0'">允许</el-radio>
            <el-radio :value="'1'">禁止</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 日志弹窗 -->
    <el-dialog v-model="logDialogVisible" :title="logDialogTitle" width="900px" destroy-on-close>
      <el-table v-loading="logLoading" :data="logList" stripe>
        <el-table-column type="index" width="50" align="center" />
        <el-table-column label="任务名称" prop="jobName" min-width="120" />
        <el-table-column label="执行状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === '0' ? 'success' : 'danger'" size="small">
              {{ row.status === '0' ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="执行结果" prop="result" min-width="150" show-overflow-tooltip />
        <el-table-column label="开始时间" width="150">
          <template #default="{ row }">
            {{ row.startTime ? formatDate(row.startTime) : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="耗时(ms)" width="90" align="center">
          <template #default="{ row }">
            {{ row.executeTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="错误信息" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.errorMsg" class="error-text">{{ row.errorMsg }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper" style="margin-top: 16px;">
        <el-pagination
          v-model:current-page="logQueryParams.pageNum"
          v-model:page-size="logQueryParams.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="logTotal"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="getLogList"
          @current-change="getLogList"
        />
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Delete, Edit, Timer, VideoPlay, Document } from '@element-plus/icons-vue'
import { useSystemStore } from '@/stores/system'
import type { Job } from '@/stores/system'

const systemStore = useSystemStore()

const queryParams = reactive({ pageNum: 1, pageSize: 10, jobName: '', status: '' })
const loading = ref(false)
const tableData = ref<Job[]>([])
const total = ref(0)
const selectedIds = ref<string[]>([])

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const form = reactive<Partial<Job>>({
  jobName: '',
  jobGroup: '',
  invokeTarget: '',
  cronExpression: '',
  misfirePolicy: '1',
  concurrent: '0',
  status: '1',
  remark: ''
})

// 日志弹窗
const logDialogVisible = ref(false)
const logDialogTitle = ref('')
const logLoading = ref(false)
const logList = ref<any[]>([])
const logTotal = ref(0)
const logQueryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  jobName: ''
})

const rules = {
  jobName: [{ required: true, message: '请输入任务名称', trigger: 'blur' }],
  jobGroup: [{ required: true, message: '请输入任务分组', trigger: 'blur' }],
  invokeTarget: [{ required: true, message: '请输入调用目标', trigger: 'blur' }],
  cronExpression: [{ required: true, message: '请输入Cron表达式', trigger: 'blur' }]
}

const getList = async (onlyPagination = false) => {
  loading.value = true
  try {
    const params = onlyPagination ? {
      pageNum: queryParams.pageNum,
      pageSize: queryParams.pageSize
    } : queryParams
    const res = await systemStore.jobQuery(params)
    // 确保 status 是数字类型
    tableData.value = res.rows
    total.value = res.total
  } finally {
    loading.value = false
  }
}

const handleQuery = () => { queryParams.pageNum = 1; getList() }
const resetQuery = () => { queryParams.jobName = ''; queryParams.status = ''; handleQuery() }
const handleSelectionChange = (selection: Job[]) => { selectedIds.value = selection.map(item => item.id) }

const handleStatusChange = async (row: Job) => {
  // 状态: 0=正常/运行中, 1=禁用/暂停
  if (row.status === '0') {
    await systemStore.jobResume(row.id)
    ElMessage.success('任务已恢复')
  } else {
    await systemStore.jobPause(row.id)
    ElMessage.success('任务已暂停')
  }
}

const handleExecute = (row: Job) => {
  ElMessageBox.confirm(`确定要立即执行任务 "${row.jobName}" 吗？`, '提示', { type: 'warning' }).then(async () => {
    await systemStore.jobExecute(row.id)
    ElMessage.success('任务执行成功')
    getList()
  })
}

// 查看日志
const handleViewLog = (row: Job) => {
  logDialogTitle.value = `${row.jobName} - 执行日志`
  logQueryParams.jobName = row.jobName
  logQueryParams.pageNum = 1
  getLogList()
  logDialogVisible.value = true
}

// 获取日志列表
const getLogList = async () => {
  logLoading.value = true
  try {
    const { jobLogApi } = await import('@/services/modules/job')
    const res = await jobLogApi.getList(logQueryParams)
    logList.value = res.rows
    logTotal.value = res.total
  } finally {
    logLoading.value = false
  }
}

const handleAdd = () => {
  dialogTitle.value = '新增任务'
  Object.assign(form, {
    id: '',
    jobName: '',
    jobGroup: 'DEFAULT',
    invokeTarget: '',
    cronExpression: '',
    misfirePolicy: '1',
    concurrent: '1',
    status: '1',
    remark: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row: Job) => {
  dialogTitle.value = '修改任务'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

const handleDelete = (row: Job) => {
  ElMessageBox.confirm(`确定要删除任务 "${row.jobName}" 吗？`, '提示', { type: 'warning' }).then(async () => {
    await systemStore.jobDelete([row.id])
    ElMessage.success('删除成功')
    getList()
  })
}

const handleBatchDelete = () => {
  ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 个任务吗？`, '提示', { type: 'warning' }).then(async () => {
    await systemStore.jobDelete(selectedIds.value)
    ElMessage.success('批量删除成功')
    getList()
  })
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    if (form.id) {
      await systemStore.jobUpdate(form)
      ElMessage.success('修改成功')
    } else {
      await systemStore.jobAdd(form)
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
  return `${year}-${month}-${day} ${hours}:${minutes}`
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

.job-table {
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

.error-text {
  color: var(--color-danger);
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
