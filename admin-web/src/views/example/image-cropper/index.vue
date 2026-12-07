<template>
  <div class="page-container">
    <div class="content-wrapper">
      <!-- 页面标题 -->
      <div class="page-header">
        <div class="title-area">
          <el-icon :size="22" class="title-icon"><Crop /></el-icon>
          <div class="title-text">
            <span class="main-title">图片裁剪与预览</span>
            <span class="sub-title">支持图片裁剪、压缩、预览和上传</span>
          </div>
        </div>
      </div>

      <el-row :gutter="20">
        <!-- 左侧：上传和裁剪区域 -->
        <el-col :span="16">
          <el-card class="cropper-card">
            <template #header>
              <div class="card-header">
                <span>图片裁剪</span>
                <div class="header-actions">
                  <el-upload
                    class="upload-btn"
                    accept="image/*"
                    :show-file-list="false"
                    :before-upload="beforeUpload"
                  >
                    <el-button type="primary">
                      <el-icon><Upload /></el-icon>选择图片
                    </el-button>
                  </el-upload>
                  <el-button v-if="imageUrl" @click="resetCropper">
                    <el-icon><RefreshRight /></el-icon>重置
                  </el-button>
                </div>
              </div>
            </template>

            <div class="cropper-wrapper">
              <div v-if="!imageUrl" class="upload-placeholder">
                <el-icon class="upload-icon"><Picture /></el-icon>
                <p>点击"选择图片"按钮上传图片</p>
                <p class="upload-tip">支持 JPG、PNG、GIF 格式，最大 10MB</p>
              </div>
              <div v-else class="cropper-container">
                <vue-cropper
                  ref="cropperRef"
                  :img="imageUrl"
                  :output-size="1"
                  :output-type="outputType"
                  :info="true"
                  :full="true"
                  :can-move="true"
                  :can-move-box="true"
                  :fixed-box="fixedBox"
                  :original="true"
                  :auto-crop="true"
                  :auto-crop-width="cropWidth"
                  :auto-crop-height="cropHeight"
                  :center-box="true"
                  :high="true"
                  :mode="mode"
                  @real-time="realTimePreview"
                />
              </div>
            </div>

            <!-- 裁剪控制工具栏 -->
            <div v-if="imageUrl" class="cropper-toolbar">
              <el-button-group>
                <el-button @click="rotateLeft">
                  <el-icon><RefreshLeft /></el-icon>左转
                </el-button>
                <el-button @click="rotateRight">
                  <el-icon><RefreshRight /></el-icon>右转
                </el-button>
                <el-button @click="scaleX">
                  <el-icon><Sort /></el-icon>水平翻转
                </el-button>
                <el-button @click="scaleY">
                  <el-icon><Sort style="transform: rotate(90deg)" /></el-icon>垂直翻转
                </el-button>
              </el-button-group>

              <el-button-group>
                <el-button @click="zoomIn">
                  <el-icon><ZoomIn /></el-icon>放大
                </el-button>
                <el-button @click="zoomOut">
                  <el-icon><ZoomOut /></el-icon>缩小
                </el-button>
              </el-button-group>

              <el-button type="primary" @click="getCropData">
                <el-icon><Check /></el-icon>确认裁剪
              </el-button>
            </div>
          </el-card>
        </el-col>

        <!-- 右侧：预览和设置 -->
        <el-col :span="8">
          <!-- 裁剪设置 -->
          <el-card class="settings-card">
            <template #header>
              <span>裁剪设置</span>
            </template>

            <el-form label-width="100px" size="small">
              <el-form-item label="裁剪模式">
                <el-radio-group v-model="mode">
                  <el-radio-button value="contain">适应</el-radio-button>
                  <el-radio-button value="cover">填充</el-radio-button>
                </el-radio-group>
              </el-form-item>

              <el-form-item label="固定比例">
                <el-switch v-model="fixedBox" />
              </el-form-item>

              <el-form-item label="裁剪宽度">
                <el-input-number v-model="cropWidth" :min="50" :max="2000" />
              </el-form-item>

              <el-form-item label="裁剪高度">
                <el-input-number v-model="cropHeight" :min="50" :max="2000" />
              </el-form-item>

              <el-form-item label="输出格式">
                <el-select v-model="outputType">
                  <el-option label="PNG" value="png" />
                  <el-option label="JPEG" value="jpeg" />
                  <el-option label="WEBP" value="webp" />
                </el-select>
              </el-form-item>

              <el-form-item label="压缩质量">
                <el-slider v-model="quality" :min="0.1" :max="1" :step="0.1" />
                <span class="quality-value">{{ Math.round(quality * 100) }}%</span>
              </el-form-item>
            </el-form>
          </el-card>

          <!-- 实时预览 -->
          <el-card v-if="previews.url" class="preview-card">
            <template #header>
              <span>裁剪预览</span>
            </template>
            <div class="preview-container">
              <img :src="previews.url" alt="预览" />
            </div>
            <div class="preview-info">
              <p>宽度: {{ previews.w }}px</p>
              <p>高度: {{ previews.h }}px</p>
            </div>
          </el-card>

          <!-- 裁剪结果 -->
          <el-card v-if="cropResult" class="result-card">
            <template #header>
              <span>裁剪结果</span>
            </template>
            <div class="result-preview">
              <img :src="cropResult" alt="裁剪结果" />
            </div>
            <div class="result-actions">
              <el-button type="primary" @click="downloadImage">
                <el-icon><Download /></el-icon>下载
              </el-button>
              <el-button @click="copyImage">
                <el-icon><DocumentCopy /></el-icon>复制
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { Crop, Upload, Picture, RefreshLeft, RefreshRight, Sort, ZoomIn, ZoomOut, Check, Download, DocumentCopy } from '@element-plus/icons-vue'
import 'vue-cropper/dist/index.css'
import { VueCropper } from 'vue-cropper'

const cropperRef = ref<InstanceType<typeof VueCropper>>()
const imageUrl = ref('')
const cropResult = ref('')
const outputType = ref('png')
const fixedBox = ref(false)
const cropWidth = ref(300)
const cropHeight = ref(200)
const mode = ref('contain')
const quality = ref(0.8)

const previews = reactive({
  url: '',
  w: 0,
  h: 0
})

// 上传前处理
const beforeUpload = (file: File) => {
  const isImage = file.type.startsWith('image/')
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isImage) {
    ElMessage.error('请上传图片文件！')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过 10MB！')
    return false
  }

  // 读取文件并显示
  const reader = new FileReader()
  reader.onload = (e) => {
    imageUrl.value = e.target?.result as string
    cropResult.value = ''
  }
  reader.readAsDataURL(file)

  return false // 阻止自动上传
}

// 实时预览
const realTimePreview = (data: any) => {
  previews.url = data.url
  previews.w = data.w
  previews.h = data.h
}

// 裁剪操作
const rotateLeft = () => {
  cropperRef.value?.rotateLeft()
}

const rotateRight = () => {
  cropperRef.value?.rotateRight()
}

let scaleXValue = 1
const scaleX = () => {
  scaleXValue = -scaleXValue
  cropperRef.value?.scaleX(scaleXValue)
}

let scaleYValue = 1
const scaleY = () => {
  scaleYValue = -scaleYValue
  cropperRef.value?.scaleY(scaleYValue)
}

const zoomIn = () => {
  cropperRef.value?.changeScale(10)
}

const zoomOut = () => {
  cropperRef.value?.changeScale(-10)
}

// 获取裁剪数据
const getCropData = () => {
  cropperRef.value?.getCropData((data: string) => {
    cropResult.value = data
    ElMessage.success('裁剪成功！')
  })
}

// 重置裁剪器
const resetCropper = () => {
  imageUrl.value = ''
  cropResult.value = ''
  previews.url = ''
  scaleXValue = 1
  scaleYValue = 1
}

// 下载图片
const downloadImage = () => {
  const link = document.createElement('a')
  link.download = `cropped-image.${outputType.value}`
  link.href = cropResult.value
  link.click()
  ElMessage.success('下载成功！')
}

// 复制图片
const copyImage = async () => {
  try {
    const response = await fetch(cropResult.value)
    const blob = await response.blob()
    await navigator.clipboard.write([
      new ClipboardItem({ [blob.type]: blob })
    ])
    ElMessage.success('图片已复制到剪贴板！')
  } catch (err) {
    ElMessage.error('复制失败，请使用下载功能')
  }
}
</script>

<style scoped lang="scss">
.page-container {
  padding: 20px;
  background-color: var(--bg-secondary);
  min-height: calc(100vh - 120px);
}

.page-header {
  margin-bottom: 20px;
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

.cropper-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .header-actions {
    display: flex;
    gap: 10px;
  }
}

.cropper-wrapper {
  height: 500px;
  background: var(--bg-secondary);
  border-radius: var(--radius-md);
  overflow: hidden;
}

.upload-placeholder {
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: var(--text-tertiary);

  .upload-icon {
    font-size: 64px;
    margin-bottom: 16px;
  }

  p {
    margin: 8px 0;
    font-size: 14px;
  }

  .upload-tip {
    font-size: 12px;
    color: var(--text-tertiary);
  }
}

.cropper-container {
  height: 100%;
}

.cropper-toolbar {
  display: flex;
  justify-content: center;
  gap: 20px;
  padding: 16px;
  background: var(--bg-secondary);
  border-top: 1px solid var(--border-light);
}

.settings-card,
.preview-card,
.result-card {
  margin-bottom: 20px;
}

.preview-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 150px;
  background: var(--bg-secondary);
  border-radius: var(--radius-md);
  overflow: hidden;

  img {
    max-width: 100%;
    max-height: 200px;
    object-fit: contain;
  }
}

.preview-info {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--border-light);

  p {
    margin: 4px 0;
    font-size: 13px;
    color: var(--text-secondary);
  }
}

.quality-value {
  margin-left: 8px;
  color: var(--color-primary);
  font-weight: 500;
}

.result-preview {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 150px;
  background: var(--bg-secondary);
  border-radius: var(--radius-md);
  overflow: hidden;
  margin-bottom: 16px;

  img {
    max-width: 100%;
    max-height: 200px;
    object-fit: contain;
  }
}

.result-actions {
  display: flex;
  justify-content: center;
  gap: 12px;
}

:deep(.vue-cropper) {
  background-image: linear-gradient(45deg, var(--bg-tertiary) 25%, transparent 25%),
    linear-gradient(-45deg, var(--bg-tertiary) 25%, transparent 25%),
    linear-gradient(45deg, transparent 75%, var(--bg-tertiary) 75%),
    linear-gradient(-45deg, transparent 75%, var(--bg-tertiary) 75%);
  background-size: 20px 20px;
  background-position: 0 0, 0 10px, 10px -10px, -10px 0px;
}
</style>
