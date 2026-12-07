<template>
  <div class="page-container">
    <div class="section-header">
      <div class="header-main">
        <div class="title-area">
          <el-icon :size="22" class="title-icon"><VideoPlay /></el-icon>
          <div class="title-text">
            <span class="main-title">实时数据图表</span>
            <span class="sub-title">WebSocket 实时数据推送与动态图表展示</span>
          </div>
        </div>
      </div>
      <div class="header-actions">
        <el-button :type="isConnected ? 'success' : 'danger'" @click="toggleConnection">
          <el-icon><Connection /></el-icon>
          {{ isConnected ? '已连接' : '已断开' }}
        </el-button>
        <el-button @click="clearData">
          <el-icon><Delete /></el-icon>清空数据
        </el-button>
      </div>
    </div>

    <div class="content-wrapper">
      <!-- 实时数据指标卡 -->
      <div class="metrics-row">
        <div class="metric-card" v-for="metric in metrics" :key="metric.name">
          <div class="metric-icon" :style="{ backgroundColor: metric.color + '20', color: metric.color }">
            <el-icon :size="24"><component :is="metric.icon" /></el-icon>
          </div>
          <div class="metric-info">
            <div class="metric-value">{{ metric.value }}</div>
            <div class="metric-name">{{ metric.name }}</div>
            <div class="metric-trend" :class="metric.trend > 0 ? 'up' : 'down'">
              <el-icon><ArrowUp v-if="metric.trend > 0" /><ArrowDown v-else /></el-icon>
              {{ Math.abs(metric.trend) }}%
            </div>
          </div>
        </div>
      </div>

      <!-- 实时折线图 -->
      <el-card class="chart-card">
        <template #header>
          <div class="card-header">
            <span>实时数据流</span>
            <div class="header-controls">
              <el-radio-group v-model="chartSpeed" size="small">
                <el-radio-button value="slow">慢速</el-radio-button>
                <el-radio-button value="normal">正常</el-radio-button>
                <el-radio-button value="fast">快速</el-radio-button>
              </el-radio-group>
              <el-switch v-model="isPaused" active-text="暂停" />
            </div>
          </div>
        </template>
        <div ref="realtimeChartRef" class="chart-container"></div>
      </el-card>

      <!-- 实时日志 -->
      <el-card class="log-card">
        <template #header>
          <div class="card-header">
            <span>实时日志</span>
            <el-button type="primary" link @click="clearLogs">
              <el-icon><Delete /></el-icon>清空
            </el-button>
          </div>
        </template>
        <div ref="logContainer" class="log-container">
          <div
            v-for="(log, index) in logs"
            :key="index"
            class="log-item"
            :class="log.level"
          >
            <span class="log-time">{{ log.time }}</span>
            <el-tag :type="log.level" size="small">{{ log.level.toUpperCase() }}</el-tag>
            <span class="log-message">{{ log.message }}</span>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import * as echarts from 'echarts'
import type { ECharts } from 'echarts'
import { VideoPlay, Connection, Delete, ArrowUp, ArrowDown, User, Goods, Money, ShoppingCart } from '@element-plus/icons-vue'

const isConnected = ref(false)
const isPaused = ref(false)
const chartSpeed = ref('normal')

const metrics = ref([
  { name: '在线用户', value: 1234, trend: 5.2, color: '#409EFF', icon: 'User' },
  { name: '订单数', value: 89, trend: 12.5, color: '#67C23A', icon: 'ShoppingCart' },
  { name: '销售额', value: '¥12,580', trend: -3.2, color: '#E6A23C', icon: 'Money' },
  { name: '商品浏览', value: 3456, trend: 8.7, color: '#F56C6C', icon: 'Goods' },
])

const logs = ref<{ time: string; level: 'info' | 'success' | 'warning' | 'danger'; message: string }[]>([])

let realtimeChart: ECharts | null = null
let ws: WebSocket | null = null
let updateTimer: number | null = null
let dataIndex = 0

const realtimeChartRef = ref<HTMLElement>()
const logContainer = ref<HTMLElement>()

// 模拟数据生成
const generateData = () => {
  const now = new Date()
  const time = now.toLocaleTimeString('zh-CN')
  const value1 = Math.round(Math.random() * 100)
  const value2 = Math.round(Math.random() * 80)
  const value3 = Math.round(Math.random() * 60)
  
  return { time, value1, value2, value3 }
}

// 初始化图表
const initChart = () => {
  if (!realtimeChartRef.value) return
  
  realtimeChart = echarts.init(realtimeChartRef.value)
  
  const option = {
    grid: { top: 40, right: 40, bottom: 40, left: 60 },
    tooltip: { trigger: 'axis' },
    legend: { data: ['数据流A', '数据流B', '数据流C'] },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: [],
      axisLabel: { color: '#606266' }
    },
    yAxis: {
      type: 'value',
      axisLabel: { color: '#606266' },
      splitLine: { lineStyle: { color: '#ebeef5' } }
    },
    series: [
      {
        name: '数据流A',
        type: 'line',
        smooth: true,
        data: [],
        itemStyle: { color: '#409EFF' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
          ])
        }
      },
      {
        name: '数据流B',
        type: 'line',
        smooth: true,
        data: [],
        itemStyle: { color: '#67C23A' }
      },
      {
        name: '数据流C',
        type: 'line',
        smooth: true,
        data: [],
        itemStyle: { color: '#E6A23C' }
      }
    ]
  }
  
  realtimeChart.setOption(option)
}

// 更新图表数据
const updateChart = () => {
  if (isPaused.value || !realtimeChart) return
  
  const data = generateData()
  const option = realtimeChart.getOption() as any
  
  // 限制数据点数量
  const maxPoints = 20
  
  option.xAxis[0].data.push(data.time)
  option.series[0].data.push(data.value1)
  option.series[1].data.push(data.value2)
  option.series[2].data.push(data.value3)
  
  if (option.xAxis[0].data.length > maxPoints) {
    option.xAxis[0].data.shift()
    option.series[0].data.shift()
    option.series[1].data.shift()
    option.series[2].data.shift()
  }
  
  realtimeChart.setOption(option)
  
  // 添加日志
  addLog('info', `数据更新: A=${data.value1}, B=${data.value2}, C=${data.value3}`)
  
  // 随机更新指标
  if (dataIndex % 5 === 0) {
    updateMetrics()
  }
  
  dataIndex++
}

// 更新指标
const updateMetrics = () => {
  metrics.value.forEach(metric => {
    const change = (Math.random() - 0.5) * 10
    metric.trend = parseFloat(change.toFixed(1))
    
    if (typeof metric.value === 'number') {
      metric.value = Math.max(0, Math.round(metric.value + change))
    }
  })
}

// 添加日志
const addLog = (level: 'info' | 'success' | 'warning' | 'danger', message: string) => {
  const now = new Date()
  logs.value.push({
    time: now.toLocaleTimeString('zh-CN'),
    level,
    message
  })
  
  // 限制日志数量
  if (logs.value.length > 50) {
    logs.value.shift()
  }
  
  // 滚动到底部
  nextTick(() => {
    if (logContainer.value) {
      logContainer.value.scrollTop = logContainer.value.scrollHeight
    }
  })
}

// 连接/断开 WebSocket
const toggleConnection = () => {
  if (isConnected.value) {
    disconnect()
  } else {
    connect()
  }
}

// 模拟连接
const connect = () => {
  isConnected.value = true
  addLog('success', 'WebSocket 连接成功')
  
  // 模拟定时接收数据
  const speedMap: Record<string, number> = { slow: 2000, normal: 1000, fast: 500 }
  updateTimer = window.setInterval(updateChart, speedMap[chartSpeed.value])
}

// 模拟断开
const disconnect = () => {
  isConnected.value = false
  if (updateTimer) {
    clearInterval(updateTimer)
    updateTimer = null
  }
  addLog('warning', 'WebSocket 连接断开')
}

// 清空数据
const clearData = () => {
  if (!realtimeChart) return
  
  const option = realtimeChart.getOption() as any
  option.xAxis[0].data = []
  option.series[0].data = []
  option.series[1].data = []
  option.series[2].data = []
  realtimeChart.setOption(option)
  
  addLog('info', '数据已清空')
}

// 清空日志
const clearLogs = () => {
  logs.value = []
}

// 监听速度变化
watch(chartSpeed, (newSpeed) => {
  if (isConnected.value && updateTimer) {
    clearInterval(updateTimer)
    const speedMap: Record<string, number> = { slow: 2000, normal: 1000, fast: 500 }
    updateTimer = window.setInterval(updateChart, speedMap[newSpeed])
    addLog('info', `更新速度调整为: ${newSpeed}`)
  }
})

onMounted(() => {
  initChart()
  // 自动连接
  connect()
  
  window.addEventListener('resize', () => {
    realtimeChart?.resize()
  })
})

onUnmounted(() => {
  disconnect()
  realtimeChart?.dispose()
})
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

    .header-actions {
      display: flex;
      gap: 12px;
    }
  }

  .content-wrapper {
    display: flex;
    flex-direction: column;
    gap: 20px;

    .metrics-row {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 20px;

      .metric-card {
        background: #fff;
        border-radius: 8px;
        padding: 20px;
        display: flex;
        align-items: center;
        gap: 16px;
        box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);

        .metric-icon {
          width: 56px;
          height: 56px;
          border-radius: 12px;
          display: flex;
          align-items: center;
          justify-content: center;
        }

        .metric-info {
          flex: 1;

          .metric-value {
            font-size: 24px;
            font-weight: 600;
            color: #303133;
          }

          .metric-name {
            font-size: 14px;
            color: #909399;
            margin-top: 4px;
          }

          .metric-trend {
            display: flex;
            align-items: center;
            gap: 4px;
            font-size: 13px;
            margin-top: 4px;

            &.up {
              color: #67c23a;
            }

            &.down {
              color: #f56c6c;
            }
          }
        }
      }
    }

    .chart-card {
      :deep(.el-card__header) {
        padding: 15px 20px;
      }

      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .header-controls {
          display: flex;
          gap: 20px;
        }
      }

      .chart-container {
        height: 400px;
      }
    }

    .log-card {
      :deep(.el-card__header) {
        padding: 15px 20px;
      }

      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }

      .log-container {
        height: 300px;
        overflow-y: auto;
        background: #1a1a2e;
        border-radius: 4px;
        padding: 10px;

        .log-item {
          display: flex;
          align-items: center;
          gap: 10px;
          padding: 6px 0;
          font-family: 'Courier New', monospace;
          font-size: 13px;
          color: #fff;

          .log-time {
            color: #888;
            min-width: 80px;
          }

          .log-message {
            flex: 1;
          }

          &.info .log-message {
            color: #909399;
          }

          &.success .log-message {
            color: #67c23a;
          }

          &.warning .log-message {
            color: #e6a23c;
          }

          &.danger .log-message {
            color: #f56c6c;
          }
        }
      }
    }
  }
}
</style>
