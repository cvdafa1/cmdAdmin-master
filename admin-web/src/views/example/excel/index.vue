<template>
  <div class="page-container">
    <div class="content-wrapper">
      <!-- 导入功能区域 -->
      <el-card class="feature-card">
        <template #header>
          <div class="card-header">
            <span>Excel 导入</span>
            <el-button type="primary" link @click="downloadTemplate">
              <el-icon><Download /></el-icon>下载模板
            </el-button>
          </div>
        </template>

        <div class="upload-section">
          <el-upload
            class="excel-uploader"
            drag
            action="#"
            :auto-upload="false"
            :on-change="handleFileChange"
            :show-file-list="false"
            accept=".xlsx,.xls"
          >
            <el-icon class="el-icon--upload" :size="50"><UploadFilled /></el-icon>
            <div class="el-upload__text">
              将 Excel 文件拖到此处，或<em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">
                支持 .xlsx 和 .xls 格式，文件大小不超过 10MB
              </div>
            </template>
          </el-upload>

          <!-- 导入结果预览 -->
          <div v-if="importData.length > 0" class="import-preview">
            <div class="preview-header">
              <span>导入数据预览（共 {{ importData.length }} 条）</span>
              <el-button type="primary" size="small" @click="confirmImport">
                <el-icon><Check /></el-icon>确认导入
              </el-button>
            </div>
            <el-table :data="importData.slice(0, 10)" border size="small">
              <el-table-column
                v-for="key in importColumns"
                :key="key"
                :prop="key"
                :label="key"
                min-width="120"
              />
            </el-table>
            <div v-if="importData.length > 10" class="more-data-tip">
              还有 {{ importData.length - 10 }} 条数据未显示...
            </div>
          </div>
        </div>
      </el-card>

      <!-- 导出功能区域 -->
      <el-card class="feature-card">
        <template #header>
          <div class="card-header">
            <span>Excel 导出</span>
            <div class="header-actions">
              <el-radio-group v-model="exportType" size="small">
                <el-radio-button value="all">导出全部</el-radio-button>
                <el-radio-button value="selected">导出选中</el-radio-button>
                <el-radio-button value="current">导出当前页</el-radio-button>
              </el-radio-group>
              <el-button type="success" size="small" @click="exportExcel">
                <el-icon><Download /></el-icon>导出 Excel
              </el-button>
            </div>
          </div>
        </template>

        <div class="export-section">
          <el-table
            ref="exportTableRef"
            :data="tableData"
            border
            @selection-change="handleSelectionChange"
          >
            <el-table-column type="selection" width="55" />
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="name" label="姓名" width="120" />
            <el-table-column prop="gender" label="性别" width="80">
              <template #default="{ row }">
                <el-tag :type="row.gender === '男' ? 'primary' : 'danger'">
                  {{ row.gender }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="age" label="年龄" width="80" />
            <el-table-column prop="department" label="部门" width="120" />
            <el-table-column prop="position" label="职位" width="150" />
            <el-table-column prop="salary" label="薪资" width="120">
              <template #default="{ row }">
                ¥{{ row.salary.toLocaleString() }}
              </template>
            </el-table-column>
            <el-table-column prop="phone" label="电话" width="140" />
            <el-table-column prop="email" label="邮箱" min-width="180" />
            <el-table-column prop="joinDate" label="入职日期" width="120" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === '在职' ? 'success' : 'info'">
                  {{ row.status }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="pageNum"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="total"
              layout="total, sizes, prev, pager, next"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </div>
      </el-card>

      <!-- 高级导出选项 -->
      <el-card class="feature-card">
        <template #header>
          <div class="card-header">
            <span>高级导出选项</span>
          </div>
        </template>

        <el-form :model="exportOptions" label-width="120px">
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="文件名">
                <el-input v-model="exportOptions.filename" placeholder="请输入文件名" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="工作表名">
                <el-input v-model="exportOptions.sheetName" placeholder="请输入工作表名" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="文件格式">
                <el-select v-model="exportOptions.fileType" style="width: 100%">
                  <el-option label=".xlsx" value="xlsx" />
                  <el-option label=".xls" value="xls" />
                  <el-option label=".csv" value="csv" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="表头样式">
                <el-switch v-model="exportOptions.headerStyle" active-text="加粗" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="自动列宽">
                <el-switch v-model="exportOptions.autoWidth" active-text="启用" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="包含序号">
                <el-switch v-model="exportOptions.includeIndex" active-text="包含" />
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { Document, Download, UploadFilled, Check } from '@element-plus/icons-vue'
import * as XLSX from 'xlsx'
import { saveAs } from 'file-saver'
import type { UploadFile } from 'element-plus'

// 表格数据
const tableData = ref([
  { id: 1, name: '张三', gender: '男', age: 28, department: '技术部', position: '高级工程师', salary: 15000, phone: '13800138001', email: 'zhangsan@example.com', joinDate: '2020-03-15', status: '在职' },
  { id: 2, name: '李四', gender: '女', age: 25, department: '产品部', position: '产品经理', salary: 14000, phone: '13800138002', email: 'lisi@example.com', joinDate: '2021-06-20', status: '在职' },
  { id: 3, name: '王五', gender: '男', age: 32, department: '运营部', position: '运营经理', salary: 13000, phone: '13800138003', email: 'wangwu@example.com', joinDate: '2019-01-10', status: '在职' },
  { id: 4, name: '赵六', gender: '女', age: 27, department: '技术部', position: '前端开发', salary: 12000, phone: '13800138004', email: 'zhaoliu@example.com', joinDate: '2021-09-05', status: '在职' },
  { id: 5, name: '钱七', gender: '男', age: 30, department: '人事部', position: 'HR经理', salary: 11000, phone: '13800138005', email: 'qianqi@example.com', joinDate: '2018-11-20', status: '在职' },
  { id: 6, name: '孙八', gender: '女', age: 26, department: '财务部', position: '会计', salary: 9000, phone: '13800138006', email: 'sunba@example.com', joinDate: '2022-02-28', status: '在职' },
  { id: 7, name: '周九', gender: '男', age: 29, department: '技术部', position: '后端开发', salary: 13500, phone: '13800138007', email: 'zhoujiu@example.com', joinDate: '2020-08-15', status: '离职' },
  { id: 8, name: '吴十', gender: '女', age: 24, department: '市场部', position: '市场专员', salary: 8500, phone: '13800138008', email: 'wushi@example.com', joinDate: '2022-07-10', status: '在职' },
  { id: 9, name: '郑十一', gender: '男', age: 31, department: '技术部', position: '架构师', salary: 25000, phone: '13800138009', email: 'zheng11@example.com', joinDate: '2017-05-20', status: '在职' },
  { id: 10, name: '陈十二', gender: '女', age: 23, department: '设计部', position: 'UI设计师', salary: 10000, phone: '13800138010', email: 'chen12@example.com', joinDate: '2023-01-15', status: '在职' },
])

const total = ref(100)
const pageNum = ref(1)
const pageSize = ref(10)

// 导入相关
const importData = ref<any[]>([])
const importColumns = ref<string[]>([])

// 导出相关
const exportType = ref('all')
const selectedRows = ref<any[]>([])
const exportTableRef = ref()

// 导出选项
const exportOptions = reactive({
  filename: '员工信息表',
  sheetName: '员工数据',
  fileType: 'xlsx',
  headerStyle: true,
  autoWidth: true,
  includeIndex: false,
})

// 处理文件上传
const handleFileChange = (uploadFile: UploadFile) => {
  const file = uploadFile.raw
  if (!file) return

  // 检查文件类型
  const validTypes = ['.xlsx', '.xls']
  const fileExt = file.name.substring(file.name.lastIndexOf('.')).toLowerCase()
  if (!validTypes.includes(fileExt)) {
    ElMessage.error('请上传 Excel 文件（.xlsx 或 .xls）')
    return
  }

  // 检查文件大小
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.error('文件大小不能超过 10MB')
    return
  }

  // 读取 Excel 文件
  const reader = new FileReader()
  reader.onload = (e) => {
    const data = new Uint8Array(e.target?.result as ArrayBuffer)
    const workbook = XLSX.read(data, { type: 'array' })
    const firstSheet = workbook.Sheets[workbook.SheetNames[0]]
    const jsonData = XLSX.utils.sheet_to_json(firstSheet)

    if (jsonData.length > 0) {
      importData.value = jsonData
      importColumns.value = Object.keys(jsonData[0] as object)
      ElMessage.success(`成功读取 ${jsonData.length} 条数据`)
    } else {
      ElMessage.warning('Excel 文件为空')
    }
  }
  reader.readAsArrayBuffer(file)
}

// 确认导入
const confirmImport = () => {
  ElMessage.success(`成功导入 ${importData.value.length} 条数据`)
  importData.value = []
  importColumns.value = []
}

// 下载模板
const downloadTemplate = () => {
  const templateData = [
    { 姓名: '张三', 性别: '男', 年龄: 28, 部门: '技术部', 职位: '工程师', 薪资: 15000, 电话: '13800138001', 邮箱: 'zhangsan@example.com', 入职日期: '2020-03-15', 状态: '在职' },
    { 姓名: '李四', 性别: '女', 年龄: 25, 部门: '产品部', 职位: '产品经理', 薪资: 14000, 电话: '13800138002', 邮箱: 'lisi@example.com', 入职日期: '2021-06-20', 状态: '在职' },
  ]

  const worksheet = XLSX.utils.json_to_sheet(templateData)
  const workbook = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(workbook, worksheet, '模板')

  // 设置列宽
  worksheet['!cols'] = [
    { wch: 10 }, { wch: 8 }, { wch: 8 }, { wch: 12 },
    { wch: 15 }, { wch: 10 }, { wch: 15 }, { wch: 20 }, { wch: 15 }, { wch: 8 }
  ]

  const excelBuffer = XLSX.write(workbook, { bookType: 'xlsx', type: 'array' })
  const blob = new Blob([excelBuffer], { type: 'application/octet-stream' })
  saveAs(blob, '员工信息导入模板.xlsx')

  ElMessage.success('模板下载成功')
}

// 处理选中行变化
const handleSelectionChange = (selection: any[]) => {
  selectedRows.value = selection
}

// 导出 Excel
const exportExcel = () => {
  let dataToExport: any[] = []

  // 根据导出类型选择数据
  switch (exportType.value) {
    case 'selected':
      if (selectedRows.value.length === 0) {
        ElMessage.warning('请先选择要导出的数据')
        return
      }
      dataToExport = selectedRows.value
      break
    case 'current':
      dataToExport = tableData.value
      break
    case 'all':
    default:
      // 模拟导出全部数据
      dataToExport = Array.from({ length: 100 }, (_, i) => ({
        ...tableData.value[i % tableData.value.length],
        id: i + 1
      }))
      break
  }

  // 处理数据格式
  const exportData = dataToExport.map((item, index) => {
    const row: any = {}
    if (exportOptions.includeIndex) {
      row['序号'] = index + 1
    }
    row['ID'] = item.id
    row['姓名'] = item.name
    row['性别'] = item.gender
    row['年龄'] = item.age
    row['部门'] = item.department
    row['职位'] = item.position
    row['薪资'] = item.salary
    row['电话'] = item.phone
    row['邮箱'] = item.email
    row['入职日期'] = item.joinDate
    row['状态'] = item.status
    return row
  })

  // 创建工作表
  const worksheet = XLSX.utils.json_to_sheet(exportData)

  // 设置表头样式
  if (exportOptions.headerStyle) {
    const range = XLSX.utils.decode_range(worksheet['!ref'] || 'A1')
    for (let col = range.s.c; col <= range.e.c; col++) {
      const cellRef = XLSX.utils.encode_cell({ r: 0, c: col })
      if (worksheet[cellRef]) {
        worksheet[cellRef].s = {
          font: { bold: true },
          fill: { fgColor: { rgb: 'CCCCCC' } }
        }
      }
    }
  }

  // 自动列宽
  if (exportOptions.autoWidth) {
    worksheet['!cols'] = Object.keys(exportData[0] || {}).map(key => ({
      wch: Math.max(key.length * 2, 12)
    }))
  }

  // 创建工作簿
  const workbook = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(workbook, worksheet, exportOptions.sheetName)

  // 导出文件
  const excelBuffer = XLSX.write(workbook, {
    bookType: exportOptions.fileType as XLSX.BookType,
    type: 'array'
  })
  const blob = new Blob([excelBuffer], { type: 'application/octet-stream' })
  saveAs(blob, `${exportOptions.filename}.${exportOptions.fileType}`)

  ElMessage.success(`成功导出 ${dataToExport.length} 条数据`)
}

// 分页处理
const handleSizeChange = (val: number) => {
  pageSize.value = val
  // 重新加载数据
}

const handleCurrentChange = (val: number) => {
  pageNum.value = val
  // 重新加载数据
}
</script>

<style scoped lang="scss">
.page-container {
  padding: 20px;
  background-color: #f0f2f5;
  min-height: calc(100vh - 60px);
  .content-wrapper {
    display: flex;
    flex-direction: column;
    gap: 20px;

    .feature-card {
      :deep(.el-card__header) {
        padding: 15px 20px;
      }

      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        font-weight: 600;

        .header-actions {
          display: flex;
          gap: 12px;
        }
      }
    }
  }
}

// 上传区域样式
.upload-section {
  .excel-uploader {
    :deep(.el-upload) {
      width: 100%;
    }

    :deep(.el-upload-dragger) {
      width: 100%;
      height: 200px;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
    }
  }

  .import-preview {
    margin-top: 20px;
    padding: 20px;
    background: #f5f7fa;
    border-radius: 8px;

    .preview-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 15px;
      font-weight: 600;
    }

    .more-data-tip {
      text-align: center;
      padding: 10px;
      color: #909399;
      font-size: 14px;
    }
  }
}

// 导出区域样式
.export-section {
  .pagination-wrapper {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid #ebeef5;
  }
}
</style>
