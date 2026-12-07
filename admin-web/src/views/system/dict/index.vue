<template>
  <div class="page-container">
    <div class="section-header">
      <div class="header-main">
        <div class="title-area">
          <el-icon :size="22" class="title-icon"><Collection /></el-icon>
          <div class="title-text">
            <span class="main-title">字典管理</span>
            <span class="sub-title">管理系统字典类型和字典项数据</span>
          </div>
        </div>

        <!-- 搜索区域 -->
        <div class="search-area">
          <el-input
            v-model="typeQueryParams.name"
            placeholder="字典名称"
            clearable
            class="search-input"
            @keyup.enter="handleTypeQuery"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-input
            v-model="typeQueryParams.code"
            placeholder="字典编码"
            clearable
            class="search-input"
            @keyup.enter="handleTypeQuery"
          >
            <template #prefix>
              <el-icon><Collection /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" @click="handleTypeQuery">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="resetTypeQuery">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
        </div>
      </div>
      <div class="header-actions">
        <el-button v-permission="'system:dict:save'" type="primary" @click="handleTypeAdd">
          <el-icon><Plus /></el-icon>新增类型
        </el-button>
        <el-tooltip content="刷新缓存">
          <el-icon class="action-icon" @click="handleRefreshCache"><Refresh /></el-icon>
        </el-tooltip>
      </div>
    </div>

    <div class="content-wrapper">
      <!-- 字典类型 -->
      <div class="type-panel">
        <div class="panel-header">
          <span class="panel-title">字典类型</span>
          <el-tooltip content="刷新">
            <el-icon class="action-icon" @click="getTypeList"><Refresh /></el-icon>
          </el-tooltip>
        </div>
        <div class="table-content">
          <el-table
            v-loading="typeLoading"
            :data="typeList"
            highlight-current-row
            @row-click="handleTypeClick"
            stripe
            class="type-table"
          >
            <el-table-column label="字典名称" prop="name" min-width="140" show-overflow-tooltip />
            <el-table-column label="字典编码" prop="code" min-width="140" show-overflow-tooltip />
            <el-table-column label="操作" width="100" fixed="right" align="center">
              <template #default="{ row }">
                <el-button type="primary" link @click.stop="handleTypeEdit(row)">
                  <el-icon><Edit /></el-icon>
                </el-button>
                <el-button type="danger" link @click.stop="handleTypeDelete(row)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="typeQueryParams.pageNum"
            v-model:page-size="typeQueryParams.pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="typeTotal"
            layout="total, prev, pager, next"
            @size-change="getTypeList"
            @current-change="getTypeList"
          />
        </div>
      </div>

      <!-- 字典项 -->
      <div class="data-panel">
        <div class="panel-header">
          <span class="panel-title">{{ currentType ? currentType.name + ' - 字典项' : '请选择字典类型' }}</span>
          <div class="header-actions" v-if="currentType">
            <el-input
              v-model="dataQueryParams.label"
              placeholder="标签/键值"
              clearable
              class="search-input-small"
              @keyup.enter="handleDataQuery"
            />
            <el-button type="primary" @click="handleDataQuery">
              <el-icon><Search /></el-icon>
            </el-button>
            <el-button v-permission="'system:dict:save'" type="primary" @click="handleDataAdd">
              <el-icon><Plus /></el-icon>新增
            </el-button>
            <el-tooltip content="刷新">
              <el-icon class="action-icon" @click="getDataList"><Refresh /></el-icon>
            </el-tooltip>
          </div>
        </div>
        <div class="table-content">
          <el-table
            v-loading="dataLoading"
            :data="dataList"
            stripe
            class="data-table"
          >
            <el-table-column type="selection" width="50" align="center" />
            <el-table-column label="标签" prop="label" min-width="150" show-overflow-tooltip />
            <el-table-column label="键值" prop="value" min-width="150" show-overflow-tooltip />
            <el-table-column label="排序" prop="sort" width="80" align="center" />
            <el-table-column label="状态" width="90" align="center">
              <template #default="{ row }">
                <el-tag :type="row.status === '0' ? 'success' : 'danger'" size="small">
                  {{ row.status === '0' ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="140" fixed="right" align="center">
              <template #default="{ row }">
                <el-button type="primary" link @click="handleDataEdit(row)">
                  <el-icon><Edit /></el-icon>修改
                </el-button>
                <el-button type="danger" link @click="handleDataDelete(row)">
                  <el-icon><Delete /></el-icon>删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

      </div>
    </div>

    <!-- 类型弹窗 -->
    <el-dialog v-model="typeDialogVisible" :title="typeDialogTitle" width="400px">
      <el-form ref="typeFormRef" :model="typeForm" :rules="typeRules" label-width="80px">
        <el-form-item label="字典名称" prop="name">
          <el-input v-model="typeForm.name" placeholder="请输入字典名称" />
        </el-form-item>
        <el-form-item label="字典编码" prop="code">
          <el-input v-model="typeForm.code" placeholder="请输入字典编码" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="typeForm.status">
            <el-radio value="0">启用</el-radio>
            <el-radio value="1">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="typeForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="typeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleTypeSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 数据弹窗 -->
    <el-dialog v-model="dataDialogVisible" :title="dataDialogTitle" width="400px">
      <el-form ref="dataFormRef" :model="dataForm" :rules="dataRules" label-width="80px">
        <el-form-item label="标签" prop="label">
          <el-input v-model="dataForm.label" placeholder="请输入标签" />
        </el-form-item>
        <el-form-item label="键值" prop="value">
          <el-input v-model="dataForm.value" placeholder="请输入键值" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="dataForm.sort" :min="1" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="dataForm.status">
            <el-radio value="0">启用</el-radio>
            <el-radio value="1">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dataDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleDataSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, Refresh, Collection, Search } from '@element-plus/icons-vue'
import { useSystemStore } from '@/stores/system'
import { dictService } from '@/services/dictService'
import type { DictType, DictData } from '@/stores/system'
import DictRadio from "@/components/Dict/DictRadio.vue";

const systemStore = useSystemStore()

const typeLoading = ref(false)
const dataLoading = ref(false)
const typeList = ref<DictType[]>([])
const dataList = ref<DictData[]>([])
const typeTotal = ref(0)
const currentType = ref<DictType | null>(null)

// 类型查询参数
const typeQueryParams = reactive<{
  pageNum: number
  pageSize: number
  name: string
  code: string
}>({
  pageNum: 1,
  pageSize: 10,
  name: '',
  code: ''
})

// 数据查询参数（不分页）
const dataQueryParams = reactive<{
  dictTypeId: string
  label: string
}>({
  dictTypeId: '',
  label: ''
})

// 类型弹窗
const typeDialogVisible = ref(false)
const typeDialogTitle = ref('')
const typeFormRef = ref()
const typeForm = reactive<Partial<DictType>>({ id: '', name: '', code: '', status: '0', remark: '' })
const typeRules = { name: [{ required: true, message: '请输入字典名称', trigger: 'blur' }], code: [{ required: true, message: '请输入字典编码', trigger: 'blur' }] }

// 数据弹窗
const dataDialogVisible = ref(false)
const dataDialogTitle = ref('')
const dataFormRef = ref()
const dataForm = reactive<Partial<DictData>>({
  id: '',
  dictTypeId: '',
  label: '',
  value: '',
  sort: 1,
  status:''
})
const dataRules = { label: [{ required: true, message: '请输入标签', trigger: 'blur' }], value: [{ required: true, message: '请输入键值', trigger: 'blur' }] }

const getTypeList = async () => {
  typeLoading.value = true
  const res = await systemStore.dictTypeQuery(typeQueryParams)
  typeList.value = res.rows
  typeTotal.value = res.total
  typeLoading.value = false
}

const getDataList = async () => {
  if (!currentType.value) return
  dataLoading.value = true
  const params = {
    dictTypeId: currentType.value.id,
    label: dataQueryParams.label
  }
  const res = await systemStore.dictDataQuery(params)
  dataList.value = res.rows
  dataLoading.value = false
}

const handleTypeClick = (row: DictType) => {
  currentType.value = row
  dataQueryParams.label = ''
  getDataList()
}

// 类型搜索
const handleTypeQuery = () => {
  typeQueryParams.pageNum = 1
  getTypeList()
}

const resetTypeQuery = () => {
  typeQueryParams.name = ''
  typeQueryParams.code = ''
  handleTypeQuery()
}

// 数据搜索
const handleDataQuery = () => {
  getDataList()
}

const handleTypeAdd = () => {
  typeDialogTitle.value = '新增字典类型'
  Object.assign(typeForm, { id: '', name: '', code: '', status: '0', remark: '' })
  typeDialogVisible.value = true
}

const handleTypeEdit = (row: DictType) => {
  typeDialogTitle.value = '修改字典类型'
  Object.assign(typeForm, { ...row })
  typeDialogVisible.value = true
}

const handleTypeDelete = (row: DictType) => {
  ElMessageBox.confirm(`确定要删除字典类型 "${row.name}" 吗？`, '提示', { type: 'warning' }).then(async () => {
    await systemStore.dictTypeDelete([row.id])
    ElMessage.success('删除成功')
    getTypeList()
  })
}

const handleTypeSubmit = async () => {
  if (!typeFormRef.value) return
  await typeFormRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    if (typeForm.id) {
      await systemStore.dictTypeUpdate(typeForm)
    } else {
      await systemStore.dictTypeAdd(typeForm)
    }
    ElMessage.success('保存成功')
    typeDialogVisible.value = false
    getTypeList()
  })
}

const handleDataAdd = () => {
  dataDialogTitle.value = '新增字典项'
  Object.assign(dataForm, { id: '', dictTypeId: currentType.value?.id, label: '', value: '', sort: 1, status: '0' })
  dataDialogVisible.value = true
}

const handleDataEdit = (row: DictData) => {
  dataDialogTitle.value = '修改字典项'
  Object.assign(dataForm, { ...row })
  dataDialogVisible.value = true
}

const handleDataDelete = (row: DictData) => {
  ElMessageBox.confirm(`确定要删除字典项 "${row.label}" 吗？`, '提示', { type: 'warning' }).then(async () => {
    await systemStore.dictDataDelete([row.id])
    ElMessage.success('删除成功')
    getDataList()
  })
}

const handleDataSubmit = async () => {
  if (!dataFormRef.value) return
  await dataFormRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    if (dataForm.id) {
      await systemStore.dictDataUpdate(dataForm)
    } else {
      await systemStore.dictDataAdd(dataForm)
    }
    ElMessage.success('保存成功')
    dataDialogVisible.value = false
    getDataList()
  })
}

// 刷新字典缓存
const handleRefreshCache = async () => {
  try {
    const response = await fetch('/api/system/dict/type/refreshCache', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      }
    })

    if (response.ok) {
      const data = await response.json()
      if (data.code === 200) {
        dictService.clearCache()
        getTypeList()
        if (currentType.value) {
          getDataList()
        }
        ElMessage.success('字典缓存刷新成功')
      } else {
        ElMessage.error('刷新缓存失败: ' + data.message)
      }
    } else {
      ElMessage.error('刷新缓存失败')
    }
  } catch (error) {
    ElMessage.error('刷新缓存失败')
  }
}

onMounted(() => {
  getTypeList()
})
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

        .search-input {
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

  .content-wrapper {
    display: flex;
    gap: 20px;
    height: calc(100vh - 200px);

    .type-panel {
      width: 420px;
      background: var(--card-bg);
      border-radius: 12px;
      border: 1px solid var(--border-light);
      box-shadow: var(--shadow-sm);
      display: flex;
      flex-direction: column;
      overflow: hidden;

      .panel-header {
        padding: 16px 20px;
        border-bottom: 1px solid var(--border-light);
        display: flex;
        justify-content: space-between;
        align-items: center;
        background: linear-gradient(135deg, var(--bg-secondary) 0%, var(--bg-primary) 100%);

        .panel-title {
          font-size: 16px;
          font-weight: 600;
          color: var(--text-primary);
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
            color: var(--primary-color);
            background: var(--primary-50);
          }
        }
      }

      .table-content {
        flex: 1;
        overflow-y: auto;
        padding: 12px;

        .type-table {
          width: 100%;

          :deep(.el-table__header-wrapper) {
            th {
              background-color: var(--bg-secondary);
              font-weight: 600;
              color: var(--text-primary);
            }
          }
        }
      }

      .pagination-wrapper {
        display: flex;
        justify-content: flex-end;
        padding: 12px 16px;
        border-top: 1px solid var(--border-light);
        background: var(--bg-secondary);
      }
    }

    .data-panel {
      flex: 1;
      background: var(--card-bg);
      border-radius: 12px;
      border: 1px solid var(--border-light);
      box-shadow: var(--shadow-sm);
      display: flex;
      flex-direction: column;
      overflow: hidden;

      .panel-header {
        padding: 16px 20px;
        border-bottom: 1px solid var(--border-light);
        display: flex;
        justify-content: space-between;
        align-items: center;
        background: linear-gradient(135deg, var(--bg-secondary) 0%, var(--bg-primary) 100%);

        .panel-title {
          font-size: 16px;
          font-weight: 600;
          color: var(--text-primary);
        }

        .header-actions {
          display: flex;
          align-items: center;
          gap: 8px;

          .search-input-small {
            width: 140px;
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
              color: var(--primary-color);
              background: var(--primary-50);
            }
          }
        }
      }

      .table-content {
        flex: 1;
        overflow-y: auto;
        padding: 12px;

        .data-table {
          width: 100%;

          :deep(.el-table__header-wrapper) {
            th {
              background-color: var(--bg-secondary);
              font-weight: 600;
              color: var(--text-primary);
            }
          }
        }
      }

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

    .content-wrapper {
      flex-direction: column;
      height: auto;

      .type-panel {
        width: 100%;
        max-height: 400px;
      }
    }
  }
}
</style>
