<template>
  <div class="page-container">
      <div class="toolbar-right">
        <el-radio-group v-model="chartTheme" size="small">
          <el-radio-button value="default">默认主题</el-radio-button>
          <el-radio-button value="dark">暗色主题</el-radio-button>
        </el-radio-group>
        <el-button size="small" @click="refreshAllCharts">
          <el-icon><Refresh /></el-icon>刷新数据
        </el-button>
      </div>

    <div class="content-wrapper">
      <!-- 统计卡片 -->
      <div class="stats-row">
        <el-card class="stat-card" v-for="(stat, index) in statsData" :key="index">
          <div class="stat-content">
            <div class="stat-icon" :style="{ backgroundColor: stat.color + '20', color: stat.color }">
              <el-icon :size="24">
                <component :is="stat.icon" />
              </el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
              <div class="stat-change" :class="stat.trend > 0 ? 'up' : 'down'">
                <el-icon><ArrowUp v-if="stat.trend > 0" /><ArrowDown v-else /></el-icon>
                {{ Math.abs(stat.trend) }}%
              </div>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 折线图和柱状图 -->
      <div class="charts-row">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>销售趋势分析</span>
              <el-radio-group v-model="lineChartType" size="small">
                <el-radio-button value="week">本周</el-radio-button>
                <el-radio-button value="month">本月</el-radio-button>
                <el-radio-button value="year">全年</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="lineChartRef" class="chart-container"></div>
        </el-card>

        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>产品销量对比</span>
              <el-button type="primary" link size="small" @click="downloadChart('bar')">
                <el-icon><Download /></el-icon>导出
              </el-button>
            </div>
          </template>
          <div ref="barChartRef" class="chart-container"></div>
        </el-card>
      </div>

      <!-- 饼图和雷达图 -->
      <div class="charts-row">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>用户分布占比</span>
            </div>
          </template>
          <div ref="pieChartRef" class="chart-container"></div>
        </el-card>

        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>能力评估雷达</span>
            </div>
          </template>
          <div ref="radarChartRef" class="chart-container"></div>
        </el-card>
      </div>

      <!-- 仪表盘和散点图 -->
      <div class="charts-row">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>系统负载监控</span>
            </div>
          </template>
          <div ref="gaugeChartRef" class="chart-container"></div>
        </el-card>

        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>用户行为散点分布</span>
            </div>
          </template>
          <div ref="scatterChartRef" class="chart-container"></div>
        </el-card>
      </div>

      <!-- 复杂图表：混合图表 -->
      <el-card class="chart-card full-width">
        <template #header>
          <div class="card-header">
            <span>综合数据看板</span>
            <div class="header-actions">
              <el-date-picker
                v-model="dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                size="small"
                style="width: 220px"
              />
              <el-button type="primary" size="small" @click="refreshComplexChart">
                <el-icon><Refresh /></el-icon>更新
              </el-button>
            </div>
          </div>
        </template>
        <div ref="complexChartRef" class="chart-container large"></div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import * as echarts from 'echarts'
import { 
  TrendCharts, Refresh, ArrowUp, ArrowDown, Download,
  User, Goods, Money, ShoppingCart
} from '@element-plus/icons-vue'
import type { ECharts, EChartsOption } from 'echarts'

// 主题
const chartTheme = ref('default')

// 图表类型
const lineChartType = ref('week')

// 日期范围
const dateRange = ref<[Date, Date]>([new Date(Date.now() - 30 * 24 * 60 * 60 * 1000), new Date()])

// 统计卡片数据
const statsData = [
  { label: '总用户数', value: '12,580', trend: 12.5, color: '#409EFF', icon: 'User' },
  { label: '订单总数', value: '3,642', trend: 8.2, color: '#67C23A', icon: 'ShoppingCart' },
  { label: '销售额', value: '¥128,560', trend: -3.1, color: '#E6A23C', icon: 'Money' },
  { label: '商品数', value: '892', trend: 5.7, color: '#F56C6C', icon: 'Goods' },
]

// 图表实例
let lineChart: ECharts | null = null
let barChart: ECharts | null = null
let pieChart: ECharts | null = null
let radarChart: ECharts | null = null
let gaugeChart: ECharts | null = null
let scatterChart: ECharts | null = null
let complexChart: ECharts | null = null

// DOM 引用
const lineChartRef = ref<HTMLElement>()
const barChartRef = ref<HTMLElement>()
const pieChartRef = ref<HTMLElement>()
const radarChartRef = ref<HTMLElement>()
const gaugeChartRef = ref<HTMLElement>()
const scatterChartRef = ref<HTMLElement>()
const complexChartRef = ref<HTMLElement>()

// 生成随机数据
const generateRandomData = (count: number, min: number, max: number) => {
  return Array.from({ length: count }, () => Math.floor(Math.random() * (max - min + 1)) + min)
}

// 折线图配置
const getLineOption = (): EChartsOption => {
  const days = lineChartType.value === 'week' ? 7 : lineChartType.value === 'month' ? 30 : 12
  const labels = lineChartType.value === 'year' 
    ? ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
    : Array.from({ length: days }, (_, i) => `${i + 1}${lineChartType.value === 'week' ? '' : ''}`)
  
  return {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'cross' }
    },
    legend: {
      data: ['销售额', '订单数'],
      bottom: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: labels
    },
    yAxis: [
      {
        type: 'value',
        name: '销售额',
        axisLabel: { formatter: '¥{value}' }
      },
      {
        type: 'value',
        name: '订单数',
        axisLabel: { formatter: '{value}单' }
      }
    ],
    series: [
      {
        name: '销售额',
        type: 'line',
        smooth: true,
        areaStyle: {
          opacity: 0.3,
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#409EFF' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
          ])
        },
        data: generateRandomData(days, 5000, 15000),
        itemStyle: { color: '#409EFF' }
      },
      {
        name: '订单数',
        type: 'line',
        smooth: true,
        yAxisIndex: 1,
        data: generateRandomData(days, 100, 500),
        itemStyle: { color: '#67C23A' }
      }
    ]
  }
}

// 柱状图配置
const getBarOption = (): EChartsOption => ({
  tooltip: {
    trigger: 'axis',
    axisPointer: { type: 'shadow' }
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    data: ['电子产品', '服装', '食品', '家居', '图书', '美妆', '运动'],
    axisLabel: { interval: 0, rotate: 30 }
  },
  yAxis: {
    type: 'value',
    name: '销量'
  },
  series: [
    {
      name: '本月销量',
      type: 'bar',
      data: generateRandomData(7, 200, 800),
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#83bff6' },
          { offset: 0.5, color: '#188df0' },
          { offset: 1, color: '#188df0' }
        ])
      },
      emphasis: {
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#2378f7' },
            { offset: 0.7, color: '#2378f7' },
            { offset: 1, color: '#83bff6' }
          ])
        }
      }
    },
    {
      name: '上月销量',
      type: 'bar',
      data: generateRandomData(7, 150, 700),
      itemStyle: { color: '#909399' }
    }
  ]
})

// 饼图配置
const getPieOption = (): EChartsOption => ({
  tooltip: {
    trigger: 'item',
    formatter: '{a} <br/>{b}: {c} ({d}%)'
  },
  legend: {
    orient: 'vertical',
    left: 'left'
  },
  series: [
    {
      name: '用户分布',
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: false,
        position: 'center'
      },
      emphasis: {
        label: {
          show: true,
          fontSize: 20,
          fontWeight: 'bold'
        }
      },
      labelLine: { show: false },
      data: [
        { value: 1048, name: '北京', itemStyle: { color: '#409EFF' } },
        { value: 735, name: '上海', itemStyle: { color: '#67C23A' } },
        { value: 580, name: '广州', itemStyle: { color: '#E6A23C' } },
        { value: 484, name: '深圳', itemStyle: { color: '#F56C6C' } },
        { value: 300, name: '其他', itemStyle: { color: '#909399' } }
      ]
    }
  ]
})

// 雷达图配置
const getRadarOption = (): EChartsOption => ({
  tooltip: {},
  legend: {
    data: ['团队平均', '当前团队'],
    bottom: 0
  },
  radar: {
    indicator: [
      { name: '技术能力', max: 100 },
      { name: '沟通协作', max: 100 },
      { name: '项目管理', max: 100 },
      { name: '创新思维', max: 100 },
      { name: '执行力', max: 100 },
      { name: '学习能力', max: 100 }
    ],
    radius: '65%'
  },
  series: [{
    name: '能力评估',
    type: 'radar',
    data: [
      {
        value: [80, 75, 70, 85, 78, 82],
        name: '团队平均',
        areaStyle: { opacity: 0.3 },
        itemStyle: { color: '#409EFF' }
      },
      {
        value: [90, 85, 88, 92, 85, 88],
        name: '当前团队',
        areaStyle: { opacity: 0.3 },
        itemStyle: { color: '#67C23A' }
      }
    ]
  }]
})

// 仪表盘配置
const getGaugeOption = (): EChartsOption => ({
  series: [
    {
      type: 'gauge',
      startAngle: 180,
      endAngle: 0,
      min: 0,
      max: 100,
      splitNumber: 10,
      itemStyle: {
        color: '#58D9F9',
        shadowColor: 'rgba(0,138,255,0.45)',
        shadowBlur: 10,
        shadowOffsetX: 2,
        shadowOffsetY: 2
      },
      progress: {
        show: true,
        roundCap: true,
        width: 18
      },
      pointer: {
        icon: 'path://M2090.36389,615.30999 L2090.36389,615.30999 C2091.48372,615.30999 2092.40383,616.194028 2092.44859,617.312956 L2096.90698,728.755929 C2097.05155,732.369577 2094.8143,735.675246 2091.28487,737.711806 C2087.75544,739.748365 2083.44119,739.799055 2080.23951,737.8406 L1473.25617,383.606589 C1469.58049,381.353763 1467.44837,376.797248 1468.58766,372.338327 L1527..aponer,134.845499 C1528.80292,130.883012 1532.44061,127.666496 1536.64662,127.07829 C1540.85263,126.490084 1545.06445,128.492483 1547.99171,132.005394 L2090.36389,615.30999 Z',
        length: '75%',
        width: 16,
        offsetCenter: [0, '5%']
      },
      axisLine: {
        roundCap: true,
        lineStyle: { width: 18 }
      },
      axisTick: {
        splitNumber: 2,
        lineStyle: { width: 2, color: '#999' }
      },
      splitLine: {
        length: 12,
        lineStyle: { width: 3, color: '#999' }
      },
      axisLabel: {
        distance: 30,
        color: '#999',
        fontSize: 14
      },
      title: {
        show: false
      },
      detail: {
        backgroundColor: '#fff',
        borderColor: '#999',
        borderWidth: 2,
        width: '60%',
        lineHeight: 40,
        height: 40,
        borderRadius: 8,
        offsetCenter: [0, '35%'],
        valueAnimation: true,
        formatter: function (value: number) {
          return '{value|' + value.toFixed(0) + '}{unit|%}'
        },
        rich: {
          value: {
            fontSize: 30,
            fontWeight: 'bolder',
            color: '#777'
          },
          unit: {
            fontSize: 16,
            color: '#999',
            padding: [0, 0, -10, 5]
          }
        }
      },
      data: [{ value: 78 }]
    }
  ]
})

// 散点图配置
const getScatterOption = (): EChartsOption => {
  const data = Array.from({ length: 50 }, () => [
    Math.random() * 100,
    Math.random() * 100,
    Math.random() * 50
  ])
  
  return {
    grid: {
      left: '3%',
      right: '7%',
      bottom: '3%',
      containLabel: true
    },
    tooltip: {
      trigger: 'item',
      formatter: function (params: any) {
        return `活跃度: ${params.data[0].toFixed(1)}<br>消费: ¥${params.data[1].toFixed(1)}<br>频次: ${params.data[2].toFixed(0)}次`
      }
    },
    xAxis: {
      name: '用户活跃度',
      type: 'value',
      scale: true
    },
    yAxis: {
      name: '消费金额',
      type: 'value',
      scale: true,
      axisLabel: { formatter: '¥{value}' }
    },
    series: [{
      type: 'scatter',
      symbolSize: function (data: number[]) {
        return Math.sqrt(data[2]) * 5
      },
      data: data,
      itemStyle: {
        color: new echarts.graphic.RadialGradient(0.4, 0.3, 1, [
          { offset: 0, color: 'rgb(251, 118, 123)' },
          { offset: 1, color: 'rgb(204, 46, 72)' }
        ])
      }
    }]
  }
}

// 复杂图表配置
const getComplexOption = (): EChartsOption => {
  const categories = ['1月', '2月', '3月', '4月', '5月', '6月']
  
  return {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'cross', crossStyle: { color: '#999' } }
    },
    toolbox: {
      feature: {
        dataView: { show: true, readOnly: false },
        magicType: { show: true, type: ['line', 'bar'] },
        restore: { show: true },
        saveAsImage: { show: true }
      }
    },
    legend: {
      data: ['销售额', '净利润', '毛利率']
    },
    xAxis: [{
      type: 'category',
      data: categories,
      axisPointer: { type: 'shadow' }
    }],
    yAxis: [
      {
        type: 'value',
        name: '金额',
        min: 0,
        max: 250,
        interval: 50,
        axisLabel: { formatter: '{value} 万元' }
      },
      {
        type: 'value',
        name: '毛利率',
        min: 0,
        max: 100,
        interval: 20,
        axisLabel: { formatter: '{value} %' }
      }
    ],
    series: [
      {
        name: '销售额',
        type: 'bar',
        data: [120, 132, 101, 134, 190, 230],
        itemStyle: { color: '#5470c6' }
      },
      {
        name: '净利润',
        type: 'bar',
        data: [60, 72, 51, 74, 110, 130],
        itemStyle: { color: '#91cc75' }
      },
      {
        name: '毛利率',
        type: 'line',
        yAxisIndex: 1,
        data: [50, 54.5, 50.5, 55.2, 57.9, 56.5],
        itemStyle: { color: '#fac858' },
        smooth: true
      }
    ]
  }
}

// 初始化所有图表
const initCharts = () => {
  if (lineChartRef.value) {
    lineChart = echarts.init(lineChartRef.value)
    lineChart.setOption(getLineOption())
  }
  if (barChartRef.value) {
    barChart = echarts.init(barChartRef.value)
    barChart.setOption(getBarOption())
  }
  if (pieChartRef.value) {
    pieChart = echarts.init(pieChartRef.value)
    pieChart.setOption(getPieOption())
  }
  if (radarChartRef.value) {
    radarChart = echarts.init(radarChartRef.value)
    radarChart.setOption(getRadarOption())
  }
  if (gaugeChartRef.value) {
    gaugeChart = echarts.init(gaugeChartRef.value)
    gaugeChart.setOption(getGaugeOption())
  }
  if (scatterChartRef.value) {
    scatterChart = echarts.init(scatterChartRef.value)
    scatterChart.setOption(getScatterOption())
  }
  if (complexChartRef.value) {
    complexChart = echarts.init(complexChartRef.value)
    complexChart.setOption(getComplexOption())
  }
}

// 刷新所有图表
const refreshAllCharts = () => {
  lineChart?.setOption(getLineOption())
  barChart?.setOption(getBarOption())
  pieChart?.setOption(getPieOption())
  radarChart?.setOption(getRadarOption())
  gaugeChart?.setOption(getGaugeOption())
  scatterChart?.setOption(getScatterOption())
  complexChart?.setOption(getComplexOption())
}

// 刷新复杂图表
const refreshComplexChart = () => {
  complexChart?.setOption(getComplexOption())
}

// 下载图表
const downloadChart = (type: string) => {
  let chart: ECharts | null = null
  switch (type) {
    case 'bar':
      chart = barChart
      break
  }
  if (chart) {
    const url = chart.getDataURL({ type: 'png', pixelRatio: 2 })
    const link = document.createElement('a')
    link.download = `chart-${type}-${Date.now()}.png`
    link.href = url
    link.click()
  }
}

// 监听主题变化
watch(chartTheme, () => {
  // 实际项目中这里应该切换主题
  refreshAllCharts()
})

// 监听折线图类型变化
watch(lineChartType, () => {
  lineChart?.setOption(getLineOption())
})

// 窗口大小改变时重绘
const handleResize = () => {
  lineChart?.resize()
  barChart?.resize()
  pieChart?.resize()
  radarChart?.resize()
  gaugeChart?.resize()
  scatterChart?.resize()
  complexChart?.resize()
}

onMounted(() => {
  nextTick(() => {
    initCharts()
    window.addEventListener('resize', handleResize)
  })
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  lineChart?.dispose()
  barChart?.dispose()
  pieChart?.dispose()
  radarChart?.dispose()
  gaugeChart?.dispose()
  scatterChart?.dispose()
  complexChart?.dispose()
})
</script>

<style scoped lang="scss">
.page-container {
  padding: 20px;
  background-color: #f0f2f5;
  min-height: calc(100vh - 60px);
  .content-wrapper {
    display: flex;
    flex-direction: column;
    gap: 20px;

    .stats-row {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 20px;

      .stat-card {
        :deep(.el-card__body) {
          padding: 20px;
        }

        .stat-content {
          display: flex;
          align-items: center;
          gap: 16px;

          .stat-icon {
            width: 56px;
            height: 56px;
            border-radius: 12px;
            display: flex;
            align-items: center;
            justify-content: center;
          }

          .stat-info {
            flex: 1;

            .stat-value {
              font-size: 24px;
              font-weight: 600;
              color: #303133;
              line-height: 1.2;
            }

            .stat-label {
              font-size: 14px;
              color: #909399;
              margin-top: 4px;
            }

            .stat-change {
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
    }

    .charts-row {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 20px;

      .chart-card {
        :deep(.el-card__header) {
          padding: 15px 20px;
        }

        .card-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          font-weight: 600;

          .header-actions {
            display: flex;
            gap: 12px;
          }
        }

        .chart-container {
          height: 350px;

          &.large {
            height: 450px;
          }
        }
      }
    }

    .full-width {
      grid-column: 1 / -1;
    }
  }
}
</style>
