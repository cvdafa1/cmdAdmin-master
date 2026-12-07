<template>
  <div class="page-container">
    <div class="toolbar no-print">
      <div class="toolbar-left">
        <h2 class="page-title">
          <el-icon><Printer /></el-icon>
          打印功能
        </h2>
        <span class="page-subtitle">支持页面打印、PDF导出、打印预览等功能</span>
      </div>
      <div class="toolbar-right">
        <el-button @click="printPage">
          <el-icon><Printer /></el-icon>打印页面
        </el-button>
        <el-button type="primary" @click="exportPDF">
          <el-icon><Document /></el-icon>导出PDF
        </el-button>
      </div>
    </div>

    <div class="content-wrapper">
      <!-- 打印区域 -->
      <div id="print-area" class="print-area">
        <div class="print-header">
          <h1>销售订单</h1>
          <div class="order-info">
            <p><strong>订单编号：</strong>SO20240215001</p>
            <p><strong>订单日期：</strong>2024年1月5日</p>
            <p><strong>客户名称：</strong>张三科技有限公司</p>
          </div>
        </div>

        <div class="print-section">
          <h3>商品明细</h3>
          <table class="print-table">
            <thead>
              <tr>
                <th>序号</th>
                <th>商品名称</th>
                <th>规格型号</th>
                <th>数量</th>
                <th>单价</th>
                <th>金额</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(item, index) in orderItems" :key="item.id">
                <td>{{ index + 1 }}</td>
                <td>{{ item.name }}</td>
                <td>{{ item.spec }}</td>
                <td>{{ item.quantity }}</td>
                <td>¥{{ item.price.toFixed(2) }}</td>
                <td>¥{{ (item.quantity * item.price).toFixed(2) }}</td>
              </tr>
            </tbody>
            <tfoot>
              <tr>
                <td colspan="5" style="text-align: right;"><strong>合计：</strong></td>
                <td><strong>¥{{ totalAmount.toFixed(2) }}</strong></td>
              </tr>
            </tfoot>
          </table>
        </div>

        <div class="print-section">
          <h3>收货信息</h3>
          <div class="info-grid">
            <div class="info-item">
              <label>收货人：</label>
              <span>张三</span>
            </div>
            <div class="info-item">
              <label>联系电话：</label>
              <span>13800138000</span>
            </div>
            <div class="info-item">
              <label>收货地址：</label>
              <span>北京市朝阳区xxx街道xxx号</span>
            </div>
          </div>
        </div>

        <div class="print-footer">
          <div class="signature-area">
            <div class="signature-item">
              <span>制单人：</span>
              <span class="signature-line">___________</span>
            </div>
            <div class="signature-item">
              <span>审核人：</span>
              <span class="signature-line">___________</span>
            </div>
            <div class="signature-item">
              <span>客户签字：</span>
              <span class="signature-line">___________</span>
            </div>
          </div>
          <p class="print-date">打印时间：{{ currentDate }}</p>
        </div>
      </div>

      <!-- 打印设置 -->
      <el-card class="settings-card no-print">
        <template #header>
          <div class="card-header">
            <span>打印设置</span>
          </div>
        </template>
        <el-form label-width="120px">
          <el-form-item label="纸张大小">
            <el-select v-model="printSettings.paperSize" style="width: 200px">
              <el-option label="A4" value="A4" />
              <el-option label="A5" value="A5" />
              <el-option label="Letter" value="Letter" />
            </el-select>
          </el-form-item>
          <el-form-item label="打印方向">
            <el-radio-group v-model="printSettings.orientation">
              <el-radio value="portrait">纵向</el-radio>
              <el-radio value="landscape">横向</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="页边距">
            <el-slider v-model="printSettings.margin" :max="50" show-input />
          </el-form-item>
          <el-form-item label="显示页眉">
            <el-switch v-model="printSettings.showHeader" />
          </el-form-item>
          <el-form-item label="显示页脚">
            <el-switch v-model="printSettings.showFooter" />
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Printer, Document } from '@element-plus/icons-vue'

const orderItems = ref([
  { id: 1, name: '笔记本电脑', spec: 'ThinkPad X1 Carbon', quantity: 2, price: 8999 },
  { id: 2, name: '无线鼠标', spec: 'Logitech MX Master 3', quantity: 5, price: 699 },
  { id: 3, name: '机械键盘', spec: 'Keychron K2', quantity: 3, price: 498 },
  { id: 4, name: '显示器', spec: 'Dell U2720Q 27英寸4K', quantity: 2, price: 3299 },
])

const totalAmount = computed(() => {
  return orderItems.value.reduce((sum, item) => sum + item.quantity * item.price, 0)
})

const currentDate = new Date().toLocaleString('zh-CN')

const printSettings = ref({
  paperSize: 'A4',
  orientation: 'portrait',
  margin: 20,
  showHeader: true,
  showFooter: true
})

const printPage = () => {
  const printContent = document.getElementById('print-area')
  if (!printContent) return

  // 创建一个新的窗口用于打印
  const printWindow = window.open('', '_blank')
  if (!printWindow) {
    ElMessage.warning('请允许弹出窗口以进行打印')
    return
  }

  // 构建打印文档
  const html = `
    <!DOCTYPE html>
    <html>
    <head>
      <title>打印</title>
      <style>
        @page {
          size: ${printSettings.value.paperSize} ${printSettings.value.orientation};
          margin: ${printSettings.value.margin}mm;
        }
        body {
          font-family: 'Microsoft YaHei', 'SimSun', sans-serif;
          font-size: 14px;
          line-height: 1.6;
          color: #333;
          margin: 0;
          padding: 0;
        }
        .print-container {
          max-width: 100%;
          margin: 0 auto;
        }
        .print-header {
          text-align: center;
          margin-bottom: 30px;
          padding-bottom: 20px;
          border-bottom: 2px solid #333;
        }
        .print-header h1 {
          margin: 0 0 20px 0;
          font-size: 28px;
        }
        .order-info {
          display: flex;
          justify-content: space-around;
          flex-wrap: wrap;
          gap: 10px;
        }
        .order-info p {
          margin: 0;
        }
        .print-section {
          margin-bottom: 30px;
        }
        .print-section h3 {
          margin: 0 0 15px 0;
          font-size: 16px;
          border-left: 4px solid var(--color-primary);
          padding-left: 10px;
        }
        .print-table {
          width: 100%;
          border-collapse: collapse;
        }
        .print-table th, .print-table td {
          border: 1px solid #ddd;
          padding: 10px;
          text-align: left;
        }
        .print-table th {
          background: #f5f7fa;
          font-weight: 600;
        }
        .print-table tfoot td {
          background: #f5f7fa;
        }
        .info-grid {
          display: grid;
          grid-template-columns: repeat(2, 1fr);
          gap: 15px;
        }
        .info-item label {
          font-weight: 600;
          color: var(--text-secondary);
        }
        .print-footer {
          margin-top: 50px;
          padding-top: 30px;
          border-top: 1px solid #ddd;
        }
        .signature-area {
          display: flex;
          justify-content: space-around;
          margin-bottom: 30px;
        }
        .signature-line {
          display: inline-block;
          width: 120px;
          border-bottom: 1px solid #333;
          margin-left: 10px;
        }
        .print-date {
          text-align: right;
          color: var(--text-secondary);
          font-size: 12px;
        }
      </style>
    </head>
    <body>
      <div class="print-container">
        ${printContent.innerHTML}
      </div>
    </body>
    </html>
  `

  printWindow.document.write(html)
  printWindow.document.close()

  // 等待样式加载完成后打印
  printWindow.onload = () => {
    printWindow.print()
    printWindow.close()
  }

  // 如果 onload 不触发，延迟打印
  setTimeout(() => {
    printWindow.print()
    printWindow.close()
  }, 500)
}

const exportPDF = () => {
  ElMessage.success('PDF导出功能（实际项目中可使用jsPDF或html2pdf.js）')
}
</script>

<style scoped lang="scss">
.page-container {
  padding: 20px;
  background-color: var(--bg-secondary);
  min-height: calc(100vh - 120px);

  .toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    padding: 20px;
    background: var(--bg-primary);
    border-radius: 8px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);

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
      color: var(--text-secondary);
      font-size: 14px;
      margin-left: 12px;
    }

    .toolbar-right {
      display: flex;
      gap: 10px;
    }
  }

  .content-wrapper {
    display: flex;
    flex-direction: column;
    gap: 20px;

    .print-area {
      background: var(--bg-primary);
      padding: 40px;
      border-radius: 8px;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);

      .print-header {
        text-align: center;
        margin-bottom: 30px;
        padding-bottom: 20px;
        border-bottom: 2px solid #333;

        h1 {
          margin: 0 0 20px 0;
          font-size: 28px;
        }

        .order-info {
          display: flex;
          justify-content: space-around;
          flex-wrap: wrap;
          gap: 10px;

          p {
            margin: 0;
          }
        }
      }

      .print-section {
        margin-bottom: 30px;

        h3 {
          margin: 0 0 15px 0;
          font-size: 16px;
          border-left: 4px solid var(--color-primary);
          padding-left: 10px;
        }
      }

      .print-table {
        width: 100%;
        border-collapse: collapse;

        th, td {
          border: 1px solid #ddd;
          padding: 10px;
          text-align: left;
        }

        th {
          background: #f5f7fa;
          font-weight: 600;
        }

        tfoot td {
          background: #f5f7fa;
        }
      }

      .info-grid {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: 15px;

        .info-item {
          label {
            font-weight: 600;
            color: var(--text-secondary);
          }
        }
      }

      .print-footer {
        margin-top: 50px;
        padding-top: 30px;
        border-top: 1px solid #ddd;

        .signature-area {
          display: flex;
          justify-content: space-around;
          margin-bottom: 30px;

          .signature-item {
            .signature-line {
              display: inline-block;
              width: 120px;
              border-bottom: 1px solid #333;
              margin-left: 10px;
            }
          }
        }

        .print-date {
          text-align: right;
          color: var(--text-secondary);
          font-size: 12px;
        }
      }
    }

    .settings-card {
      :deep(.el-card__header) {
        padding: 15px 20px;
      }

      .card-header {
        font-weight: 600;
      }
    }
  }
}

// 打印样式
@media print {
  .no-print {
    display: none !important;
  }

  .page-container {
    padding: 0;
    background: var(--bg-primary);
  }

  .print-area {
    box-shadow: none !important;
    padding: 0 !important;
  }
}
</style>
