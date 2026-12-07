<template>
  <div class="settings-container">
    <el-row :gutter="20">
      <!-- 左侧：设置菜单 -->
      <el-col :xs="24" :sm="24" :md="6" :lg="5">
        <el-card class="settings-menu">
          <div
            v-for="item in menuList"
            :key="item.key"
            class="menu-item"
            :class="{ active: activeMenu === item.key }"
            @click="activeMenu = item.key"
          >
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.label }}</span>
          </div>
        </el-card>
      </el-col>
      
      <!-- 右侧：设置内容 -->
      <el-col :xs="24" :sm="24" :md="18" :lg="19">
        <!-- 基本设置 -->
        <el-card v-if="activeMenu === 'basic'" class="settings-content">
          <template #header>
            <div class="card-header">
              <span>基本设置</span>
            </div>
          </template>
          
          <el-form :model="basicForm" label-width="120px">
            <el-form-item label="系统名称">
              <el-input v-model="basicForm.systemName" placeholder="请输入系统名称" />
            </el-form-item>
            
            <el-form-item label="系统Logo">
              <el-upload
                class="avatar-uploader"
                action="#"
                :auto-upload="false"
                :show-file-list="false"
                :on-change="handleLogoChange"
              >
                <img v-if="basicForm.logo" :src="basicForm.logo" class="avatar" />
                <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
              </el-upload>
            </el-form-item>
            
            <el-form-item label="系统描述">
              <el-input
                v-model="basicForm.description"
                type="textarea"
                :rows="3"
                placeholder="请输入系统描述"
              />
            </el-form-item>
            
            <el-form-item label="版权信息">
              <el-input v-model="basicForm.copyright" placeholder="请输入版权信息" />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="saveBasic">保存</el-button>
              <el-button @click="resetBasic">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
        
        <!-- 安全设置 -->
        <el-card v-if="activeMenu === 'security'" class="settings-content">
          <template #header>
            <div class="card-header">
              <span>安全设置</span>
            </div>
          </template>
          
          <el-form :model="securityForm" label-width="180px">
            <el-form-item label="登录失败最大次数">
              <el-input-number v-model="securityForm.maxLoginFail" :min="3" :max="10" />
              <span class="form-tip">超过此次数将锁定账户</span>
            </el-form-item>
            
            <el-form-item label="账户锁定时间（分钟）">
              <el-input-number v-model="securityForm.lockTime" :min="5" :max="60" />
            </el-form-item>
            
            <el-form-item label="密码有效期（天）">
              <el-input-number v-model="securityForm.passwordExpire" :min="0" :max="365" />
              <span class="form-tip">0表示永不过期</span>
            </el-form-item>
            
            <el-form-item label="密码最小长度">
              <el-input-number v-model="securityForm.passwordMinLength" :min="6" :max="20" />
            </el-form-item>
            
            <el-form-item label="必须包含大小写字母">
              <el-switch v-model="securityForm.requireUpperCase" />
            </el-form-item>
            
            <el-form-item label="必须包含数字">
              <el-switch v-model="securityForm.requireNumber" />
            </el-form-item>
            
            <el-form-item label="必须包含特殊字符">
              <el-switch v-model="securityForm.requireSpecialChar" />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="saveSecurity">保存</el-button>
              <el-button @click="resetSecurity">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
        
        <!-- 邮件设置 -->
        <el-card v-if="activeMenu === 'email'" class="settings-content">
          <template #header>
            <div class="card-header">
              <span>邮件设置</span>
            </div>
          </template>
          
          <el-form :model="emailForm" label-width="120px">
            <el-form-item label="SMTP服务器">
              <el-input v-model="emailForm.smtpServer" placeholder="如：smtp.qq.com" />
            </el-form-item>
            
            <el-form-item label="SMTP端口">
              <el-input-number v-model="emailForm.smtpPort" :min="1" :max="65535" />
            </el-form-item>
            
            <el-form-item label="发件人邮箱">
              <el-input v-model="emailForm.fromEmail" placeholder="请输入发件人邮箱" />
            </el-form-item>
            
            <el-form-item label="邮箱密码">
              <el-input
                v-model="emailForm.emailPassword"
                type="password"
                placeholder="请输入邮箱密码或授权码"
                show-password
              />
            </el-form-item>
            
            <el-form-item label="启用SSL">
              <el-switch v-model="emailForm.enableSsl" />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="saveEmail">保存</el-button>
              <el-button @click="testEmail">发送测试邮件</el-button>
            </el-form-item>
          </el-form>
        </el-card>
        
        <!-- 通知设置 -->
        <el-card v-if="activeMenu === 'notification'" class="settings-content">
          <template #header>
            <div class="card-header">
              <span>通知设置</span>
            </div>
          </template>
          
          <el-form label-width="200px">
            <el-form-item label="登录提醒">
              <el-switch v-model="notificationForm.loginNotify" />
              <span class="form-tip">用户登录时发送通知</span>
            </el-form-item>
            
            <el-form-item label="密码修改提醒">
              <el-switch v-model="notificationForm.passwordChangeNotify" />
              <span class="form-tip">密码修改时发送通知</span>
            </el-form-item>
            
            <el-form-item label="系统异常提醒">
              <el-switch v-model="notificationForm.errorNotify" />
              <span class="form-tip">系统发生异常时发送通知</span>
            </el-form-item>
            
            <el-form-item label="定时任务执行提醒">
              <el-switch v-model="notificationForm.jobNotify" />
              <span class="form-tip">定时任务执行失败时发送通知</span>
            </el-form-item>
            
            <el-form-item label="通知方式">
              <el-checkbox-group v-model="notificationForm.notifyMethods">
                <el-checkbox label="email">邮件</el-checkbox>
                <el-checkbox label="sms">短信</el-checkbox>
                <el-checkbox label="站内信">站内信</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="saveNotification">保存</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Setting,
  Lock,
  Message,
  Bell,
  Plus
} from '@element-plus/icons-vue'

// 当前激活的菜单
const activeMenu = ref('basic')

// 菜单列表
const menuList = [
  { key: 'basic', label: '基本设置', icon: Setting },
  { key: 'security', label: '安全设置', icon: Lock },
  { key: 'email', label: '邮件设置', icon: Message },
  { key: 'notification', label: '通知设置', icon: Bell }
]

// 基本设置表单
const basicForm = reactive({
  systemName: '企业管理系统',
  logo: '',
  description: '基于Spring Boot和Vue3的企业级管理系统',
  copyright: '© 2024 企业管理系统 版权所有'
})

// 安全设置表单
const securityForm = reactive({
  maxLoginFail: 5,
  lockTime: 30,
  passwordExpire: 90,
  passwordMinLength: 8,
  requireUpperCase: true,
  requireNumber: true,
  requireSpecialChar: false
})

// 邮件设置表单
const emailForm = reactive({
  smtpServer: '',
  smtpPort: 587,
  fromEmail: '',
  emailPassword: '',
  enableSsl: true
})

// 通知设置表单
const notificationForm = reactive({
  loginNotify: true,
  passwordChangeNotify: true,
  errorNotify: true,
  jobNotify: false,
  notifyMethods: ['email', '站内信']
})

// Logo上传处理
const handleLogoChange = (file: any) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    basicForm.logo = e.target?.result as string
  }
  reader.readAsDataURL(file.raw)
}

// 保存基本设置
const saveBasic = () => {
  // TODO: 调用API保存
  ElMessage.success('基本设置保存成功')
}

// 重置基本设置
const resetBasic = () => {
  basicForm.systemName = '企业管理系统'
  basicForm.logo = ''
  basicForm.description = '基于Spring Boot和Vue3的企业级管理系统'
  basicForm.copyright = '© 2024 企业管理系统 版权所有'
}

// 保存安全设置
const saveSecurity = () => {
  // TODO: 调用API保存
  ElMessage.success('安全设置保存成功')
}

// 重置安全设置
const resetSecurity = () => {
  securityForm.maxLoginFail = 5
  securityForm.lockTime = 30
  securityForm.passwordExpire = 90
  securityForm.passwordMinLength = 8
  securityForm.requireUpperCase = true
  securityForm.requireNumber = true
  securityForm.requireSpecialChar = false
}

// 保存邮件设置
const saveEmail = () => {
  // TODO: 调用API保存
  ElMessage.success('邮件设置保存成功')
}

// 测试邮件
const testEmail = () => {
  // TODO: 调用API发送测试邮件
  ElMessage.success('测试邮件已发送')
}

// 保存通知设置
const saveNotification = () => {
  // TODO: 调用API保存
  ElMessage.success('通知设置保存成功')
}
</script>

<style scoped lang="scss">
.settings-container {
  padding: 20px;
}

.settings-menu {
  .menu-item {
    display: flex;
    align-items: center;
    padding: 15px 20px;
    cursor: pointer;
    transition: all 0.3s;
    border-radius: 4px;
    margin-bottom: 5px;
    
    &:hover {
      background: #f5f7fa;
    }
    
    &.active {
      background: #ecf5ff;
      color: #409eff;
    }
    
    .el-icon {
      font-size: 18px;
      margin-right: 10px;
    }
    
    span {
      font-size: 14px;
    }
  }
}

.settings-content {
  min-height: 500px;
}

.card-header {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.form-tip {
  margin-left: 10px;
  color: #909399;
  font-size: 12px;
}

.avatar-uploader {
  :deep(.el-upload) {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    transition: border-color 0.3s;
    
    &:hover {
      border-color: #409eff;
    }
  }
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 120px;
  height: 120px;
  text-align: center;
  line-height: 120px;
}

.avatar {
  width: 120px;
  height: 120px;
  display: block;
  object-fit: contain;
}
</style>
