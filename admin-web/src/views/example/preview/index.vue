<template>
  <div class="page-container">
    <div class="section-header">
      <div class="header-main">
        <div class="title-area">
          <el-icon :size="22" class="title-icon"><View /></el-icon>
          <div class="title-text">
            <span class="main-title">文件在线预览</span>
            <span class="sub-title">支持 PDF、图片、Office 文档在线预览</span>
          </div>
        </div>
      </div>
    </div>

    <div class="content-wrapper">
      <!-- 文件列表 -->
      <el-card class="file-list-card">
        <template #header>
          <div class="card-header">
            <span>文件列表</span>
            <el-upload
              action="#"
              :auto-upload="false"
              :on-change="handleFileChange"
              :show-file-list="false"
            >
              <el-button type="primary">
                <el-icon><Upload /></el-icon>上传文件
              </el-button>
            </el-upload>
          </div>
        </template>
        <el-table :data="fileList" style="width: 100%">
          <el-table-column prop="name" label="文件名" min-width="200">
            <template #default="{ row }">
              <div class="file-name-cell">
                <el-icon :size="20" class="file-icon" :style="{ color: getFileColor(row.type) }">
                  <Document v-if="isDocument(row.type)" />
                  <Picture v-else-if="isImage(row.type)" />
                  <Film v-else-if="isVideo(row.type)" />
                  <Files v-else />
                </el-icon>
                <span>{{ row.name }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="type" label="类型" width="100" />
          <el-table-column prop="size" label="大小" width="120">
            <template #default="{ row }">
              {{ formatFileSize(row.size) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="previewFile(row)">
                <el-icon><View /></el-icon>预览
              </el-button>
              <el-button type="primary" link @click="downloadFile(row)">
                <el-icon><Download /></el-icon>下载
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <!-- 预览区域 -->
      <el-card class="preview-card">
        <template #header>
          <div class="card-header">
            <span>文件预览</span>
            <div class="preview-controls">
              <el-button-group v-if="currentFile?.type === 'pdf'">
                <el-button @click="zoomOut"><el-icon><ZoomOut /></el-icon></el-button>
                <el-button @click="zoomIn"><el-icon><ZoomIn /></el-icon></el-button>
                <el-button @click="rotate"><el-icon><RefreshRight /></el-icon></el-button>
              </el-button-group>
            </div>
          </div>
        </template>
        <div class="preview-content">
          <el-empty v-if="!currentFile" description="请选择文件进行预览" />
          
          <!-- PDF 预览 -->
          <div v-else-if="currentFile.type === 'pdf'" class="pdf-preview">
            <iframe :src="currentFile.url" width="100%" height="600px" />
          </div>
          
          <!-- 图片预览 -->
          <div v-else-if="isImage(currentFile.type)" class="image-preview">
            <el-image
              :src="currentFile.url"
              :preview-src-list="[currentFile.url]"
              fit="contain"
              style="max-height: 600px"
            />
          </div>
          
          <!-- Office 文档预览 -->
          <div v-else-if="isOffice(currentFile.type)" class="office-preview">
            <iframe
              :src="`https://view.officeapps.live.com/op/embed.aspx?src=${encodeURIComponent(currentFile.url)}`"
              width="100%"
              height="600px"
              frameborder="0"
            />
          </div>
          
          <!-- 文本文件预览 -->
          <div v-else-if="isText(currentFile.type)" class="text-preview">
            <pre>{{ textContent }}</pre>
          </div>
          
          <!-- 不支持的格式 -->
          <div v-else class="unsupported-preview">
            <el-empty description="该文件格式暂不支持预览">
              <el-button type="primary" @click="downloadFile(currentFile)">下载文件</el-button>
            </el-empty>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { View, Upload, Download, Document, Picture, Film, Files, ZoomIn, ZoomOut, RefreshRight } from '@element-plus/icons-vue'
import type { UploadFile } from 'element-plus'

interface FileItem {
  id: string
  name: string
  type: string
  size: number
  url: string
}

const fileList = ref<FileItem[]>([
  { id: '1', name: '项目需求文档.pdf', type: 'pdf', size: 1024 * 1024 * 2.5, url: 'https://mozilla.github.io/pdf.js/web/compressed.tracemonkey-pldi-09.pdf' },
  { id: '2', name: '产品设计图.png', type: 'png', size: 1024 * 1024 * 1.2, url: 'https://cube.elemecdn.com/6/94/4d3ea53c084bad6931a56d5158a48jpeg.jpeg' },
  { id: '3', name: '工作总结.docx', type: 'docx', size: 1024 * 512, url: 'https://example.com/document.docx' },
  { id: '4', name: '财务报表.xlsx', type: 'xlsx', size: 1024 * 256, url: 'https://example.com/spreadsheet.xlsx' },
  { id: '5', name: '演示文稿.pptx', type: 'pptx', size: 1024 * 1024 * 5, url: 'https://example.com/presentation.pptx' },
])

const currentFile = ref<FileItem | null>(null)
const textContent = ref('')

const isDocument = (type: string) => {
  return ['pdf', 'doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx', 'txt'].includes(type)
}

const isImage = (type: string) => {
  return ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp'].includes(type)
}

const isVideo = (type: string) => {
  return ['mp4', 'avi', 'mov', 'wmv'].includes(type)
}

const isOffice = (type: string) => {
  return ['doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx'].includes(type)
}

const isText = (type: string) => {
  return ['txt', 'json', 'xml', 'html', 'css', 'js'].includes(type)
}

const getFileColor = (type: string) => {
  if (isImage(type)) return '#67C23A'
  if (type === 'pdf') return '#F56C6C'
  if (isOffice(type)) return '#409EFF'
  return '#909399'
}

const formatFileSize = (size: number) => {
  if (size < 1024) return size + ' B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(2) + ' KB'
  return (size / 1024 / 1024).toFixed(2) + ' MB'
}

const handleFileChange = (uploadFile: UploadFile) => {
  const file = uploadFile.raw
  if (!file) return

  const newFile: FileItem = {
    id: Date.now().toString(),
    name: file.name,
    type: file.name.split('.').pop()?.toLowerCase() || '',
    size: file.size,
    url: URL.createObjectURL(file)
  }

  fileList.value.push(newFile)
  ElMessage.success('文件上传成功')
}

const previewFile = (file: FileItem) => {
  currentFile.value = file
  
  if (isText(file.type)) {
    // 读取文本内容
    fetch(file.url)
      .then(res => res.text())
      .then(text => {
        textContent.value = text
      })
  }
}

const downloadFile = (file: FileItem) => {
  ElMessage.success(`开始下载: ${file.name}`)
}

const zoomIn = () => {
  ElMessage.info('放大')
}

const zoomOut = () => {
  ElMessage.info('缩小')
}

const rotate = () => {
  ElMessage.info('旋转')
}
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
      gap: 16px;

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
    }
  }

  .content-wrapper {
    display: grid;
    grid-template-columns: 400px 1fr;
    gap: 20px;

    .file-list-card {
      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }

      .file-name-cell {
        display: flex;
        align-items: center;
        gap: 8px;

        .file-icon {
          font-size: 20px;
        }
      }
    }

    .preview-card {
      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }

      .preview-content {
        min-height: 600px;
        background: #f5f7fa;
        border-radius: 4px;

        .pdf-preview,
        .office-preview {
          iframe {
            border: none;
            border-radius: 4px;
          }
        }

        .image-preview {
          display: flex;
          justify-content: center;
          align-items: center;
          padding: 20px;
        }

        .text-preview {
          padding: 20px;
          max-height: 600px;
          overflow: auto;

          pre {
            margin: 0;
            white-space: pre-wrap;
            word-wrap: break-word;
            font-family: 'Courier New', monospace;
            font-size: 14px;
            line-height: 1.6;
          }
        }

        .unsupported-preview {
          display: flex;
          justify-content: center;
          align-items: center;
          height: 600px;
        }
      }
    }
  }
}
</style>
