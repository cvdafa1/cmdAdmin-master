<template>
  <div class="page-container">
      <div class="toolbar-right">
        <el-button @click="clearContent">
          <el-icon><Delete /></el-icon>清空
        </el-button>
        <el-button @click="setDefaultContent">
          <el-icon><Document /></el-icon>默认内容
        </el-button>
        <el-button type="primary" @click="saveContent">
          <el-icon><Check /></el-icon>保存内容
        </el-button>
      </div>

    <div class="content-wrapper">
      <!-- 左侧编辑器配置 -->
      <div class="config-panel">
        <div class="panel-header">
          <span class="panel-title">编辑器配置</span>
        </div>
        <div class="config-content">
          <el-form label-position="top" size="small">
            <el-form-item label="编辑器模式">
              <el-radio-group v-model="editorMode">
                <el-radio-button value="default">默认</el-radio-button>
                <el-radio-button value="simple">简洁</el-radio-button>
              </el-radio-group>
            </el-form-item>
            
            <el-form-item label="占位提示">
              <el-input v-model="placeholder" placeholder="请输入占位提示" />
            </el-form-item>
            
            <el-form-item label="功能开关">
              <el-checkbox v-model="showToolbar">显示工具栏</el-checkbox>
              <el-checkbox v-model="readOnly">只读模式</el-checkbox>
              <el-checkbox v-model="autoFocus">自动聚焦</el-checkbox>
            </el-form-item>
            
            <el-form-item label="最大长度">
              <el-input-number v-model="maxLength" :min="0" :max="10000" style="width: 100%" />
              <div class="hint">0 表示不限制</div>
            </el-form-item>
          </el-form>

          <el-divider />

          <div class="stats-section">
            <h4>内容统计</h4>
            <el-descriptions :column="1" size="small" border>
              <el-descriptions-item label="字符数">{{ contentLength }}</el-descriptions-item>
              <el-descriptions-item label="纯文本长度">{{ textLength }}</el-descriptions-item>
              <el-descriptions-item label="图片数量">{{ imageCount }}</el-descriptions-item>
              <el-descriptions-item label="链接数量">{{ linkCount }}</el-descriptions-item>
            </el-descriptions>
          </div>
        </div>
      </div>

      <!-- 右侧编辑器区域 -->
      <div class="editor-panel">
        <div class="editor-wrapper">
          <Toolbar
            v-if="showToolbar"
            :editor="editorRef"
            :default-config="toolbarConfig"
            :mode="editorMode"
            class="editor-toolbar"
          />
          <Editor
            v-model="valueHtml"
            :default-config="editorConfig"
            :mode="editorMode"
            class="editor-content"
            @on-created="handleCreated"
            @on-change="handleChange"
            @on-focus="handleFocus"
            @on-blur="handleBlur"
          />
        </div>

        <!-- 预览区域 -->
        <div class="preview-section">
          <div class="preview-header">
            <span class="preview-title">HTML 预览</span>
            <el-button type="primary" link @click="showHtmlDialog = true">
              查看源码
            </el-button>
          </div>
          <div class="preview-content" v-html="valueHtml" />
        </div>
      </div>
    </div>

    <!-- HTML 源码弹窗 -->
    <el-dialog
      v-model="showHtmlDialog"
      title="HTML 源码"
      width="800px"
    >
      <el-input
        v-model="valueHtml"
        type="textarea"
        :rows="15"
        readonly
      />
      <template #footer">
        <el-button @click="showHtmlDialog = false">关闭</el-button>
        <el-button type="primary" @click="copyHtml">复制 HTML</el-button>
      </template>
    </el-dialog>

    <!-- 保存内容弹窗 -->
    <el-dialog
      v-model="showSaveDialog"
      title="保存内容"
      width="600px"
    >
      <el-form label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="saveForm.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="saveForm.category" placeholder="请选择分类" style="width: 100%">
            <el-option label="技术文章" value="tech" />
            <el-option label="产品文档" value="product" />
            <el-option label="公告通知" value="notice" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="摘要">
          <el-input
            v-model="saveForm.summary"
            type="textarea"
            :rows="3"
            placeholder="请输入摘要"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showSaveDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmSave">确定保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, shallowRef, reactive, computed, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { Edit, Delete, Document, Check } from '@element-plus/icons-vue'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import { IDomEditor, IEditorConfig, IToolbarConfig } from '@wangeditor/editor'
import '@wangeditor/editor/dist/css/style.css'

// 编辑器实例，必须用 shallowRef
const editorRef = shallowRef<IDomEditor>()

// 内容 HTML
const valueHtml = ref('<p>Hello <strong>WangEditor</strong>!</p><p>这是一个富文本编辑器示例。</p>')

// 编辑器配置
const editorMode = ref('default')
const placeholder = ref('请输入内容...')
const showToolbar = ref(true)
const readOnly = ref(false)
const autoFocus = ref(true)
const maxLength = ref(0)

// 编辑器配置
const editorConfig: Partial<IEditorConfig> = {
  placeholder: placeholder.value,
  readOnly: readOnly.value,
  autoFocus: autoFocus.value,
  maxLength: maxLength.value || undefined,
  MENU_CONF: {
    // 图片上传配置
    uploadImage: {
      server: '/api/upload/image',
      fieldName: 'file',
      maxFileSize: 5 * 1024 * 1024, // 5MB
      maxNumberOfFiles: 10,
      allowedFileTypes: ['image/*'],
      metaWithUrl: true,
      // 自定义插入图片
      customInsert(res: any, insertFn: Function) {
        // 从响应中获取图片 URL
        const url = res.data?.url || res.url
        const alt = res.data?.alt || ''
        const href = res.data?.href || url
        insertFn(url, alt, href)
      },
      // 上传错误处理
      onError(file: File, err: any, res: any) {
        ElMessage.error(`上传失败: ${err.message || '未知错误'}`)
      },
    },
    // 视频上传配置
    uploadVideo: {
      server: '/api/upload/video',
      fieldName: 'file',
      maxFileSize: 100 * 1024 * 1024, // 100MB
      maxNumberOfFiles: 5,
      allowedFileTypes: ['video/*'],
      metaWithUrl: true,
      onError(file: File, err: any, res: any) {
        ElMessage.error(`上传失败: ${err.message || '未知错误'}`)
      },
    },
  },
}

// 工具栏配置
const toolbarConfig: Partial<IToolbarConfig> = {
  excludeKeys: [],
}

// 弹窗显示状态
const showHtmlDialog = ref(false)
const showSaveDialog = ref(false)

// 保存表单
const saveForm = reactive({
  title: '',
  category: '',
  summary: ''
})

// 内容统计
const contentLength = computed(() => valueHtml.value.length)
const textLength = computed(() => {
  if (!editorRef.value) return 0
  return editorRef.value.getText().length
})
const imageCount = computed(() => {
  if (!editorRef.value) return 0
  const elems = (editorRef.value as any).getElemsByType('image')
  return elems.length
})
const linkCount = computed(() => {
  if (!editorRef.value) return 0
  const elems = (editorRef.value as any).getElemsByType('link')
  return elems.length
})

// 编辑器创建完成
const handleCreated = (editor: IDomEditor) => {
  editorRef.value = editor
}

// 内容变化
const handleChange = (editor: IDomEditor) => {
  // 可以在这里做实时保存或统计
}

// 聚焦事件
const handleFocus = (editor: IDomEditor) => {
  // 编辑器聚焦
}

// 失焦事件
const handleBlur = (editor: IDomEditor) => {
  // 编辑器失焦
}

// 清空内容
const clearContent = () => {
  if (editorRef.value) {
    (editorRef.value as any).clear()
    ElMessage.success('内容已清空')
  }
}

// 设置默认内容
const setDefaultContent = () => {
  const defaultContent = `
    <h2>WangEditor 富文本编辑器</h2>
    <p>WangEditor 是一个<strong>开源 Web 富文本编辑器</strong>，基于 <em>slate.js</em> 构建。</p>
    <p>主要特点：</p>
    <ul>
      <li>轻量、简洁、易扩展</li>
      <li>支持 JS Vue React</li>
      <li>国内开发者开发，中文文档友好</li>
    </ul>
    <p>官网：<a href="https://www.wangeditor.com/" target="_blank">https://www.wangeditor.com/</a></p>
    <p><img src="https://www.wangeditor.com/img/logo.2a3e76e7.png" alt="WangEditor Logo" style="max-width: 200px;"/></p>
  `
  valueHtml.value = defaultContent
  ElMessage.success('已加载默认内容')
}

// 保存内容
const saveContent = () => {
  if (!valueHtml.value || valueHtml.value === '<p><br></p>') {
    ElMessage.warning('内容为空，无法保存')
    return
  }
  saveForm.title = ''
  saveForm.category = ''
  saveForm.summary = editorRef.value?.getText().slice(0, 100) || ''
  showSaveDialog.value = true
}

// 确认保存
const confirmSave = () => {
  if (!saveForm.title) {
    ElMessage.warning('请输入标题')
    return
  }
  
  const saveData = {
    title: saveForm.title,
    category: saveForm.category,
    summary: saveForm.summary,
    content: valueHtml.value,
    textLength: textLength.value,
    createTime: new Date().toISOString()
  }

  ElMessage.success('内容保存成功')
  showSaveDialog.value = false
}

// 复制 HTML
const copyHtml = () => {
  navigator.clipboard.writeText(valueHtml.value).then(() => {
    ElMessage.success('HTML 已复制到剪贴板')
  })
}

// 组件销毁时销毁编辑器
onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor) {
    editor.destroy()
  }
})
</script>

<style scoped lang="scss">
.page-container {
  padding: 20px;
  background-color: #f0f2f5;
  min-height: calc(100vh - 60px);
  .content-wrapper {
    display: flex;
    gap: 20px;
    height: calc(100vh - 180px);

    .config-panel {
      width: 280px;
      background: #fff;
      border-radius: 8px;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
      display: flex;
      flex-direction: column;

      .panel-header {
        padding: 16px 20px;
        border-bottom: 1px solid #ebeef5;

        .panel-title {
          font-size: 16px;
          font-weight: 600;
          color: #303133;
        }
      }

      .config-content {
        flex: 1;
        overflow-y: auto;
        padding: 20px;

        .hint {
          font-size: 12px;
          color: #909399;
          margin-top: 4px;
        }

        .stats-section {
          h4 {
            margin: 0 0 12px 0;
            font-size: 14px;
            color: #606266;
          }
        }
      }
    }

    .editor-panel {
      flex: 1;
      display: flex;
      flex-direction: column;
      gap: 16px;

      .editor-wrapper {
        flex: 2;
        background: #fff;
        border-radius: 8px;
        box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
        overflow: hidden;
        display: flex;
        flex-direction: column;

        .editor-toolbar {
          border-bottom: 1px solid #ebeef5;
        }

        .editor-content {
          flex: 1;
          overflow-y: auto;
        }
      }

      .preview-section {
        flex: 1;
        background: #fff;
        border-radius: 8px;
        box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
        display: flex;
        flex-direction: column;
        overflow: hidden;

        .preview-header {
          padding: 12px 20px;
          border-bottom: 1px solid #ebeef5;
          display: flex;
          justify-content: space-between;
          align-items: center;

          .preview-title {
            font-size: 14px;
            font-weight: 600;
            color: #303133;
          }
        }

        .preview-content {
          flex: 1;
          padding: 20px;
          overflow-y: auto;
          line-height: 1.8;
          color: #303133;

          :deep(img) {
            max-width: 100%;
            height: auto;
          }

          :deep(a) {
            color: #409eff;
            text-decoration: none;

            &:hover {
              text-decoration: underline;
            }
          }

          :deep(ul), :deep(ol) {
            padding-left: 20px;
          }

          :deep(blockquote) {
            border-left: 4px solid #409eff;
            padding-left: 16px;
            margin: 16px 0;
            color: #606266;
          }

          :deep(pre) {
            background: #f5f7fa;
            padding: 16px;
            border-radius: 4px;
            overflow-x: auto;
          }

          :deep(code) {
            background: #f5f7fa;
            padding: 2px 6px;
            border-radius: 3px;
            font-family: 'Courier New', monospace;
          }

          :deep(table) {
            width: 100%;
            border-collapse: collapse;
            margin: 16px 0;

            th, td {
              border: 1px solid #ebeef5;
              padding: 12px;
              text-align: left;
            }

            th {
              background: #f5f7fa;
              font-weight: 600;
            }
          }
        }
      }
    }
  }
}

// 编辑器样式覆盖
:deep(.w-e-text-container) {
  background: #fff;
}

:deep(.w-e-toolbar) {
  background: #f5f7fa;
}
</style>
