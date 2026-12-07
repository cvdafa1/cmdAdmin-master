<template>
  <div class="page-container">
    <div class="content-wrapper">
      <!-- 头部：标题 + 搜索 + 操作 -->
      <div class="section-header">
        <div class="header-main">
          <div class="title-area">
            <el-icon :size="22" class="title-icon"><Grid /></el-icon>
            <div class="title-text">
              <span class="main-title">在线表格</span>
              <span class="sub-title">类似 Excel 的在线表格编辑器</span>
            </div>
          </div>
          
          <!-- 搜索区域 -->
          <div class="search-area">
            <el-input
              v-model="queryParams.keyword"
              placeholder="表格名称"
              clearable
              class="search-input"
              @keyup.enter="getList"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-button type="primary" @click="getList">
              <el-icon><Search /></el-icon>搜索
            </el-button>
            <el-button @click="resetQuery">
              <el-icon><Refresh /></el-icon>重置
            </el-button>
          </div>
        </div>
        
        <!-- 操作按钮 -->
        <div class="header-actions">
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增表格
          </el-button>
          <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
            <el-icon><Delete /></el-icon>批量删除
          </el-button>
        </div>
      </div>

      <!-- 表格列表 -->
      <div class="table-section">
        <el-table
          :data="tableList"
          stripe
          v-loading="loading"
          @selection-change="handleSelectionChange"
          class="data-table"
        >
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="序号" width="80" align="center">
            <template #default="{ $index }">
              {{ (pageNum - 1) * pageSize + $index + 1 }}
            </template>
          </el-table-column>
          <el-table-column prop="sheetName" label="表格名称" min-width="200" show-overflow-tooltip />
          <el-table-column prop="description" label="描述" min-width="250" show-overflow-tooltip />
          <el-table-column prop="createBy" label="创建者" width="120" align="center" />
          <el-table-column label="创建时间" width="180" align="center">
            <template #default="{ row }">
              {{ formatDate(row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" align="center" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="handleEdit(row)">
                <el-icon><Edit /></el-icon>编辑
              </el-button>
              <el-button type="danger" link size="small" @click="handleDelete(row)">
                <el-icon><Delete /></el-icon>删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="pageNum"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="total"
            layout="total, sizes, prev, pager, next"
            @size-change="getList"
            @current-change="getList"
          />
        </div>
      </div>
    </div>

    <!-- Excel 编辑器抽屉 -->
    <el-drawer
      v-model="drawerVisible"
      :title="isEdit ? '编辑表格' : '新增表格'"
      size="90%"
      :destroy-on-close="true"
      :before-close="handleDrawerClose"
    >
      <div class="editor-container">
        <!-- 编辑器工具栏 -->
        <div class="editor-toolbar">
          <el-form :inline="true" :model="form">
            <el-form-item label="表格名称" required>
              <el-input v-model="form.sheetName" placeholder="请输入表格名称" style="width: 200px" />
            </el-form-item>
            <el-form-item label="描述">
              <el-input v-model="form.description" placeholder="请输入描述" style="width: 300px" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSave" :loading="saving">
                <el-icon><Check /></el-icon>保存
              </el-button>
              <el-button @click="handleImport">
                <el-icon><Upload /></el-icon>导入Excel
              </el-button>
              <el-button type="success" @click="handleExport">
                <el-icon><Download /></el-icon>导出Excel
              </el-button>
              <el-button @click="handleClose">
                <el-icon><Close /></el-icon>关闭
              </el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- Luckysheet 容器 -->
        <div class="sheet-wrapper">
          <div id="luckysheet-editor" class="luckysheet"></div>
        </div>
      </div>
    </el-drawer>

    <!-- 隐藏的文件上传 -->
    <input
      ref="fileInput"
      type="file"
      accept=".xlsx,.xls"
      style="display: none"
      @change="handleFileImport"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search, Refresh, Plus, Delete, Edit, Check,
  Upload, Download, Close, Grid
} from '@element-plus/icons-vue'
import { saveAs } from 'file-saver'
import LuckyExcel from 'luckyexcel'
import { luckysheetApi, type LuckysheetData } from '@/services/modules/luckysheet'
import { formatDate } from '@/utils/date'

declare global {
  interface Window {
    luckysheet: any
    $: any
    jQuery: any
  }
}

// 查询参数
const queryParams = ref({
  keyword: ''
})

// 分页参数
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 表格数据
const loading = ref(false)
const tableList = ref<LuckysheetData[]>([])
const selectedIds = ref<string[]>([])

// 抽屉状态
const drawerVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)

// 表单数据
const form = ref({
  id: '',
  sheetName: '',
  description: ''
})

const fileInput = ref<HTMLInputElement>()
let luckysheetLoaded = false

// 初始化 Luckysheet
const initLuckysheet = (data: any = null) => {
  if (!window.luckysheet) return

  const container = document.getElementById('luckysheet-editor')
  if (container) {
    container.innerHTML = ''
  }

  // 处理数据：如果是数组直接使用，如果是单个对象包装成数组
  let sheetData: any[]
  if (data) {
    if (Array.isArray(data)) {
      // getAllSheets() 返回的是数组
      sheetData = data
    } else {
      // 单个 sheet 对象
      sheetData = [data]
    }
  } else {
    // 默认空白表格
    sheetData = [{
      name: 'Sheet1',
      color: '',
      status: 1,
      order: 0,
      celldata: [],
      config: {}
    }]
  }

  // 获取容器高度
  const wrapper = document.querySelector('.sheet-wrapper')
  const height = wrapper ? wrapper.clientHeight - 30 : 600
  const width = wrapper ? wrapper.clientWidth - 30 : 800

  window.luckysheet.create({
    container: 'luckysheet-editor',
    title: form.value.sheetName || '在线 Excel 编辑器',
    lang: 'zh',
    data: sheetData,
    width: width,
    height: height,
    showtoolbar: true,
    showinfobar: true,
    showsheetbar: true,
    showstatisticBar: true,
    allowEdit: true,
    enableAddRow: true,
    enableAddBackTop: true,
    rowHeaderWidth: 46,
    columnHeaderHeight: 20,
    sheetFormulaBar: true,
    defaultFontSize: 12
  })
}



// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const res = await luckysheetApi.getList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: queryParams.value.keyword
    })
    tableList.value = res.rows
    total.value = res.total
  } catch (error) {
    console.error('加载列表失败:', error)
    ElMessage.error('加载列表失败')
  } finally {
    loading.value = false
  }
}

// 重置查询
const resetQuery = () => {
  queryParams.value.keyword = ''
  pageNum.value = 1
  getList()
}

// 选择变化
const handleSelectionChange = (selection: LuckysheetData[]) => {
  selectedIds.value = selection.map(item => item.id!).filter(Boolean)
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  form.value = { id: '', sheetName: '', description: '' }
  drawerVisible.value = true
  nextTick(() => {
    initLuckysheet()
  })
}

// 编辑
const handleEdit = (row: LuckysheetData) => {
  isEdit.value = true
  form.value = {
    id: row.id || '',
    sheetName: row.sheetName,
    description: row.description || ''
  }
  drawerVisible.value = true
  nextTick(() => {
    if (row.sheetData) {
      try {
        const parsedData = JSON.parse(row.sheetData)
        initLuckysheet(parsedData)
      } catch (e) {
        initLuckysheet()
      }
    } else {
      initLuckysheet()
    }
  })
}

// 删除
const handleDelete = async (row: LuckysheetData) => {
  try {
    await ElMessageBox.confirm(`确定要删除表格 "${row.sheetName}" 吗？`, '提示', { type: 'warning' })
    await luckysheetApi.delete(row.id!)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 批量删除
const handleBatchDelete = async () => {
  if (selectedIds.value.length === 0) return
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 个表格吗？`, '提示', { type: 'warning' })
    await luckysheetApi.deleteBatch(selectedIds.value)
    ElMessage.success('批量删除成功')
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败')
    }
  }
}

// 保存
const handleSave = async () => {
  if (!form.value.sheetName.trim()) {
    ElMessage.warning('请输入表格名称')
    return
  }

  saving.value = true
  try {
    const sheetData = window.luckysheet.getAllSheets()
    const data: LuckysheetData = {
      id: form.value.id || undefined,
      sheetName: form.value.sheetName,
      description: form.value.description,
      sheetData: JSON.stringify(sheetData)
    }

    if (isEdit.value && form.value.id) {
      await luckysheetApi.update(form.value.id, data)
      ElMessage.success('更新成功')
    } else {
      await luckysheetApi.save(data)
      ElMessage.success('保存成功')
    }
    drawerVisible.value = false
    getList()
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

// 导入
const handleImport = () => {
  fileInput.value?.click()
}

const handleFileImport = (event: Event) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return

  const validTypes = ['.xlsx', '.xls']
  const fileExt = file.name.substring(file.name.lastIndexOf('.')).toLowerCase()
  if (!validTypes.includes(fileExt)) {
    ElMessage.error('请上传 Excel 文件')
    return
  }

  LuckyExcel.transformExcelToLucky(file, (exportJson: any) => {
    if (exportJson.sheets && exportJson.sheets.length > 0) {
      const container = document.getElementById('luckysheet-editor')
      if (container) container.innerHTML = ''
      
      // 获取容器高度
      const wrapper = document.querySelector('.sheet-wrapper')
      const height = wrapper ? wrapper.clientHeight - 30 : 600
      const width = wrapper ? wrapper.clientWidth - 30 : 800
      
      window.luckysheet.create({
        container: 'luckysheet-editor',
        title: file.name,
        lang: 'zh',
        data: exportJson.sheets,
        width: width,
        height: height,
        showtoolbar: true,
        showinfobar: true,
        showsheetbar: true,
        showstatisticBar: true
      })
      ElMessage.success('导入成功')
    }
  })
  target.value = ''
}

// 导出
const handleExport = () => {
  const data = window.luckysheet.getAllSheets()
  if (!data || data.length === 0) {
    ElMessage.warning('表格为空')
    return
  }
  LuckyExcel.transformLuckyToExcel(data, (blob: Blob) => {
    saveAs(blob, `${form.value.sheetName || '表格'}_${Date.now()}.xlsx`)
    ElMessage.success('导出成功')
  })
}

// 关闭抽屉
const handleClose = () => {
  drawerVisible.value = false
}

const handleDrawerClose = (done: () => void) => {
  done()
}

// 加载 Luckysheet
const loadLuckysheet = async () => {
  try {
    const $ = (await import('jquery')).default
    window.$ = $
    window.jQuery = $
    const mousewheelFactory = await import('jquery-mousewheel')
    if (mousewheelFactory.default) {
      mousewheelFactory.default($)
    } else if (typeof mousewheelFactory === 'function') {
      mousewheelFactory($)
    }
    const module = await import('luckysheet/dist/luckysheet.umd.js')
    window.luckysheet = module.default || module
    luckysheetLoaded = true
  } catch (err) {
    console.error('Luckysheet 加载失败:', err)
  }
}

onMounted(() => {
  loadLuckysheet()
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

.section-header {
  padding: 20px 24px;
  background: var(--bg-primary);
  border-radius: var(--radius-xl);
  border: 1px solid var(--border-light);
  box-shadow: var(--shadow-sm);
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
  flex-wrap: wrap;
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
    width: 200px;
  }
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.table-section {
  background: var(--bg-primary);
  border-radius: var(--radius-xl);
  border: 1px solid var(--border-light);
  box-shadow: var(--shadow-sm);
  padding: 20px;
}

.data-table {
  margin-bottom: 20px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
}

.editor-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  overflow: hidden;

  .editor-toolbar {
    flex-shrink: 0;
    padding: 15px;
    border-bottom: 1px solid var(--border-light);
    background: var(--bg-secondary);
    z-index: 10;
  }

  .sheet-wrapper {
    flex: 1;
    padding: 15px;
    background: var(--bg-secondary);
    overflow: hidden;
    position: relative;
    min-height: 0;

    .luckysheet {
      width: 100%;
      height: 100%;
      background: var(--bg-primary);
      border-radius: var(--radius-md);
      position: relative;
    }
  }
}

@media (max-width: 768px) {
  .section-header {
    flex-direction: column;
    align-items: flex-start;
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
    }
  }
  
  .header-actions {
    width: 100%;
    justify-content: flex-end;
  }
}
</style>
