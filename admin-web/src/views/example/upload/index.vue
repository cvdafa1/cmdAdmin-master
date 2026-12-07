<template>
  <div class="page-container">
    <div class="content-wrapper">
      <!-- 基础上传示例 -->
      <el-card class="upload-card">
        <template #header>
          <div class="card-header">
            <span>基础上传</span>
            <el-tag size="small">点击上传</el-tag>
          </div>
        </template>
        <div class="upload-demo">
          <el-upload
            class="upload-basic"
            drag
            action="/api/upload/file"
            :on-preview="handlePreview"
            :on-remove="handleRemove"
            :before-remove="beforeRemove"
            :limit="3"
            :on-exceed="handleExceed"
            :file-list="fileList"
            multiple
          >
            <el-icon class="el-icon--upload"><upload-filled /></el-icon>
            <div class="el-upload__text">
              将文件拖到此处，<em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">
                支持 jpg/png 文件，单个文件不超过 5MB，最多上传 3 个文件
              </div>
            </template>
          </el-upload>
        </div>
      </el-card>

      <!-- 头像上传示例 -->
      <el-card class="upload-card">
        <template #header>
          <div class="card-header">
            <span>头像上传</span>
            <el-tag size="small" type="success">图片裁剪</el-tag>
          </div>
        </template>
        <div class="avatar-upload-demo">
          <el-upload
            class="avatar-uploader"
            action="/api/upload/avatar"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
            :before-upload="beforeAvatarUpload"
          >
            <img v-if="avatarUrl" :src="avatarUrl" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="upload-hint">点击上传头像，支持 jpg/png 格式</div>
        </div>
      </el-card>

      <!-- 分片上传示例 -->
      <el-card class="upload-card">
        <template #header>
          <div class="card-header">
            <span>大文件分片上传</span>
            <el-tag size="small" type="warning">断点续传</el-tag>
          </div>
        </template>
        <div class="chunk-upload-demo">
          <el-upload
            ref="chunkUploadRef"
            class="upload-chunk"
            action="#"
            :auto-upload="false"
            :on-change="handleChunkFileChange"
            :show-file-list="true"
          >
            <template #trigger>
              <el-button type="primary">选择大文件</el-button>
            </template>
            <el-button 
              class="ml-3" 
              type="success" 
              @click="submitChunkUpload"
              :disabled="!chunkFile"
            >
              开始上传
            </el-button>
            <template #tip>
              <div class="el-upload__tip">
                支持大文件分片上传，单个文件最大 500MB
              </div>
            </template>
          </el-upload>
          
          <div v-if="chunkProgress > 0" class="chunk-progress">
            <div class="progress-info">
              <span>上传进度</span>
              <span>{{ chunkProgress }}%</span>
            </div>
            <el-progress :percentage="chunkProgress" :status="chunkStatus" />
          </div>
        </div>
      </el-card>

      <!-- 文件列表管理 -->
      <el-card class="upload-card file-list-card">
        <template #header>
          <div class="card-header">
            <span>文件列表管理</span>
            <el-button type="primary" size="small" @click="refreshFileList">
              <el-icon><Refresh /></el-icon>刷新
            </el-button>
          </div>
        </template>
        
        <el-table :data="uploadedFiles" style="width: 100%">
          <el-table-column type="index" width="50" />
          <el-table-column label="文件名" prop="name" min-width="200">
            <template #default="{ row }">
              <div class="file-name-cell">
                <el-icon :size="20" class="file-icon">
                  <Document v-if="isDocument(row.type)" />
                  <Picture v-else-if="isImage(row.type)" />
                  <VideoCamera v-else-if="isVideo(row.type)" />
                  <Files v-else />
                </el-icon>
                <span class="file-name">{{ row.name }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="文件大小" width="120">
            <template #default="{ row }">
              {{ formatFileSize(row.size) }}
            </template>
          </el-table-column>
          <el-table-column label="上传时间" width="180">
            <template #default="{ row }">
              {{ formatDate(row.uploadTime) }}
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 'success' ? 'success' : 'info'">
                {{ row.status === 'success' ? '成功' : '处理中' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="downloadFile(row)">
                <el-icon><Download /></el-icon>下载
              </el-button>
              <el-button type="primary" link @click="previewFile(row)">
                <el-icon><View /></el-icon>预览
              </el-button>
              <el-button type="danger" link @click="deleteFile(row)">
                <el-icon><Delete /></el-icon>删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="pageNum"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50]"
            :total="total"
            layout="total, sizes, prev, pager, next"
            @size-change="refreshFileList"
            @current-change="refreshFileList"
          />
        </div>
      </el-card>
    </div>

    <!-- 图片预览弹窗 -->
    <el-dialog v-model="previewVisible" title="图片预览" width="800px">
      <img :src="previewUrl" style="width: 100%;" />
    </el-dialog>

    <!-- 文件预览弹窗 -->
    <el-dialog v-model="filePreviewVisible" title="文件预览" width="800px">
      <div v-if="previewFileType === 'image'">
        <img :src="previewFileUrl" style="max-width: 100%;" />
      </div>
      <div v-else-if="previewFileType === 'pdf'" class="pdf-preview">
        <iframe :src="previewFileUrl" width="100%" height="600px"></iframe>
      </div>
      <div v-else class="unsupported-preview">
        <el-empty description="该文件类型暂不支持预览">
          <el-button type="primary" @click="downloadFile(currentFile)">
            下载文件
          </el-button>
        </el-empty>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Upload, UploadFilled, Plus, Refresh, 
  Document, Picture, VideoCamera, Files,
  Download, View, Delete
} from '@element-plus/icons-vue'
import type { UploadFile, UploadRawFile } from 'element-plus'

// 基础上传
const fileList = ref([
  {
    name: 'food.jpeg',
    url: 'https://fuss10.elemecdn.com/3/63/4e7f3a15429bfda99bce42a18cdd1jpeg.jpeg?imageMogr2/thumbnail/360x360/format/webp/quality/100',
  },
  {
    name: 'plant-1.png',
    url: '/images/plant-1.png',
  },
])

const handleRemove = (file: UploadFile, fileList: UploadFile[]) => {
  // 处理文件移除
}

const handlePreview = (file: UploadFile) => {
  // 处理文件预览
}

const handleExceed = () => {
  ElMessage.warning('最多只能上传 3 个文件')
}

const beforeRemove = (uploadFile: UploadFile) => {
  return ElMessageBox.confirm(
    `确定移除文件 ${uploadFile.name} 吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => true).catch(() => false)
}

// 头像上传
const avatarUrl = ref('')

const handleAvatarSuccess = (response: any, uploadFile: UploadFile) => {
  avatarUrl.value = URL.createObjectURL(uploadFile.raw!)
  ElMessage.success('头像上传成功')
}

const beforeAvatarUpload = (rawFile: UploadRawFile) => {
  const isJPG = rawFile.type === 'image/jpeg'
  const isPNG = rawFile.type === 'image/png'
  const isLt2M = rawFile.size / 1024 / 1024 < 2

  if (!isJPG && !isPNG) {
    ElMessage.error('头像只能是 JPG 或 PNG 格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('头像大小不能超过 2MB!')
    return false
  }
  return true
}

// 分片上传
const chunkUploadRef = ref()
const chunkFile = ref<UploadFile | null>(null)
const chunkProgress = ref(0)
const chunkStatus = ref('')

const handleChunkFileChange = (uploadFile: UploadFile) => {
  chunkFile.value = uploadFile
  chunkProgress.value = 0
  chunkStatus.value = ''
}

const submitChunkUpload = async () => {
  if (!chunkFile.value) return
  
  // 模拟分片上传
  chunkStatus.value = ''
  for (let i = 0; i <= 100; i += 10) {
    await new Promise(resolve => setTimeout(resolve, 200))
    chunkProgress.value = i
  }
  
  chunkStatus.value = 'success'
  ElMessage.success('文件上传成功')
  chunkFile.value = null
  chunkUploadRef.value?.clearFiles()
}

// 文件列表管理
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(100)

const uploadedFiles = reactive([
  { id: '1', name: '项目需求文档.pdf', size: 1024 * 1024 * 2.5, type: 'application/pdf', uploadTime: new Date(), status: 'success' },
  { id: '2', name: '产品设计图.png', size: 1024 * 1024 * 1.2, type: 'image/png', uploadTime: new Date(Date.now() - 86400000), status: 'success' },
  { id: '3', name: '演示视频.mp4', size: 1024 * 1024 * 50, type: 'video/mp4', uploadTime: new Date(Date.now() - 172800000), status: 'success' },
  { id: '4', name: '接口文档.docx', size: 1024 * 512, type: 'application/docx', uploadTime: new Date(Date.now() - 259200000), status: 'success' },
  { id: '5', name: '数据库设计.sql', size: 1024 * 128, type: 'text/sql', uploadTime: new Date(Date.now() - 345600000), status: 'success' },
])

const refreshFileList = () => {
  ElMessage.success('文件列表已刷新')
}

const downloadFile = (file: any) => {
  ElMessage.success(`开始下载: ${file.name}`)
  // 实际项目中这里应该调用下载接口
}

// 预览相关
const previewVisible = ref(false)
const previewUrl = ref('')
const filePreviewVisible = ref(false)
const previewFileUrl = ref('')
const previewFileType = ref('')
const currentFile = ref<any>(null)

const previewFile = (file: any) => {
  currentFile.value = file
  previewFileUrl.value = file.url || ''
  
  if (isImage(file.type)) {
    previewFileType.value = 'image'
  } else if (file.type === 'application/pdf') {
    previewFileType.value = 'pdf'
  } else {
    previewFileType.value = 'other'
  }
  
  filePreviewVisible.value = true
}

const deleteFile = (file: any) => {
  ElMessageBox.confirm(
    `确定删除文件 "${file.name}" 吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    const index = uploadedFiles.findIndex(f => f.id === file.id)
    if (index > -1) {
      uploadedFiles.splice(index, 1)
    }
    ElMessage.success('删除成功')
  })
}

// 工具函数
const isDocument = (type: string) => {
  return type && (
    type.includes('document') || 
    type.includes('pdf') || 
    type.includes('word') || 
    type.includes('excel') ||
    type.includes('text') ||
    type.includes('sql')
  )
}

const isImage = (type: string) => {
  return type && type.startsWith('image/')
}

const isVideo = (type: string) => {
  return type && type.startsWith('video/')
}

const formatFileSize = (size: number) => {
  if (size < 1024) return size + ' B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(2) + ' KB'
  if (size < 1024 * 1024 * 1024) return (size / 1024 / 1024).toFixed(2) + ' MB'
  return (size / 1024 / 1024 / 1024).toFixed(2) + ' GB'
}

const formatDate = (date: Date) => {
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}
</script>

<style scoped lang="scss">
.page-container {
  padding: 20px;
  background-color: var(--bg-secondary);
  min-height: calc(100vh - 120px);
  .content-wrapper {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 20px;

    .upload-card {
      :deep(.el-card__header) {
        padding: 15px 20px;
      }

      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        font-weight: 600;
      }
    }

    .file-list-card {
      grid-column: 1 / -1;

      .file-name-cell {
        display: flex;
        align-items: center;
        gap: 8px;

        .file-icon {
          color: var(--color-primary);
        }

        .file-name {
          color: var(--text-primary);
        }
      }

      .pagination-wrapper {
        display: flex;
        justify-content: flex-end;
        margin-top: 20px;
        padding-top: 20px;
        border-top: 1px solid var(--border-light);
      }
    }
  }
}

// 头像上传样式
.avatar-upload-demo {
  text-align: center;

  .avatar-uploader {
    :deep(.el-upload) {
      border: 1px dashed var(--el-border-color);
      border-radius: 6px;
      cursor: pointer;
      position: relative;
      overflow: hidden;
      transition: var(--el-transition-duration-fast);

      &:hover {
        border-color: var(--el-color-primary);
      }
    }
  }

  .avatar-uploader-icon {
    font-size: 28px;
    color: #8c939d;
    width: 178px;
    height: 178px;
    text-align: center;
    line-height: 178px;
  }

  .avatar {
    width: 178px;
    height: 178px;
    display: block;
    object-fit: cover;
  }

  .upload-hint {
    margin-top: 12px;
    color: var(--text-secondary);
    font-size: 14px;
  }
}

// 分片上传样式
.chunk-upload-demo {
  .upload-chunk {
    .ml-3 {
      margin-left: 12px;
    }
  }

  .chunk-progress {
    margin-top: 20px;
    padding: 20px;
    background: #f5f7fa;
    border-radius: 8px;

    .progress-info {
      display: flex;
      justify-content: space-between;
      margin-bottom: 8px;
      font-size: 14px;
      color: var(--text-secondary);
    }
  }
}

// PDF预览
.pdf-preview {
  iframe {
    border: none;
  }
}

.unsupported-preview {
  padding: 40px 0;
}
</style>
