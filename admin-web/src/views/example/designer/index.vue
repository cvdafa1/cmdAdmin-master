<template>
  <div class="page-container">
    <div class="toolbar-right">
      <el-button @click="clearDesigner">
        <el-icon><Delete /></el-icon>清空
      </el-button>
      <el-button @click="previewForm">
        <el-icon><View /></el-icon>预览
      </el-button>
      <el-button type="primary" @click="saveForm">
        <el-icon><Check /></el-icon>保存表单
      </el-button>
    </div>

    <!-- 设计器区域 -->
    <div class="designer-wrapper">
      <fc-designer ref="designerRef" />
    </div>

    <!-- 预览弹窗 -->
    <el-dialog
      v-model="previewVisible"
      title="表单预览"
      width="800px"
      destroy-on-close
    >
      <form-create
        v-model="previewFormData"
        v-model:api="previewFApi"
        :rule="previewRule"
        :option="previewOptions"
      />
      <template #footer>
        <el-button @click="previewVisible = false">关闭</el-button>
        <el-button type="primary" @click="submitPreviewForm">提交测试</el-button>
      </template>
    </el-dialog>

    <!-- 保存表单弹窗 -->
    <el-dialog
      v-model="saveVisible"
      title="保存表单"
      width="500px"
    >
      <el-form ref="saveFormRef" :model="saveFormData" :rules="saveFormRules" label-width="100px">
        <el-form-item label="表单名称" prop="formName">
          <el-input v-model="saveFormData.formName" placeholder="请输入表单名称" />
        </el-form-item>
        <el-form-item label="表单描述" prop="description">
          <el-input
            v-model="saveFormData.description"
            type="textarea"
            rows="3"
            placeholder="请输入表单描述"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="saveFormData.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="saveVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmSave">确定保存</el-button>
      </template>
    </el-dialog>

    <!-- JSON 预览弹窗 -->
    <el-dialog
      v-model="jsonVisible"
      title="表单配置 JSON"
      width="800px"
    >
      <el-input
        v-model="jsonContent"
        type="textarea"
        rows="20"
        readonly
      />
      <template #footer>
        <el-button @click="jsonVisible = false">关闭</el-button>
        <el-button type="primary" @click="copyJson">复制 JSON</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { EditPen, Delete, View, Check } from '@element-plus/icons-vue'
import FcDesigner from '@form-create/designer'
import FormCreate from '@form-create/element-ui'

// 设计器引用
const designerRef = ref<any>(null)

// 预览相关
const previewVisible = ref(false)
const previewFApi = ref<any>(null)
const previewFormData = ref<Record<string, any>>({})
const previewRule = ref<any[]>([])
const previewOptions = reactive({
  form: {
    labelWidth: '100px',
    labelPosition: 'right'
  },
  submitBtn: false,
  resetBtn: false
})

// 保存表单弹窗
const saveVisible = ref(false)
const saveFormRef = ref()
const saveFormData = reactive({
  formName: '',
  description: '',
  status: 1
})
const saveFormRules = {
  formName: [{ required: true, message: '请输入表单名称', trigger: 'blur' }]
}

// JSON 预览
const jsonVisible = ref(false)
const jsonContent = ref('')

// 清空设计器
const clearDesigner = () => {
  if (designerRef.value) {
    designerRef.value.clear()
    ElMessage.success('已清空设计器')
  }
}

// 预览表单
const previewForm = () => {
  if (!designerRef.value) return
  
  const rule = designerRef.value.getRule()
  if (!rule || rule.length === 0) {
    ElMessage.warning('请先设计表单')
    return
  }
  
  previewRule.value = rule
  previewFormData.value = {}
  previewVisible.value = true
}

// 提交预览表单
const submitPreviewForm = async () => {
  if (!previewFApi.value) return
  
  const valid = await previewFApi.value.validate()
  if (valid) {
    ElMessage.success('表单验证通过')
  } else {
    ElMessage.error('请检查表单填写是否正确')
  }
}

// 保存表单
const saveForm = () => {
  if (!designerRef.value) return
  
  const rule = designerRef.value.getRule()
  if (!rule || rule.length === 0) {
    ElMessage.warning('请先设计表单')
    return
  }
  
  // 重置表单数据
  saveFormData.formName = ''
  saveFormData.description = ''
  saveFormData.status = 1
  
  saveVisible.value = true
}

// 确认保存
const confirmSave = async () => {
  if (!saveFormRef.value) return
  
  await saveFormRef.value.validate((valid: boolean) => {
    if (!valid) return
    
    const rule = designerRef.value.getRule()
    const option = designerRef.value.getOption()
    
    const formConfig = {
      formName: saveFormData.formName,
      description: saveFormData.description,
      status: saveFormData.status,
      formConfig: {
        rule: rule,
        option: option
      }
    }

    // 这里可以调用 API 保存到后端
    // await saveFormApi(formConfig)
    
    ElMessage.success('表单保存成功')
    saveVisible.value = false
    
    // 显示 JSON
    jsonContent.value = JSON.stringify(formConfig, null, 2)
    jsonVisible.value = true
  })
}

// 复制 JSON
const copyJson = () => {
  navigator.clipboard.writeText(jsonContent.value).then(() => {
    ElMessage.success('已复制到剪贴板')
  })
}
</script>

<style scoped lang="scss">
.page-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 60px);
  background-color: #f0f2f5;
  .designer-wrapper {
    flex: 1;
    overflow: hidden;
    
    :deep(.fc-designer) {
      height: 100%;
      
      .fc-designer-header {
        display: none;
      }
    }
  }
}
</style>
