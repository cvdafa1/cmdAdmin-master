<template>
  <div class="page-container">
    <div class="content-wrapper">
      <!-- 左侧表单列表 -->
      <div class="form-panel">
        <div class="panel-header">
          <span class="panel-title">表单列表</span>
          <el-tooltip content="刷新">
            <el-icon class="action-icon" @click="loadFormList"><Refresh /></el-icon>
          </el-tooltip>
        </div>
        <div class="list-content">
          <el-empty v-if="!formList.length" description="暂无表单" />
          <div
            v-for="item in formList"
            :key="item.id"
            class="form-item"
            :class="{ active: currentForm?.id === item.id }"
            @click="selectForm(item)"
          >
            <div class="form-item-header">
              <el-icon><Document /></el-icon>
              <span class="form-name">{{ item.formName }}</span>
            </div>
            <div class="form-item-desc">{{ item.description || '暂无描述' }}</div>
            <div class="form-item-meta">
              <el-tag size="small" :type="item.status === 1 ? 'success' : 'info'">
                {{ item.status === 1 ? '启用' : '禁用' }}
              </el-tag>
              <span class="create-time">{{ formatDate(item.createTime) }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧表单渲染区域 -->
      <div class="render-panel">
        <div v-if="!currentForm" class="empty-state">
          <el-empty description="请从左侧选择一个表单" />
        </div>
        <template v-else>
          <div class="render-header">
            <div class="header-left">
              <h3>{{ currentForm.formName }}</h3>
              <p>{{ currentForm.description }}</p>
            </div>
            <div class="header-right">
              <el-button @click="resetForm">
                <el-icon><Refresh /></el-icon>重置
              </el-button>
              <el-button type="primary" @click="submitForm">
                <el-icon><Check /></el-icon>提交
              </el-button>
            </div>
          </div>
          <div class="render-content">
            <form-create
              v-model="formData"
              v-model:api="fApi"
              :rule="formRules"
              :option="formOptions"
            />
          </div>
        </template>
      </div>
    </div>

    <!-- 表单数据预览弹窗 -->
    <el-dialog
      v-model="previewVisible"
      title="表单数据"
      width="600px"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item
          v-for="(value, key) in formData"
          :key="key"
          :label="key"
        >
          {{ value }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Document, Refresh, Check } from '@element-plus/icons-vue'
import FormCreate from '@form-create/element-ui'

// 表单列表数据
const formList = ref<any[]>([])
const currentForm = ref<any>(null)

// form-create 相关
const fApi = ref<any>(null)
const formData = ref<Record<string, any>>({})
const formRules = ref<any[]>([])
const formOptions = reactive({
  form: {
    labelWidth: '100px',
    labelPosition: 'right'
  },
  submitBtn: false,
  resetBtn: false
})

// 预览弹窗
const previewVisible = ref(false)

// 加载表单列表
const loadFormList = async () => {
  // 模拟数据，实际应从后端获取
  formList.value = [
    {
      id: '1',
      formName: '用户信息表单',
      description: '收集用户基本信息',
      status: 1,
      createTime: new Date().toISOString(),
      formConfig: {
        rule: [
          {
            type: 'input',
            field: 'username',
            title: '用户名',
            value: '',
            props: {
              placeholder: '请输入用户名'
            },
            validate: [{ required: true, message: '请输入用户名', trigger: 'blur' }]
          },
          {
            type: 'input',
            field: 'email',
            title: '邮箱',
            value: '',
            props: {
              placeholder: '请输入邮箱'
            },
            validate: [
              { required: true, message: '请输入邮箱', trigger: 'blur' },
              { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
            ]
          },
          {
            type: 'select',
            field: 'gender',
            title: '性别',
            value: '',
            options: [
              { label: '男', value: 'male' },
              { label: '女', value: 'female' },
              { label: '保密', value: 'secret' }
            ],
            props: {
              placeholder: '请选择性别'
            }
          },
          {
            type: 'radio',
            field: 'status',
            title: '状态',
            value: 'active',
            options: [
              { label: '启用', value: 'active' },
              { label: '禁用', value: 'disabled' }
            ]
          },
          {
            type: 'datePicker',
            field: 'birthday',
            title: '出生日期',
            value: '',
            props: {
              placeholder: '请选择出生日期',
              type: 'date',
              valueFormat: 'YYYY-MM-DD'
            }
          },
          {
            type: 'input',
            field: 'remark',
            title: '备注',
            value: '',
            props: {
              type: 'textarea',
              rows: 3,
              placeholder: '请输入备注信息'
            }
          }
        ]
      }
    },
    {
      id: '2',
      formName: '产品订单表单',
      description: '产品订购信息收集',
      status: 1,
      createTime: new Date().toISOString(),
      formConfig: {
        rule: [
          {
            type: 'input',
            field: 'productName',
            title: '产品名称',
            value: '',
            props: {
              placeholder: '请输入产品名称'
            },
            validate: [{ required: true, message: '请输入产品名称', trigger: 'blur' }]
          },
          {
            type: 'inputNumber',
            field: 'quantity',
            title: '数量',
            value: 1,
            props: {
              min: 1,
              max: 100
            }
          },
          {
            type: 'checkbox',
            field: 'features',
            title: '附加功能',
            value: [],
            options: [
              { label: '延保服务', value: 'warranty' },
              { label: '上门安装', value: 'install' },
              { label: '优先配送', value: 'express' }
            ]
          },
          {
            type: 'switch',
            field: 'isUrgent',
            title: '加急处理',
            value: false,
            props: {
              activeText: '是',
              inactiveText: '否'
            }
          },
          {
            type: 'rate',
            field: 'priority',
            title: '优先级',
            value: 3,
            props: {
              max: 5
            }
          },
          {
            type: 'slider',
            field: 'budget',
            title: '预算范围',
            value: 50,
            props: {
              min: 0,
              max: 100,
              step: 10,
              showStops: true
            }
          }
        ]
      }
    },
    {
      id: '3',
      formName: '调查问卷表单',
      description: '用户满意度调查',
      status: 1,
      createTime: new Date().toISOString(),
      formConfig: {
        rule: [
          {
            type: 'input',
            field: 'name',
            title: '姓名',
            value: '',
            props: {
              placeholder: '请输入您的姓名'
            },
            validate: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
          },
          {
            type: 'select',
            field: 'ageGroup',
            title: '年龄段',
            value: '',
            options: [
              { label: '18岁以下', value: 'under18' },
              { label: '18-25岁', value: '18-25' },
              { label: '26-35岁', value: '26-35' },
              { label: '36-50岁', value: '36-50' },
              { label: '50岁以上', value: 'over50' }
            ],
            props: {
              placeholder: '请选择年龄段'
            }
          },
          {
            type: 'radio',
            field: 'satisfaction',
            title: '满意度',
            value: '',
            options: [
              { label: '非常满意', value: '5' },
              { label: '满意', value: '4' },
              { label: '一般', value: '3' },
              { label: '不满意', value: '2' },
              { label: '非常不满意', value: '1' }
            ]
          },
          {
            type: 'checkbox',
            field: 'interests',
            title: '感兴趣的领域',
            value: [],
            options: [
              { label: '科技', value: 'tech' },
              { label: '体育', value: 'sports' },
              { label: '娱乐', value: 'entertainment' },
              { label: '教育', value: 'education' },
              { label: '健康', value: 'health' }
            ]
          },
          {
            type: 'colorPicker',
            field: 'favoriteColor',
            title: '喜欢的颜色',
            value: '#409EFF'
          },
          {
            type: 'input',
            field: 'suggestions',
            title: '建议',
            value: '',
            props: {
              type: 'textarea',
              rows: 4,
              placeholder: '请输入您的宝贵建议'
            }
          }
        ]
      }
    }
  ]
}

// 选择表单
const selectForm = (form: any) => {
  currentForm.value = form
  if (form.formConfig?.rule) {
    formRules.value = form.formConfig.rule
    // 初始化表单数据
    const initialData: Record<string, any> = {}
    form.formConfig.rule.forEach((item: any) => {
      initialData[item.field] = item.value
    })
    formData.value = initialData
  }
}

// 重置表单
const resetForm = () => {
  if (fApi.value) {
    fApi.value.resetFields()
  }
}

// 提交表单
const submitForm = async () => {
  if (!fApi.value) return
  
  const valid = await fApi.value.validate()
  if (valid) {
    previewVisible.value = true
    ElMessage.success('表单验证通过')
  } else {
    ElMessage.error('请检查表单填写是否正确')
  }
}

// 格式化日期
const formatDate = (date: string | Date) => {
  if (!date) return '-'
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

onMounted(() => {
  loadFormList()
})
</script>

<style scoped lang="scss">
.page-container {
  padding: 20px;
  background-color: #f0f2f5;
  min-height: calc(100vh - 60px);

  .toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    padding: 20px;
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);

    .toolbar-left {
      display: flex;
      align-items: baseline;
      gap: 12px;

      .page-title {
        margin: 0;
        font-size: 24px;
        font-weight: 600;
        color: #303133;
        display: flex;
        align-items: center;
        gap: 8px;
      }

      .page-subtitle {
        color: #909399;
        font-size: 14px;
      }
    }
  }

  .content-wrapper {
    display: flex;
    gap: 20px;
    height: calc(100vh - 180px);

    .form-panel {
      width: 320px;
      background: #fff;
      border-radius: 8px;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
      display: flex;
      flex-direction: column;

      .panel-header {
        padding: 16px 20px;
        border-bottom: 1px solid #ebeef5;
        display: flex;
        justify-content: space-between;
        align-items: center;

        .panel-title {
          font-size: 16px;
          font-weight: 600;
          color: #303133;
        }

        .action-icon {
          font-size: 16px;
          cursor: pointer;
          color: #606266;

          &:hover {
            color: #409eff;
          }
        }
      }

      .list-content {
        flex: 1;
        overflow-y: auto;
        padding: 12px;

        .form-item {
          padding: 16px;
          border: 1px solid #ebeef5;
          border-radius: 8px;
          margin-bottom: 12px;
          cursor: pointer;
          transition: all 0.3s;

          &:hover {
            border-color: #409eff;
            box-shadow: 0 2px 12px rgba(64, 158, 255, 0.1);
          }

          &.active {
            border-color: #409eff;
            background-color: #ecf5ff;
          }

          .form-item-header {
            display: flex;
            align-items: center;
            gap: 8px;
            margin-bottom: 8px;

            .el-icon {
              color: #409eff;
            }

            .form-name {
              font-size: 15px;
              font-weight: 600;
              color: #303133;
            }
          }

          .form-item-desc {
            font-size: 13px;
            color: #909399;
            margin-bottom: 12px;
            line-height: 1.5;
          }

          .form-item-meta {
            display: flex;
            justify-content: space-between;
            align-items: center;

            .create-time {
              font-size: 12px;
              color: #c0c4cc;
            }
          }
        }
      }
    }

    .render-panel {
      flex: 1;
      background: #fff;
      border-radius: 8px;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
      display: flex;
      flex-direction: column;

      .empty-state {
        flex: 1;
        display: flex;
        align-items: center;
        justify-content: center;
      }

      .render-header {
        padding: 20px;
        border-bottom: 1px solid #ebeef5;
        display: flex;
        justify-content: space-between;
        align-items: flex-start;

        .header-left {
          h3 {
            margin: 0 0 8px 0;
            font-size: 18px;
            color: #303133;
          }

          p {
            margin: 0;
            font-size: 14px;
            color: #909399;
          }
        }

        .header-right {
          display: flex;
          gap: 10px;
        }
      }

      .render-content {
        flex: 1;
        padding: 30px;
        overflow-y: auto;
      }
    }
  }
}
</style>
