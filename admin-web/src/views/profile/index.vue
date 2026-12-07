<template>
  <div class="profile-container">
    <el-row :gutter="20">
      <!-- 左侧：个人信息卡片 -->
      <el-col :xs="24" :sm="24" :md="8" :lg="6">
        <el-card class="profile-card">
          <div class="profile-header">
            <el-avatar :size="100" :src="userInfo?.avatar" class="profile-avatar" />
            <h3 class="profile-name">{{ userInfo?.nickname || '未设置' }}</h3>
            <p class="profile-role">{{ userInfo?.roles?.join(', ') || '普通用户' }}</p>
          </div>
          
          <div class="profile-info">
            <div class="info-item">
              <el-icon><User /></el-icon>
              <span>用户名：{{ userInfo?.username || '未设置' }}</span>
            </div>
            <div class="info-item">
              <el-icon><Phone /></el-icon>
              <span>手机号：{{ userInfo?.phone || '未设置' }}</span>
            </div>
            <div class="info-item">
              <el-icon><Message /></el-icon>
              <span>邮箱：{{ userInfo?.email || '未设置' }}</span>
            </div>
            <div class="info-item">
              <el-icon><OfficeBuilding /></el-icon>
              <span>部门：{{ deptName }}</span>
            </div>
            <div class="info-item">
              <el-icon><Timer /></el-icon>
              <span>注册时间：{{ formatDate(userInfo?.createTime) }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <!-- 右侧：编辑表单 -->
      <el-col :xs="24" :sm="24" :md="16" :lg="18">
        <el-card class="edit-card">
          <template #header>
            <div class="card-header">
              <span>基本资料</span>
            </div>
          </template>
          
          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            label-width="100px"
            class="profile-form"
          >
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="form.nickname" placeholder="请输入昵称" />
            </el-form-item>
            
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入手机号" />
            </el-form-item>
            
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
            
            <el-form-item label="性别" prop="sex">
              <el-radio-group v-model="form.sex">
                <el-radio value="0">男</el-radio>
                <el-radio value="1">女</el-radio>
                <el-radio value="2">保密</el-radio>
              </el-radio-group>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="handleSave">保存</el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
        
        <!-- 修改密码卡片 -->
        <el-card class="password-card">
          <template #header>
            <div class="card-header">
              <span>修改密码</span>
            </div>
          </template>
          
          <el-form
            ref="passwordFormRef"
            :model="passwordForm"
            :rules="passwordRules"
            label-width="100px"
          >
            <el-form-item label="旧密码" prop="oldPassword">
              <el-input
                v-model="passwordForm.oldPassword"
                type="password"
                placeholder="请输入旧密码"
                show-password
              />
            </el-form-item>
            
            <el-form-item label="新密码" prop="newPassword">
              <el-input
                v-model="passwordForm.newPassword"
                type="password"
                placeholder="请输入新密码"
                show-password
              />
            </el-form-item>
            
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input
                v-model="passwordForm.confirmPassword"
                type="password"
                placeholder="请再次输入新密码"
                show-password
              />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="handleChangePassword">修改密码</el-button>
              <el-button @click="handleResetPassword">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, Phone, Message, OfficeBuilding, Timer } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const formRef = ref()
const passwordFormRef = ref()

// 用户信息
const userInfo = computed(() => authStore.userInfo)
const deptName = computed(() => {
  // 这里可以根据 deptId 查询部门名称
  return '技术部'
})

// 基本资料表单
const form = reactive({
  nickname: userInfo.value?.nickname || '',
  phone: userInfo.value?.phone || '',
  email: userInfo.value?.email || '',
  sex: userInfo.value?.sex || '0'
})

// 表单校验规则
const rules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

// 密码表单
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 密码校验规则
const passwordRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule: any, value: string, callback: Function) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 保存基本资料
const handleSave = async () => {
  await formRef.value.validate((valid: boolean) => {
    if (valid) {
      // TODO: 调用API保存用户信息
      ElMessage.success('保存成功')
    }
  })
}

// 重置表单
const handleReset = () => {
  form.nickname = userInfo.value?.nickname || ''
  form.phone = userInfo.value?.phone || ''
  form.email = userInfo.value?.email || ''
  form.sex = userInfo.value?.sex || '0'
}

// 修改密码
const handleChangePassword = async () => {
  await passwordFormRef.value.validate((valid: boolean) => {
    if (valid) {
      // TODO: 调用API修改密码
      ElMessage.success('密码修改成功')
      handleResetPassword()
    }
  })
}

// 重置密码表单
const handleResetPassword = () => {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
}

// 格式化日期
const formatDate = (date: string | undefined) => {
  if (!date) return '未知'
  return new Date(date).toLocaleDateString('zh-CN')
}
</script>

<style scoped lang="scss">
.profile-container {
  padding: 20px;
}

.profile-card {
  margin-bottom: 20px;
  
  .profile-header {
    text-align: center;
    padding: 20px 0;
    border-bottom: 1px solid #ebeef5;
    margin-bottom: 20px;
    
    .profile-avatar {
      margin-bottom: 15px;
    }
    
    .profile-name {
      font-size: 20px;
      font-weight: 600;
      color: #303133;
      margin: 0 0 8px;
    }
    
    .profile-role {
      font-size: 14px;
      color: #909399;
      margin: 0;
    }
  }
  
  .profile-info {
    .info-item {
      display: flex;
      align-items: center;
      padding: 12px 0;
      border-bottom: 1px solid #f0f2f5;
      
      &:last-child {
        border-bottom: none;
      }
      
      .el-icon {
        font-size: 16px;
        color: #909399;
        margin-right: 10px;
        width: 20px;
      }
      
      span {
        font-size: 14px;
        color: #606266;
      }
    }
  }
}

.edit-card {
  margin-bottom: 20px;
}

.password-card {
  margin-bottom: 20px;
}

.card-header {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.profile-form {
  max-width: 500px;
}
</style>
