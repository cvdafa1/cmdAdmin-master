<template>
  <div class="dashboard-container">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :xs="24" :sm="12" :lg="6" v-for="(item, index) in statCards" :key="index">
        <div class="stat-card" :class="`bg-${item.color}`">
          <div class="stat-icon-wrapper">
            <div class="stat-icon">
              <el-icon :size="28">
                <component :is="item.icon" />
              </el-icon>
            </div>
          </div>
          <div class="stat-info">
            <div class="stat-title">{{ item.title }}</div>
            <div class="stat-value">{{ item.value }}</div>
            <div class="stat-change" :class="item.change >= 0 ? 'up' : 'down'">
              <el-icon><ArrowUp v-if="item.change >= 0" /><ArrowDown v-else /></el-icon>
              <span>{{ Math.abs(item.change) }}%</span>
              <span class="change-label">较上月</span>
            </div>
          </div>
          <div class="stat-decoration"></div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 图表区域 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :lg="16">
        <el-card class="chart-card" shadow="never">
          <template #header>
            <div class="card-header">
              <div class="header-title">
                <el-icon :size="20"><TrendCharts /></el-icon>
                <span>访问趋势</span>
              </div>
              <el-radio-group v-model="trendPeriod" size="small">
                <el-radio-button value="week">本周</el-radio-button>
                <el-radio-button value="month">本月</el-radio-button>
                <el-radio-button value="year">本年</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      
      <el-col :xs="24" :lg="8">
        <el-card class="chart-card" shadow="never">
          <template #header>
            <div class="card-header">
              <div class="header-title">
                <el-icon :size="20"><PieChart /></el-icon>
                <span>部门分布</span>
              </div>
            </div>
          </template>
          <div ref="deptChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 底部区域 -->
    <el-row :gutter="20">
      <el-col :xs="24" :lg="12">
        <el-card class="data-card" shadow="never">
          <template #header>
            <div class="card-header">
              <div class="header-title">
                <el-icon :size="20"><Timer /></el-icon>
                <span>最近登录</span>
              </div>
              <el-link type="primary" :underline="'never'" class="view-more">
                查看更多
                <el-icon class="el-icon--right"><ArrowRight /></el-icon>
              </el-link>
            </div>
          </template>
          <div class="table-wrapper">
            <el-table :data="loginLogs" stripe style="width: 100%">
              <el-table-column prop="username" label="用户" min-width="100">
                <template #default="{ row }">
                  <div class="user-cell">
                    <el-avatar :size="28" :src="row.avatar" />
                    <span>{{ row.username }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="ip" label="IP地址" min-width="120" />
              <el-table-column prop="location" label="登录地点" min-width="100" />
              <el-table-column prop="time" label="时间" min-width="140" />
              <el-table-column prop="status" label="状态" width="80" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.status === '成功' ? 'success' : 'danger'" size="small" effect="light">
                    {{ row.status }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="24" :lg="12">
        <el-card class="data-card" shadow="never">
          <template #header>
            <div class="card-header">
              <div class="header-title">
                <el-icon :size="20"><Bell /></el-icon>
                <span>系统公告</span>
              </div>
              <el-link type="primary" :underline="'never'" class="view-more">
                查看更多
                <el-icon class="el-icon--right"><ArrowRight /></el-icon>
              </el-link>
            </div>
          </template>
          <div class="notice-list">
            <div v-for="(notice, index) in notices" :key="index" class="notice-item">
              <div class="notice-badge" :class="`type-${notice.type}`">
                <el-icon v-if="notice.type === 'urgent'"><WarningFilled /></el-icon>
                <el-icon v-else><InfoFilled /></el-icon>
              </div>
              <div class="notice-content">
                <div class="notice-header-row">
                  <div class="notice-title">{{ notice.title }}</div>
                  <el-tag :type="notice.type === 'urgent' ? 'danger' : 'info'" size="small" effect="light">
                    {{ notice.type === 'urgent' ? '紧急' : '普通' }}
                  </el-tag>
                </div>
                <div class="notice-time">
                  <el-icon :size="12"><Clock /></el-icon>
                  {{ notice.time }}
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick, markRaw } from 'vue'
import * as echarts from 'echarts'
import {
  User,
  View,
  Document,
  ChatDotRound,
  ArrowUp,
  ArrowDown,
  ArrowRight,
  TrendCharts,
  PieChart,
  Timer,
  Bell,
  WarningFilled,
  InfoFilled,
  Clock
} from '@element-plus/icons-vue'

// 统计卡片
const statCards = ref([
  { title: '总用户数', value: '12,846', change: 12.5, color: 'blue', icon: markRaw(User) },
  { title: '今日访问', value: '3,426', change: 8.2, color: 'green', icon: markRaw(View) },
  { title: '系统日志', value: '15,234', change: -3.1, color: 'orange', icon: markRaw(Document) },
  { title: '在线用户', value: '892', change: 15.3, color: 'purple', icon: markRaw(ChatDotRound) }
])

// 趋势图表
const trendPeriod = ref('week')
const trendChartRef = ref<HTMLElement>()
const deptChartRef = ref<HTMLElement>()
let trendChart: echarts.ECharts | null = null
let deptChart: echarts.ECharts | null = null

const initCharts = () => {
  nextTick(() => {
    // 趋势图
    if (trendChartRef.value) {
      trendChart = echarts.init(trendChartRef.value)
      trendChart.setOption({
        tooltip: { 
          trigger: 'axis',
          backgroundColor: 'rgba(255, 255, 255, 0.95)',
          borderColor: '#e2e8f0',
          borderWidth: 1,
          textStyle: { color: '#1e293b' },
          extraCssText: 'box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1); border-radius: 8px;'
        },
        legend: { 
          data: ['访问量', '用户数'],
          bottom: 0,
          icon: 'circle',
          itemGap: 24,
          textStyle: { color: '#64748b' }
        },
        grid: { 
          left: '3%', 
          right: '4%', 
          bottom: '12%', 
          top: '8%',
          containLabel: true 
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
          axisLine: { lineStyle: { color: '#e2e8f0' } },
          axisLabel: { color: '#64748b' },
          axisTick: { show: false }
        },
        yAxis: { 
          type: 'value',
          axisLine: { show: false },
          axisTick: { show: false },
          axisLabel: { color: '#64748b' },
          splitLine: { lineStyle: { color: '#f1f5f9', type: 'dashed' } }
        },
        series: [
          {
            name: '访问量',
            type: 'line',
            smooth: true,
            symbol: 'circle',
            symbolSize: 8,
            data: [820, 932, 901, 934, 1290, 1330, 1320],
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(99, 102, 241, 0.3)' },
                { offset: 1, color: 'rgba(99, 102, 241, 0.05)' }
              ])
            },
            itemStyle: { color: '#6366f1' },
            lineStyle: { width: 3 }
          },
          {
            name: '用户数',
            type: 'line',
            smooth: true,
            symbol: 'circle',
            symbolSize: 8,
            data: [620, 732, 701, 734, 1090, 1130, 1120],
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(34, 197, 94, 0.3)' },
                { offset: 1, color: 'rgba(34, 197, 94, 0.05)' }
              ])
            },
            itemStyle: { color: '#22c55e' },
            lineStyle: { width: 3 }
          }
        ]
      })
    }
    
    // 部门分布图
    if (deptChartRef.value) {
      deptChart = echarts.init(deptChartRef.value)
      deptChart.setOption({
        tooltip: { 
          trigger: 'item',
          backgroundColor: 'rgba(255, 255, 255, 0.95)',
          borderColor: '#e2e8f0',
          borderWidth: 1,
          textStyle: { color: '#1e293b' },
          extraCssText: 'box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1); border-radius: 8px;'
        },
        legend: { 
          orient: 'horizontal',
          bottom: 0,
          icon: 'circle',
          itemGap: 16,
          textStyle: { color: '#64748b' }
        },
        series: [
          {
            type: 'pie',
            radius: ['45%', '70%'],
            center: ['50%', '45%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 8,
              borderColor: '#fff',
              borderWidth: 2
            },
            label: { 
              show: false 
            },
            emphasis: {
              label: {
                show: true,
                fontSize: 14,
                fontWeight: 'bold'
              }
            },
            labelLine: { show: false },
            data: [
              { value: 35, name: '技术部', itemStyle: { color: '#6366f1' } },
              { value: 25, name: '产品部', itemStyle: { color: '#22c55e' } },
              { value: 20, name: '运营部', itemStyle: { color: '#f59e0b' } },
              { value: 15, name: '市场部', itemStyle: { color: '#ef4444' } },
              { value: 5, name: '其他', itemStyle: { color: '#06b6d4' } }
            ]
          }
        ]
      })
    }
  })
}

// 登录日志
const loginLogs = ref([
  { username: 'admin', avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png', ip: '192.168.1.1', location: '北京市', time: '2024-01-29 10:30', status: '成功' },
  { username: '张三', avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png', ip: '192.168.1.2', location: '上海市', time: '2024-01-29 09:15', status: '成功' },
  { username: '李四', avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png', ip: '192.168.1.3', location: '广州市', time: '2024-01-29 08:45', status: '失败' },
  { username: '王五', avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png', ip: '192.168.1.4', location: '深圳市', time: '2024-01-28 18:20', status: '成功' }
])

// 公告
const notices = ref([
  { title: '系统将于今晚22:00进行维护升级', time: '2024-01-29 09:00', type: 'urgent' },
  { title: '新版本功能上线通知', time: '2024-01-28 15:30', type: 'normal' },
  { title: '关于春节假期安排的通知', time: '2024-01-27 10:00', type: 'normal' },
  { title: '系统安全漏洞修复公告', time: '2024-01-26 14:00', type: 'urgent' }
])

const handleResize = () => {
  trendChart?.resize()
  deptChart?.resize()
}

onMounted(() => {
  initCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  deptChart?.dispose()
})
</script>

<style scoped lang="scss">
.dashboard-container {
  .stat-row {
    margin-bottom: 20px;
  }
  
  .stat-card {
    display: flex;
    align-items: center;
    padding: 24px;
    border-radius: 16px;
    color: #fff;
    transition: all 0.3s ease;
    position: relative;
    overflow: hidden;
    
    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
    }
    
    &.bg-blue {
      background: linear-gradient(135deg, #6366f1 0%, #4f46e5 100%);
      box-shadow: 0 10px 15px -3px rgba(99, 102, 241, 0.3);
    }
    
    &.bg-green {
      background: linear-gradient(135deg, #22c55e 0%, #16a34a 100%);
      box-shadow: 0 10px 15px -3px rgba(34, 197, 94, 0.3);
    }
    
    &.bg-orange {
      background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
      box-shadow: 0 10px 15px -3px rgba(245, 158, 11, 0.3);
    }
    
    &.bg-purple {
      background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
      box-shadow: 0 10px 15px -3px rgba(139, 92, 246, 0.3);
    }
  }
  
  .stat-icon-wrapper {
    position: relative;
    z-index: 1;
  }
  
  .stat-icon {
    width: 60px;
    height: 60px;
    background: rgba(255, 255, 255, 0.2);
    border-radius: 14px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 16px;
    backdrop-filter: blur(10px);
    border: 1px solid rgba(255, 255, 255, 0.1);
  }
  
  .stat-info {
    flex: 1;
    position: relative;
    z-index: 1;
  }
  
  .stat-title {
    font-size: 14px;
    opacity: 0.9;
    margin-bottom: 8px;
    font-weight: 500;
  }
  
  .stat-value {
    font-size: 32px;
    font-weight: 700;
    margin-bottom: 8px;
    letter-spacing: -0.5px;
  }
  
  .stat-change {
    font-size: 13px;
    display: flex;
    align-items: center;
    gap: 4px;
    font-weight: 500;
    
    .el-icon {
      font-size: 12px;
    }
    
    .change-label {
      opacity: 0.7;
      margin-left: 4px;
    }
    
    &.up {
      color: #86efac;
    }
    
    &.down {
      color: #fca5a5;
    }
  }
  
  .stat-decoration {
    position: absolute;
    top: -20px;
    right: -20px;
    width: 100px;
    height: 100px;
    background: rgba(255, 255, 255, 0.1);
    border-radius: 50%;
  }
  
  .chart-row {
    margin-bottom: 20px;
  }
  
  .chart-card,
  .data-card {
    border-radius: 16px;
    border: 1px solid var(--border-light);
    transition: all 0.3s ease;
    
    &:hover {
      box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.05);
    }
    
    :deep(.el-card__header) {
      padding: 20px 24px;
      border-bottom: 1px solid var(--border-light);
    }
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .header-title {
        display: flex;
        align-items: center;
        gap: 10px;
        font-weight: 600;
        font-size: 16px;
        color: var(--text-primary);
        
        .el-icon {
          color: var(--color-primary);
        }
      }
      
      .view-more {
        font-size: 13px;
        font-weight: 500;
      }
    }
    
    :deep(.el-card__body) {
      padding: 24px;
    }
  }
  
  .chart-container {
    height: 320px;
  }
  
  .table-wrapper {
    :deep(.el-table) {
      --el-table-header-bg-color: var(--bg-secondary);
      
      th.el-table__cell {
        font-weight: 600;
        color: var(--text-primary);
        background: var(--bg-secondary);
        font-size: 12px;
        text-transform: uppercase;
        letter-spacing: 0.5px;
      }
      
      .user-cell {
        display: flex;
        align-items: center;
        gap: 10px;
      }
    }
  }
  
  .notice-list {
    .notice-item {
      display: flex;
      align-items: flex-start;
      gap: 14px;
      padding: 16px;
      border-radius: 12px;
      margin-bottom: 12px;
      background: var(--bg-secondary);
      border: 1px solid transparent;
      transition: all 0.25s ease;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      &:hover {
        border-color: var(--border-light);
        box-shadow: var(--shadow-sm);
        transform: translateX(4px);
      }
    }
    
    .notice-badge {
      width: 40px;
      height: 40px;
      border-radius: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;
      
      &.type-urgent {
        background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
        color: #dc2626;
      }
      
      &.type-normal {
        background: linear-gradient(135deg, #e0e7ff 0%, #c7d2fe 100%);
        color: #4f46e5;
      }
    }
    
    .notice-content {
      flex: 1;
      min-width: 0;
    }
    
    .notice-header-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      gap: 12px;
      margin-bottom: 8px;
    }
    
    .notice-title {
      font-size: 14px;
      font-weight: 600;
      color: var(--text-primary);
      flex: 1;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
    
    .notice-time {
      font-size: 12px;
      color: var(--text-tertiary);
      display: flex;
      align-items: center;
      gap: 4px;
    }
  }
}
</style>
