<template>
  <div class="page-container">
    <div class="toolbar-right">
      <el-tag type="success" effect="dark">
        运行中
      </el-tag>
    </div>

    <div class="content-wrapper">
      <!-- CPU 和 内存 -->
      <div class="dashboard-row">
        <!-- CPU -->
        <div class="dashboard-card">
          <div class="card-header">
            <div class="header-title">
              <el-icon class="icon-cpu"><Cpu /></el-icon>
              <span>CPU信息</span>
            </div>
          </div>
          <div class="card-body">
            <div class="info-item">
              <span class="label">核心数:</span>
              <span class="value highlight">{{ serverInfo.availableProcessors }} 核</span>
            </div>
            <div class="info-item">
              <span class="label">系统负载:</span>
              <div class="progress-wrapper">
                <el-progress 
                  :percentage="Math.round((serverLoad.cpuLoad?.systemCpuLoad || 0) * 100)" 
                  :color="getProgressColor"
                  :stroke-width="12"
                  striped
                />
              </div>
            </div>
            <div class="info-item">
              <span class="label">进程负载:</span>
              <div class="progress-wrapper">
                <el-progress 
                  :percentage="Math.round((serverLoad.cpuLoad?.processCpuLoad || 0) * 100)" 
                  :color="getProgressColor"
                  :stroke-width="12"
                  striped
                />
              </div>
            </div>
            <div class="info-item">
              <span class="label">平均负载:</span>
              <span class="value">{{ serverLoad.cpuLoad?.systemLoadAverage?.toFixed(2) || '0.00' }}</span>
            </div>
          </div>
        </div>

        <!-- 内存 -->
        <div class="dashboard-card">
          <div class="card-header">
            <div class="header-title">
              <el-icon class="icon-memory"><Histogram /></el-icon>
              <span>内存信息</span>
            </div>
          </div>
          <div class="card-body">
            <div class="memory-stats">
              <div class="stat-box">
                <div class="stat-icon total">
                  <el-icon><FullScreen /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ formatMemory(serverLoad.memoryLoad?.maxMemory) }}</div>
                  <div class="stat-label">总内存</div>
                </div>
              </div>
              <div class="stat-box">
                <div class="stat-icon used">
                  <el-icon><Memo /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ formatMemory(serverLoad.memoryLoad?.usedMemory) }}</div>
                  <div class="stat-label">已用内存</div>
                </div>
              </div>
              <div class="stat-box">
                <div class="stat-icon free">
                  <el-icon><CircleCheck /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ formatMemory(serverLoad.memoryLoad?.freeMemory) }}</div>
                  <div class="stat-label">剩余内存</div>
                </div>
              </div>
            </div>
            <div class="info-item mt-4">
              <span class="label">使用率:</span>
              <div class="progress-wrapper">
                <el-progress 
                  :percentage="serverLoad.memoryLoad?.usedPercent || 0" 
                  :color="getProgressColor"
                  :stroke-width="12"
                  striped
                />
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 服务器信息和JVM信息 -->
      <div class="dashboard-row">
        <!-- 服务器信息 -->
        <div class="dashboard-card">
          <div class="card-header">
            <div class="header-title">
              <el-icon class="icon-server"><Platform /></el-icon>
              <span>服务器信息</span>
            </div>
          </div>
          <div class="card-body">
            <div class="info-list">
              <div class="info-row">
                <span class="info-label">
                  <el-icon><Monitor /></el-icon>
                  操作系统
                </span>
                <span class="info-value">{{ serverInfo.osName }}</span>
              </div>
              <div class="info-row">
                <span class="info-label">
                  <el-icon><Tickets /></el-icon>
                  系统版本
                </span>
                <span class="info-value">{{ serverInfo.osVersion }}</span>
              </div>
              <div class="info-row">
                <span class="info-label">
                  <el-icon><Cpu /></el-icon>
                  系统架构
                </span>
                <span class="info-value">{{ serverInfo.osArch }}</span>
              </div>
              <div class="info-row">
                <span class="info-label">
                  <el-icon><Grid /></el-icon>
                  处理器核心
                </span>
                <span class="info-value">{{ serverInfo.availableProcessors }} 核心</span>
              </div>
            </div>
          </div>
        </div>

        <!-- JVM信息 -->
        <div class="dashboard-card">
          <div class="card-header">
            <div class="header-title">
              <el-icon class="icon-jvm"><Coffee /></el-icon>
              <span>JVM信息</span>
            </div>
          </div>
          <div class="card-body">
            <div class="info-list">
              <div class="info-row">
                <span class="info-label">
                  <el-icon><InfoFilled /></el-icon>
                  JVM名称
                </span>
                <span class="info-value">{{ serverInfo.jvmName }}</span>
              </div>
              <div class="info-row">
                <span class="info-label">
                  <el-icon><Tickets /></el-icon>
                  JVM版本
                </span>
                <span class="info-value">{{ serverInfo.jvmVersion }}</span>
              </div>
              <div class="info-row">
                <span class="info-label">
                  <el-icon><OfficeBuilding /></el-icon>
                  JVM厂商
                </span>
                <span class="info-value">{{ serverInfo.jvmVendor }}</span>
              </div>
              <div class="info-row">
                <span class="info-label">
                  <el-icon><Timer /></el-icon>
                  运行时长
                </span>
                <span class="info-value highlight">{{ formatDuration(serverInfo.jvmUptime) }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 磁盘状态 -->
      <div class="dashboard-card full-width">
        <div class="card-header">
          <div class="header-title">
            <el-icon class="icon-disk"><Folder /></el-icon>
            <span>磁盘状态</span>
          </div>
        </div>
        <div class="card-body">
          <div class="disk-stats">
            <div class="disk-info">
              <div class="disk-chart">
                <el-progress 
                  type="dashboard"
                  :percentage="Math.min(Math.round(serverLoad.diskLoad?.usedPercent || 0), 100)" 
                  :color="getProgressColor"
                  :stroke-width="10"
                />
                <div class="disk-percent">{{ Math.min(serverLoad.diskLoad?.usedPercent || 0, 100).toFixed(2) }}%</div>
              </div>
              <div class="disk-detail">
                <div class="detail-item">
                  <span class="dot total"></span>
                  <span class="label">总空间:</span>
                  <span class="value">{{ formatDisk(serverLoad.diskLoad?.totalSpace) }}</span>
                </div>
                <div class="detail-item">
                  <span class="dot used"></span>
                  <span class="label">已用空间:</span>
                  <span class="value">{{ formatDisk(serverLoad.diskLoad?.usedSpace) }}</span>
                </div>
                <div class="detail-item">
                  <span class="dot free"></span>
                  <span class="label">可用空间:</span>
                  <span class="value">{{ formatDisk(serverLoad.diskLoad?.freeSpace) }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { 
  Cpu, Monitor, InfoFilled, Coffee, Folder, Histogram, 
  FullScreen, Memo, CircleCheck, Platform, Grid, Timer,
  OfficeBuilding, Tickets
} from '@element-plus/icons-vue'
import { monitorApi } from '@/services/api'

const serverInfo = reactive({
  osName: '',
  osVersion: '',
  osArch: '',
  availableProcessors: 0,
  jvmName: '',
  jvmVersion: '',
  jvmVendor: '',
  jvmStartTime: 0,
  jvmUptime: 0
})

const serverLoad = reactive({
  cpuLoad: {
    systemLoadAverage: 0,
    processCpuLoad: 0,
    systemCpuLoad: 0
  },
  memoryLoad: {
    totalMemory: 0,
    freeMemory: 0,
    usedMemory: 0,
    maxMemory: 0,
    usedPercent: 0
  },
  diskLoad: {
    totalSpace: 0,
    freeSpace: 0,
    usedSpace: 0,
    usedPercent: 0
  }
})

const getProgressColor = (percentage: number) => {
  if (percentage < 50) return '#67c23a'
  if (percentage < 80) return '#e6a23c'
  return '#f56c6c'
}

const formatMemory = (bytes?: number) => {
  if (!bytes) return '0 B'
  const units = ['B', 'KB', 'MB', 'GB', 'TB']
  let size = bytes
  let unitIndex = 0
  while (size >= 1024 && unitIndex < units.length - 1) {
    size /= 1024
    unitIndex++
  }
  return `${size.toFixed(2)} ${units[unitIndex]}`
}

const formatDisk = (bytes?: number) => {
  if (!bytes) return '0 GB'
  const units = ['B', 'KB', 'MB', 'GB', 'TB']
  let size = bytes
  let unitIndex = 0
  while (size >= 1024 && unitIndex < units.length - 1) {
    size /= 1024
    unitIndex++
  }
  return `${size.toFixed(2)} ${units[unitIndex]}`
}

const formatDuration = (milliseconds?: number) => {
  if (!milliseconds) return '0 秒'
  const seconds = Math.floor(milliseconds / 1000)
  const minutes = Math.floor(seconds / 60)
  const hours = Math.floor(minutes / 60)
  const days = Math.floor(hours / 24)
  
  if (days > 0) {
    return `${days} 天 ${hours % 24} 小时 ${minutes % 60} 分钟`
  } else if (hours > 0) {
    return `${hours} 小时 ${minutes % 60} 分钟`
  } else if (minutes > 0) {
    return `${minutes} 分钟 ${seconds % 60} 秒`
  } else {
    return `${seconds} 秒`
  }
}

const getServerInfo = async () => {
  try {
    const data = await monitorApi.getServerInfo()
    Object.assign(serverInfo, data)
  } catch (error) {
    // 获取服务器信息失败
  }
}

const getServerLoad = async () => {
  try {
    const data = await monitorApi.getServerLoad()
    Object.assign(serverLoad, data)
  } catch (error) {
    // 获取服务器负载信息失败
  }
}

let timer: number | null = null

onMounted(() => {
  getServerInfo()
  getServerLoad()
  // 每5秒刷新一次负载信息
  timer = window.setInterval(getServerLoad, 5000)
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})
</script>

<style scoped lang="scss">
.page-container {
  padding: 20px;
  background-color: var(--bg-secondary);
  min-height: calc(100vh - 60px);

  .toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    padding: 20px;
    background: var(--bg-primary);
    border-radius: 8px;
    box-shadow: var(--shadow-sm);

    .toolbar-left {
      display: flex;
      align-items: baseline;
      gap: 12px;

      .page-title {
        margin: 0;
        font-size: 24px;
        font-weight: 600;
        color: var(--text-primary);
        display: flex;
        align-items: center;
        gap: 8px;
      }

      .page-subtitle {
        color: var(--text-tertiary);
        font-size: 14px;
      }
    }

    .toolbar-right {
      display: flex;
      align-items: center;
      
      .el-tag {
        font-size: 14px;
        padding: 6px 12px;
        display: flex;
        align-items: center;
        gap: 4px;
      }
    }
  }

  .content-wrapper {
    display: flex;
    flex-direction: column;
    gap: 20px;

    .dashboard-row {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 20px;

      @media (max-width: 1200px) {
        grid-template-columns: 1fr;
      }
    }

    .dashboard-card {
      background: var(--bg-primary);
      border-radius: 8px;
      box-shadow: var(--shadow-sm);
      overflow: hidden;

      &.full-width {
        grid-column: 1 / -1;
      }

      .card-header {
        padding: 16px 20px;
        border-bottom: 1px solid var(--border-light);
        background: linear-gradient(135deg, var(--bg-secondary) 0%, var(--bg-primary) 100%);

        .header-title {
          display: flex;
          align-items: center;
          gap: 10px;
          font-size: 16px;
          font-weight: 600;
          color: var(--text-primary);

          .el-icon {
            font-size: 20px;
          }

          .icon-cpu { color: var(--primary-500); }
          .icon-memory { color: var(--success-500); }
          .icon-server { color: var(--warning-500); }
          .icon-jvm { color: var(--error-500); }
          .icon-disk { color: var(--text-tertiary); }
        }
      }

      .card-body {
        padding: 20px;

        .info-item {
          display: flex;
          align-items: center;
          margin-bottom: 16px;

          &:last-child {
            margin-bottom: 0;
          }

          .label {
            width: 80px;
            color: var(--text-secondary);
            font-size: 14px;
          }

          .value {
            flex: 1;
            font-weight: 500;
            color: var(--text-primary);

            &.highlight {
              color: var(--color-primary);
              font-size: 16px;
            }
          }

          .progress-wrapper {
            flex: 1;
          }

          &.mt-4 {
            margin-top: 16px;
          }
        }

        .memory-stats {
          display: grid;
          grid-template-columns: repeat(3, 1fr);
          gap: 16px;
          margin-bottom: 20px;

          .stat-box {
            display: flex;
            align-items: center;
            gap: 12px;
            padding: 16px;
            background: var(--bg-secondary);
            border-radius: 8px;

            .stat-icon {
              width: 48px;
              height: 48px;
              border-radius: 8px;
              display: flex;
              align-items: center;
              justify-content: center;
              font-size: 24px;

              &.total {
                background: var(--primary-100);
                color: var(--primary-500);
              }

              &.used {
                background: var(--success-50);
                color: var(--success-500);
              }

              &.free {
                background: var(--warning-50);
                color: var(--warning-500);
              }
            }

            .stat-info {
              .stat-value {
                font-size: 18px;
                font-weight: 600;
                color: var(--text-primary);
              }

              .stat-label {
                font-size: 12px;
                color: var(--text-tertiary);
                margin-top: 4px;
              }
            }
          }
        }

        .info-list {
          .info-row {
            display: flex;
            align-items: center;
            padding: 12px 0;
            border-bottom: 1px solid var(--border-light);

            &:last-child {
              border-bottom: none;
            }

            .info-label {
              width: 120px;
              display: flex;
              align-items: center;
              gap: 8px;
              color: var(--text-secondary);
              font-size: 14px;

              .el-icon {
                color: var(--text-tertiary);
              }
            }

            .info-value {
              flex: 1;
              color: var(--text-primary);
              font-weight: 500;

              &.highlight {
                color: var(--success-500);
              }
            }
          }
        }

        .disk-stats {
          .disk-info {
            display: flex;
            align-items: center;
            gap: 40px;

            @media (max-width: 768px) {
              flex-direction: column;
            }

            .disk-chart {
              position: relative;

              .disk-percent {
                position: absolute;
                top: 50%;
                left: 50%;
                transform: translate(-50%, -50%);
                font-size: 24px;
                font-weight: 600;
                color: var(--text-primary);
              }
            }

            .disk-detail {
              flex: 1;
              display: grid;
              grid-template-columns: repeat(3, 1fr);
              gap: 20px;

              @media (max-width: 768px) {
                grid-template-columns: 1fr;
              }

              .detail-item {
                display: flex;
                align-items: center;
                gap: 8px;

                .dot {
                  width: 12px;
                  height: 12px;
                  border-radius: 50%;

                  &.total { background: var(--primary-500); }
                  &.used { background: var(--success-500); }
                  &.free { background: var(--warning-500); }
                }

                .label {
                  color: var(--text-secondary);
                  font-size: 14px;
                }

                .value {
                  color: var(--text-primary);
                  font-weight: 600;
                  font-size: 16px;
                }
              }
            }
          }
        }
      }
    }
  }
}
</style>
