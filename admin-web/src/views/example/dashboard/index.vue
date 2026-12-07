<template>
  <div class="dashboard-container">
    <!-- 顶部标题栏 -->
    <div class="dashboard-header">
      <h1 class="dashboard-title">数据可视化大屏</h1>
      <div class="dashboard-time">{{ currentTime }}</div>
    </div>

    <!-- 主体内容区 -->
    <div class="dashboard-body">
      <!-- 左侧列 -->
      <div class="dashboard-column">
        <div class="stat-card">
          <div class="stat-title">总销售额</div>
          <div class="stat-value">¥{{ stats.totalSales.toLocaleString() }}</div>
          <div class="stat-change up">+12.5% 较上月</div>
        </div>
        <div class="stat-card">
          <div class="stat-title">订单数量</div>
          <div class="stat-value">{{ stats.orderCount.toLocaleString() }}</div>
          <div class="stat-change up">+8.3% 较上月</div>
        </div>
        <div class="chart-card">
          <div class="chart-title">销售趋势</div>
          <div ref="trendChartRef" class="chart-container"></div>
        </div>
      </div>

      <!-- 中间列 -->
      <div class="dashboard-column center">
        <div class="map-card">
          <div class="chart-title">区域销售分布</div>
          <div ref="mapChartRef" class="chart-container large"></div>
        </div>
        <div class="bottom-stats">
          <div class="stat-card small">
            <div class="stat-title">活跃用户</div>
            <div class="stat-value">{{ stats.activeUsers.toLocaleString() }}</div>
          </div>
          <div class="stat-card small">
            <div class="stat-title">转化率</div>
            <div class="stat-value">{{ stats.conversionRate }}%</div>
          </div>
          <div class="stat-card small">
            <div class="stat-title">客单价</div>
            <div class="stat-value">¥{{ stats.avgOrderValue }}</div>
          </div>
        </div>
      </div>

      <!-- 右侧列 -->
      <div class="dashboard-column">
        <div class="stat-card">
          <div class="stat-title">新增用户</div>
          <div class="stat-value">{{ stats.newUsers.toLocaleString() }}</div>
          <div class="stat-change down">-3.2% 较上月</div>
        </div>
        <div class="chart-card">
          <div class="chart-title">产品占比</div>
          <div ref="pieChartRef" class="chart-container"></div>
        </div>
        <div class="rank-card">
          <div class="chart-title">销售排行</div>
          <div class="rank-list">
            <div v-for="(item, index) in rankList" :key="index" class="rank-item">
              <span class="rank-num" :class="{ top: index < 3 }">{{ index + 1 }}</span>
              <span class="rank-name">{{ item.name }}</span>
              <span class="rank-value">¥{{ item.value.toLocaleString() }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import type { ECharts } from 'echarts'

const currentTime = ref('')

const stats = ref({
  totalSales: 12345678,
  orderCount: 45678,
  newUsers: 3456,
  activeUsers: 123456,
  conversionRate: 3.45,
  avgOrderValue: 268
})

const rankList = ref([
  { name: '产品 A', value: 2345678 },
  { name: '产品 B', value: 1987654 },
  { name: '产品 C', value: 1654321 },
  { name: '产品 D', value: 1234567 },
  { name: '产品 E', value: 987654 },
])

let trendChart: ECharts | null = null
let mapChart: ECharts | null = null
let pieChart: ECharts | null = null

const trendChartRef = ref<HTMLElement>()
const mapChartRef = ref<HTMLElement>()
const pieChartRef = ref<HTMLElement>()

// 更新时间
const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

// 初始化图表
const initCharts = () => {
  // 销售趋势图
  if (trendChartRef.value) {
    trendChart = echarts.init(trendChartRef.value)
    trendChart.setOption({
      grid: { top: 30, right: 20, bottom: 30, left: 50 },
      xAxis: {
        type: 'category',
        data: ['1月', '2月', '3月', '4月', '5月', '6月'],
        axisLine: { lineStyle: { color: '#4a9eff' } },
        axisLabel: { color: '#fff' }
      },
      yAxis: {
        type: 'value',
        axisLine: { lineStyle: { color: '#4a9eff' } },
        axisLabel: { color: '#fff' },
        splitLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } }
      },
      series: [{
        data: [820, 932, 901, 934, 1290, 1330],
        type: 'line',
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(74, 158, 255, 0.5)' },
            { offset: 1, color: 'rgba(74, 158, 255, 0.1)' }
          ])
        },
        lineStyle: { color: '#4a9eff' },
        itemStyle: { color: '#4a9eff' }
      }]
    })
  }

  // 区域分布柱状图（替代地图）
  if (mapChartRef.value) {
    mapChart = echarts.init(mapChartRef.value)
    mapChart.setOption({
      grid: { top: 30, right: 30, bottom: 30, left: 60 },
      xAxis: {
        type: 'category',
        data: ['北京', '上海', '广州', '深圳', '杭州', '成都', '武汉', '西安'],
        axisLabel: { color: '#fff' },
        axisLine: { lineStyle: { color: '#4a9eff' } }
      },
      yAxis: {
        type: 'value',
        axisLabel: { color: '#fff' },
        splitLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } }
      },
      series: [{
        type: 'bar',
        data: [320, 280, 250, 220, 180, 150, 120, 100],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#4a9eff' },
            { offset: 1, color: '#2a6bc9' }
          ])
        }
      }]
    })
  }

  // 饼图
  if (pieChartRef.value) {
    pieChart = echarts.init(pieChartRef.value)
    pieChart.setOption({
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['50%', '50%'],
        data: [
          { value: 335, name: '电子产品', itemStyle: { color: '#4a9eff' } },
          { value: 310, name: '服装', itemStyle: { color: '#67c23a' } },
          { value: 234, name: '食品', itemStyle: { color: '#e6a23c' } },
          { value: 135, name: '家居', itemStyle: { color: '#f56c6c' } },
          { value: 148, name: '其他', itemStyle: { color: '#909399' } },
        ],
        label: { color: '#fff' }
      }]
    })
  }
}

let timer: number | null = null

onMounted(() => {
  updateTime()
  timer = window.setInterval(updateTime, 1000)
  initCharts()

  window.addEventListener('resize', () => {
    trendChart?.resize()
    mapChart?.resize()
    pieChart?.resize()
  })
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
  trendChart?.dispose()
  mapChart?.dispose()
  pieChart?.dispose()
})
</script>

<style scoped lang="scss">
.dashboard-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #0a1a3a 0%, #1a3a6a 100%);
  color: #fff;
  padding: 20px;

  .dashboard-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20px;
    margin-bottom: 20px;
    background: rgba(255, 255, 255, 0.05);
    border-radius: 8px;
    border: 1px solid rgba(74, 158, 255, 0.3);

    .dashboard-title {
      margin: 0;
      font-size: 32px;
      font-weight: 600;
      background: linear-gradient(90deg, #4a9eff, #67c23a);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }

    .dashboard-time {
      font-size: 18px;
      color: #4a9eff;
    }
  }

  .dashboard-body {
    display: grid;
    grid-template-columns: 1fr 2fr 1fr;
    gap: 20px;

    .dashboard-column {
      display: flex;
      flex-direction: column;
      gap: 20px;

      &.center {
        .map-card {
          flex: 1;
          background: rgba(255, 255, 255, 0.05);
          border-radius: 8px;
          border: 1px solid rgba(74, 158, 255, 0.3);
          padding: 20px;

          .chart-container {
            height: 400px;
          }
        }

        .bottom-stats {
          display: grid;
          grid-template-columns: repeat(3, 1fr);
          gap: 20px;
        }
      }
    }

    .stat-card {
      background: rgba(255, 255, 255, 0.05);
      border-radius: 8px;
      border: 1px solid rgba(74, 158, 255, 0.3);
      padding: 20px;

      &.small {
        .stat-value {
          font-size: 24px;
        }
      }

      .stat-title {
        font-size: 14px;
        color: rgba(255, 255, 255, 0.7);
        margin-bottom: 10px;
      }

      .stat-value {
        font-size: 32px;
        font-weight: 600;
        color: #4a9eff;
        margin-bottom: 10px;
      }

      .stat-change {
        font-size: 12px;

        &.up {
          color: #67c23a;
        }

        &.down {
          color: #f56c6c;
        }
      }
    }

    .chart-card {
      background: rgba(255, 255, 255, 0.05);
      border-radius: 8px;
      border: 1px solid rgba(74, 158, 255, 0.3);
      padding: 20px;

      .chart-title {
        font-size: 16px;
        font-weight: 600;
        margin-bottom: 15px;
        color: #4a9eff;
      }

      .chart-container {
        height: 250px;

        &.large {
          height: 400px;
        }
      }
    }

    .rank-card {
      background: rgba(255, 255, 255, 0.05);
      border-radius: 8px;
      border: 1px solid rgba(74, 158, 255, 0.3);
      padding: 20px;

      .chart-title {
        font-size: 16px;
        font-weight: 600;
        margin-bottom: 15px;
        color: #4a9eff;
      }

      .rank-list {
        .rank-item {
          display: flex;
          align-items: center;
          padding: 10px 0;
          border-bottom: 1px solid rgba(255, 255, 255, 0.1);

          &:last-child {
            border-bottom: none;
          }

          .rank-num {
            width: 24px;
            height: 24px;
            border-radius: 50%;
            background: rgba(255, 255, 255, 0.1);
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 12px;
            margin-right: 10px;

            &.top {
              background: #4a9eff;
            }
          }

          .rank-name {
            flex: 1;
            color: rgba(255, 255, 255, 0.9);
          }

          .rank-value {
            color: #4a9eff;
            font-weight: 600;
          }
        }
      }
    }
  }
}
</style>
