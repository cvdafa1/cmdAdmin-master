<template>
  <div class="page-container">
    <div class="section-header">
      <div class="header-main">
        <div class="title-area">
          <el-icon :size="22" class="title-icon"><List /></el-icon>
          <div class="title-text">
            <span class="main-title">分步表单</span>
            <span class="sub-title">将复杂表单拆分为多个步骤，提升用户体验</span>
          </div>
        </div>
      </div>
    </div>

    <div class="content-wrapper">
      <el-card class="wizard-card">
        <el-steps :active="currentStep" finish-status="success" simple>
          <el-step title="基本信息" />
          <el-step title="详细信息" />
          <el-step title="上传资料" />
          <el-step title="确认提交" />
        </el-steps>

        <div class="step-content">
          <!-- 步骤1：基本信息 -->
          <div v-show="currentStep === 0" class="step-panel">
            <el-form ref="step1FormRef" :model="formData.basic" :rules="step1Rules" label-width="100px">
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="项目名称" prop="projectName">
                    <el-input v-model="formData.basic.projectName" placeholder="请输入项目名称" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="项目类型" prop="projectType">
                    <el-select v-model="formData.basic.projectType" placeholder="请选择项目类型" style="width: 100%">
                      <el-option label="软件开发" value="software" />
                      <el-option label="硬件开发" value="hardware" />
                      <el-option label="产品设计" value="design" />
                      <el-option label="市场调研" value="research" />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="负责人" prop="manager">
                    <el-input v-model="formData.basic.manager" placeholder="请输入负责人姓名" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="联系电话" prop="phone">
                    <el-input v-model="formData.basic.phone" placeholder="请输入联系电话" />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="开始日期" prop="startDate">
                    <el-date-picker v-model="formData.basic.startDate" type="date" placeholder="选择开始日期" style="width: 100%" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="预计结束" prop="endDate">
                    <el-date-picker v-model="formData.basic.endDate" type="date" placeholder="选择预计结束日期" style="width: 100%" />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-form-item label="项目预算" prop="budget">
                <el-input-number v-model="formData.basic.budget" :min="0" :step="10000" style="width: 200px" />
                <span class="unit">元</span>
              </el-form-item>
            </el-form>
          </div>

          <!-- 步骤2：详细信息 -->
          <div v-show="currentStep === 1" class="step-panel">
            <el-form ref="step2FormRef" :model="formData.detail" :rules="step2Rules" label-width="100px">
              <el-form-item label="项目描述" prop="description">
                <el-input v-model="formData.detail.description" type="textarea" :rows="4" placeholder="请输入项目详细描述" />
              </el-form-item>
              <el-form-item label="项目目标" prop="goals">
                <el-input v-model="formData.detail.goals" type="textarea" :rows="3" placeholder="请输入项目目标" />
              </el-form-item>
              <el-form-item label="参与人员" prop="members">
                <el-select v-model="formData.detail.members" multiple placeholder="请选择参与人员" style="width: 100%">
                  <el-option v-for="user in userList" :key="user.id" :label="user.name" :value="user.id" />
                </el-select>
              </el-form-item>
              <el-form-item label="优先级" prop="priority">
                <el-radio-group v-model="formData.detail.priority">
                  <el-radio value="high">高</el-radio>
                  <el-radio value="medium">中</el-radio>
                  <el-radio value="low">低</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="标签" prop="tags">
                <el-checkbox-group v-model="formData.detail.tags">
                  <el-checkbox value="urgent">紧急</el-checkbox>
                  <el-checkbox value="important">重要</el-checkbox>
                  <el-checkbox value="longterm">长期</el-checkbox>
                  <el-checkbox value="cooperation">需协作</el-checkbox>
                </el-checkbox-group>
              </el-form-item>
            </el-form>
          </div>

          <!-- 步骤3：上传资料 -->
          <div v-show="currentStep === 2" class="step-panel">
            <el-form label-width="100px">
              <el-form-item label="项目文档">
                <el-upload drag action="#" :auto-upload="false" multiple>
                  <el-icon class="el-icon--upload" :size="50"><UploadFilled /></el-icon>
                  <div class="el-upload__text">拖拽文件到此处或<em>点击上传</em></div>
                </el-upload>
              </el-form-item>
              <el-form-item label="相关图片">
                <el-upload list-type="picture-card" action="#" :auto-upload="false">
                  <el-icon><Plus /></el-icon>
                </el-upload>
              </el-form-item>
              <el-form-item label="备注">
                <el-input v-model="formData.files.remark" type="textarea" :rows="3" placeholder="请输入备注信息" />
              </el-form-item>
            </el-form>
          </div>

          <!-- 步骤4：确认提交 -->
          <div v-show="currentStep === 3" class="step-panel">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="项目名称">{{ formData.basic.projectName }}</el-descriptions-item>
              <el-descriptions-item label="项目类型">{{ formData.basic.projectType }}</el-descriptions-item>
              <el-descriptions-item label="负责人">{{ formData.basic.manager }}</el-descriptions-item>
              <el-descriptions-item label="联系电话">{{ formData.basic.phone }}</el-descriptions-item>
              <el-descriptions-item label="开始日期">{{ formatDate(formData.basic.startDate) }}</el-descriptions-item>
              <el-descriptions-item label="预计结束">{{ formatDate(formData.basic.endDate) }}</el-descriptions-item>
              <el-descriptions-item label="项目预算">¥{{ formData.basic.budget?.toLocaleString() }}</el-descriptions-item>
              <el-descriptions-item label="优先级">{{ formData.detail.priority }}</el-descriptions-item>
              <el-descriptions-item label="项目描述" :span="2">{{ formData.detail.description }}</el-descriptions-item>
              <el-descriptions-item label="项目目标" :span="2">{{ formData.detail.goals }}</el-descriptions-item>
            </el-descriptions>
          </div>
        </div>

        <div class="step-actions">
          <el-button v-if="currentStep > 0" @click="prevStep">上一步</el-button>
          <el-button v-if="currentStep < 3" type="primary" @click="nextStep">下一步</el-button>
          <el-button v-if="currentStep === 3" type="success" @click="submitForm">提交</el-button>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { List, UploadFilled, Plus } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'

const currentStep = ref(0)
const step1FormRef = ref<FormInstance>()
const step2FormRef = ref<FormInstance>()

const formData = reactive({
  basic: {
    projectName: '',
    projectType: '',
    manager: '',
    phone: '',
    startDate: '',
    endDate: '',
    budget: 0
  },
  detail: {
    description: '',
    goals: '',
    members: [],
    priority: 'medium',
    tags: []
  },
  files: {
    remark: ''
  }
})

const step1Rules: FormRules = {
  projectName: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
  projectType: [{ required: true, message: '请选择项目类型', trigger: 'change' }],
  manager: [{ required: true, message: '请输入负责人', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }]
}

const step2Rules: FormRules = {
  description: [{ required: true, message: '请输入项目描述', trigger: 'blur' }],
  goals: [{ required: true, message: '请输入项目目标', trigger: 'blur' }]
}

const userList = [
  { id: 1, name: '张三' },
  { id: 2, name: '李四' },
  { id: 3, name: '王五' },
  { id: 4, name: '赵六' }
]

const nextStep = async () => {
  if (currentStep.value === 0) {
    await step1FormRef.value?.validate((valid) => {
      if (valid) currentStep.value++
    })
  } else if (currentStep.value === 1) {
    await step2FormRef.value?.validate((valid) => {
      if (valid) currentStep.value++
    })
  } else {
    currentStep.value++
  }
}

const prevStep = () => {
  currentStep.value--
}

const submitForm = () => {
  ElMessage.success('表单提交成功')
}

const formatDate = (date: any) => {
  if (!date) return '-'
  return new Date(date).toLocaleDateString('zh-CN')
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
    .wizard-card {
      .step-content {
        padding: 40px 20px;
        min-height: 400px;

        .step-panel {
          max-width: 800px;
          margin: 0 auto;

          .unit {
            margin-left: 10px;
            color: #909399;
          }
        }
      }

      .step-actions {
        display: flex;
        justify-content: center;
        gap: 20px;
        padding: 20px;
        border-top: 1px solid #ebeef5;
      }
    }
  }
}
</style>
