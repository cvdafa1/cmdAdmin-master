<template>
  <div class="role-permission-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>角色权限控制示例</span>
          <el-tag type="info">hasRole / hasAuthority</el-tag>
        </div>
      </template>

      <!-- 当前用户信息 -->
      <el-descriptions title="当前用户信息" :column="2" border class="user-info">
        <el-descriptions-item label="用户ID">{{ userInfo.userId }}</el-descriptions-item>
        <el-descriptions-item label="用户名">{{ userInfo.username }}</el-descriptions-item>
        <el-descriptions-item label="是否管理员">
          <el-tag :type="userInfo.isAdmin ? 'success' : 'info'">
            {{ userInfo.isAdmin ? '是' : '否' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="角色数量">{{ userInfo.roles?.length || 0 }} 个</el-descriptions-item>
        <el-descriptions-item label="角色列表" :span="2">
          <el-tag v-for="role in userInfo.roles" :key="role" class="role-tag" type="primary">
            {{ role }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="权限数量" :span="2">
          {{ userInfo.permissions?.length || 0 }} 个权限
        </el-descriptions-item>
      </el-descriptions>

      <!-- 权限检查 -->
      <el-divider />
      <h4>权限检查结果</h4>
      <el-row :gutter="20" class="permission-checks">
        <el-col :span="8" v-for="(value, key) in permissionChecks" :key="key">
          <div class="check-item" :class="{ granted: value }">
            <el-icon :size="20">
              <CircleCheck v-if="value" />
              <CircleClose v-else />
            </el-icon>
            <span class="check-label">{{ getCheckLabel(key) }}</span>
            <el-tag :type="value ? 'success' : 'danger'" size="small">
              {{ value ? '有权限' : '无权限' }}
            </el-tag>
          </div>
        </el-col>
      </el-row>

      <!-- 角色权限接口测试 -->
      <el-divider />
      <h4>角色权限接口测试</h4>
      <p class="tip">点击按钮测试不同角色权限控制，无权限时会返回 403 错误</p>

      <el-row :gutter="20" class="api-tests">
        <el-col :span="8" v-for="api in apiList" :key="api.name">
          <el-card shadow="hover" class="api-card">
            <div class="api-header">
              <el-tag :type="api.tagType" size="small">{{ api.tag }}</el-tag>
              <span class="api-name">{{ api.name }}</span>
            </div>
            <p class="api-desc">{{ api.description }}</p>
            <p class="api-code">{{ api.code }}</p>
            <el-button 
              type="primary" 
              size="small" 
              @click="testApi(api)"
              :loading="api.loading"
            >
              测试访问
            </el-button>
          </el-card>
        </el-col>
      </el-row>

      <!-- 测试结果 -->
      <el-divider />
      <h4>测试结果</h4>
      <div v-if="testResults.length > 0" class="test-results">
        <div 
          v-for="(result, index) in testResults" 
          :key="index"
          class="result-item"
          :class="result.success ? 'success' : 'error'"
        >
          <el-icon :size="16">
            <CircleCheck v-if="result.success" />
            <CircleClose v-else />
          </el-icon>
          <span class="result-api">{{ result.api }}</span>
          <span class="result-message">{{ result.message }}</span>
          <span class="result-time">{{ result.time }}</span>
        </div>
      </div>
      <el-empty v-else description="点击上方按钮进行测试" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { CircleCheck, CircleClose } from '@element-plus/icons-vue'
import {
  getRoleInfo,
  checkPermissions,
  adminOnly,
  deptManagerOnly,
  financeManagerOnly,
  hrManagerOnly,
  managementOnly,
  permissionOnly,
  combinedCheck,
  userOnly
} from '@/api/example/role'

// 用户信息
const userInfo = ref<any>({})

// 权限检查结果
const permissionChecks = ref<Record<string, boolean>>({})

// 测试结果
const testResults = ref<any[]>([])

// API列表
const apiList = ref([
  {
    name: '管理员接口',
    tag: 'hasRole',
    tagType: 'danger',
    description: '仅 admin 角色可访问',
    code: '@PreAuthorize("hasRole(\'admin\')")',
    fn: adminOnly,
    loading: false
  },
  {
    name: '部门经理接口',
    tag: 'hasRole',
    tagType: 'warning',
    description: '仅 dept_manager 角色可访问',
    code: '@PreAuthorize("hasRole(\'dept_manager\')")',
    fn: deptManagerOnly,
    loading: false
  },
  {
    name: '财务经理接口',
    tag: 'hasRole',
    tagType: 'success',
    description: '仅 finance_manager 角色可访问',
    code: '@PreAuthorize("hasRole(\'finance_manager\')")',
    fn: financeManagerOnly,
    loading: false
  },
  {
    name: 'HR经理接口',
    tag: 'hasRole',
    tagType: 'info',
    description: '仅 hr_manager 角色可访问',
    code: '@PreAuthorize("hasRole(\'hr_manager\')")',
    fn: hrManagerOnly,
    loading: false
  },
  {
    name: '管理层接口',
    tag: 'hasAnyRole',
    tagType: 'primary',
    description: 'admin 或 dept_manager 可访问',
    code: '@PreAuthorize("hasAnyRole(\'admin\', \'dept_manager\')")',
    fn: managementOnly,
    loading: false
  },
  {
    name: '权限字符串接口',
    tag: 'hasAuthority',
    tagType: 'info',
    description: '需要特定权限字符串',
    code: '@PreAuthorize("hasAuthority(\'example:role:permission\')")',
    fn: permissionOnly,
    loading: false
  },
  {
    name: '组合权限接口',
    tag: '组合',
    tagType: 'warning',
    description: 'admin 角色或特定权限',
    code: '@PreAuthorize("hasRole(\'admin\') or hasAuthority(...)")',
    fn: combinedCheck,
    loading: false
  },
  {
    name: '普通用户接口',
    tag: '组合',
    tagType: 'info',
    description: 'user 角色且非 admin',
    code: '@PreAuthorize("hasRole(\'user\') and !hasRole(\'admin\')")',
    fn: userOnly,
    loading: false
  }
])

// 获取检查标签
const getCheckLabel = (key: string) => {
  const labels: Record<string, string> = {
    isAdmin: '管理员',
    isDeptManager: '部门经理',
    isFinanceManager: '财务经理',
    isHrManager: 'HR经理',
    isUser: '普通用户',
    hasListPermission: '列表权限',
    hasAdminPermission: '管理员权限'
  }
  return labels[key] || key
}

// 加载用户信息和权限检查
const loadData = async () => {
  try {
    const infoRes: any = await getRoleInfo()
    userInfo.value = infoRes.data || {}

    const checkRes: any = await checkPermissions()
    permissionChecks.value = checkRes.data || {}
  } catch (error) {
    console.error('加载数据失败:', error)
  }
}

// 测试API
const testApi = async (api: any) => {
  api.loading = true
  const startTime = Date.now()

  try {
    const res: any = await api.fn()
    const time = Date.now() - startTime
    testResults.value.unshift({
      api: api.name,
      success: true,
      message: res.data || '访问成功',
      time: `${time}ms`
    })
    ElMessage.success(`${api.name} 访问成功`)
  } catch (error: any) {
    const time = Date.now() - startTime
    const status = error.response?.status
    const message = status === 403 ? '无权限访问(403)' : (error.message || '请求失败')
    testResults.value.unshift({
      api: api.name,
      success: false,
      message,
      time: `${time}ms`
    })
    ElMessage.error(`${api.name} ${message}`)
  } finally {
    api.loading = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.role-permission-container {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .user-info {
    margin-bottom: 20px;

    .role-tag {
      margin-right: 8px;
      margin-bottom: 4px;
    }
  }

  .permission-checks {
    margin-top: 15px;

    .check-item {
      display: flex;
      align-items: center;
      gap: 10px;
      padding: 12px;
      background: #f5f7fa;
      border-radius: 4px;
      margin-bottom: 10px;

      &.granted {
        background: #f0f9ff;
      }

      .check-label {
        flex: 1;
        font-weight: 500;
      }
    }
  }

  .tip {
    color: var(--text-secondary);
    font-size: 13px;
    margin-bottom: 15px;
  }

  .api-tests {
    margin-top: 15px;

    .api-card {
      margin-bottom: 20px;

      .api-header {
        display: flex;
        align-items: center;
        gap: 10px;
        margin-bottom: 10px;

        .api-name {
          font-weight: bold;
          font-size: 15px;
        }
      }

      .api-desc {
        color: var(--text-secondary);
        font-size: 13px;
        margin-bottom: 8px;
      }

      .api-code {
        background: #f5f7fa;
        padding: 8px;
        border-radius: 4px;
        font-family: monospace;
        font-size: 12px;
        color: var(--color-primary);
        margin-bottom: 15px;
        word-break: break-all;
      }
    }
  }

  .test-results {
    max-height: 300px;
    overflow-y: auto;

    .result-item {
      display: flex;
      align-items: center;
      gap: 10px;
      padding: 10px;
      border-radius: 4px;
      margin-bottom: 8px;

      &.success {
        background: #f0f9ff;
        color: var(--color-success);
      }

      &.error {
        background: #fef0f0;
        color: var(--color-danger);
      }

      .result-api {
        font-weight: 500;
        min-width: 120px;
      }

      .result-message {
        flex: 1;
        color: var(--text-secondary);
      }

      .result-time {
        font-size: 12px;
        color: var(--text-secondary);
      }
    }
  }
}
</style>
