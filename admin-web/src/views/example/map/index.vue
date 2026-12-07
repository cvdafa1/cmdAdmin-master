<template>
  <div class="page-container">
    <div class="content-wrapper">
      <!-- 头部：标题 + 搜索 + 操作 -->
      <div class="section-header">
        <div class="header-main">
          <div class="title-area">
            <el-icon :size="22" class="title-icon"><MapLocation /></el-icon>
            <div class="title-text">
              <span class="main-title">高德地图集成</span>
              <span class="sub-title">地图展示、标记、路径规划等功能</span>
            </div>
          </div>
          
          <!-- 搜索区域 -->
          <div class="search-area">
            <el-input v-model="searchKeyword" placeholder="搜索地点" class="search-input">
              <template #append>
                <el-button @click="searchLocation">
                  <el-icon><Search /></el-icon>
                </el-button>
              </template>
            </el-input>
          </div>
        </div>
        
        <!-- 操作按钮 -->
        <div class="header-actions">
          <el-button @click="getCurrentLocation">
            <el-icon><Location /></el-icon>定位
          </el-button>
          <el-button type="primary" @click="addMarker">
            <el-icon><Plus /></el-icon>添加标记
          </el-button>
        </div>
      </div>

      <div class="map-container">
        <div id="amap-container" class="amap-container"></div>
        
        <!-- 地图控制面板 -->
        <div class="map-controls">
          <el-card>
            <template #header>
              <span>地图控制</span>
            </template>
            <el-form label-width="80px" size="small">
              <el-form-item label="地图类型">
                <el-radio-group v-model="mapType" @change="changeMapType">
                  <el-radio-button value="normal">标准</el-radio-button>
                  <el-radio-button value="satellite">卫星</el-radio-button>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="显示元素">
                <el-checkbox v-model="showTraffic" @change="toggleTraffic">实时路况</el-checkbox>
                <el-checkbox v-model="showRoad" @change="toggleRoad">路网</el-checkbox>
              </el-form-item>
              <el-form-item label="缩放级别">
                <el-slider v-model="zoomLevel" :min="3" :max="20" @change="changeZoom" />
              </el-form-item>
            </el-form>
          </el-card>

          <el-card style="margin-top: 15px">
            <template #header>
              <span>标记点列表</span>
            </template>
            <el-empty v-if="markers.length === 0" description="暂无标记点" />
            <div v-else class="marker-list">
              <div
                v-for="(marker, index) in markers"
                :key="index"
                class="marker-item"
                @click="centerOnMarker(marker)"
              >
                <div class="marker-title">{{ marker.title }}</div>
                <div class="marker-coord">{{ marker.lng }}, {{ marker.lat }}</div>
                <el-icon class="delete-icon" @click.stop="removeMarker(index)"><Delete /></el-icon>
              </div>
            </div>
          </el-card>
        </div>
      </div>

      <!-- 路径规划面板 -->
      <el-card class="route-card">
        <template #header>
          <div class="card-header">
            <span>路径规划</span>
            <el-radio-group v-model="routeType" size="small">
              <el-radio-button value="driving">驾车</el-radio-button>
              <el-radio-button value="walking">步行</el-radio-button>
              <el-radio-button value="riding">骑行</el-radio-button>
            </el-radio-group>
          </div>
        </template>
        <el-form label-width="80px">
          <el-form-item label="起点">
            <el-input v-model="routeStart" placeholder="请输入起点">
              <template #append>
                <el-button @click="setStartFromMap">地图选点</el-button>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="终点">
            <el-input v-model="routeEnd" placeholder="请输入终点">
              <template #append>
                <el-button @click="setEndFromMap">地图选点</el-button>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="planRoute">规划路线</el-button>
            <el-button @click="clearRoute">清除路线</el-button>
          </el-form-item>
        </el-form>
        <div v-if="routeInfo" class="route-info">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="距离">{{ routeInfo.distance }}公里</el-descriptions-item>
            <el-descriptions-item label="预计时间">{{ routeInfo.duration }}分钟</el-descriptions-item>
          </el-descriptions>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { MapLocation, Search, Location, Plus, Delete } from '@element-plus/icons-vue'
import { getParamValues } from '@/services/modules/config'

// 高德地图相关变量
let map: any = null
let trafficLayer: any = null
let roadNetLayer: any = null
let currentMarkers: any[] = []
let currentRoute: any = null

const searchKeyword = ref('')
const mapType = ref('normal')
const showTraffic = ref(false)
const showRoad = ref(false)
const zoomLevel = ref(12)
const markers = ref<{ title: string; lng: number; lat: number }[]>([])

// 路径规划
const routeType = ref('driving')
const routeStart = ref('')
const routeEnd = ref('')
const routeInfo = ref<{ distance: string; duration: number } | null>(null)

// 初始化地图
const initMap = () => {
  // 检查高德地图API是否加载
  if (!(window as any).AMap) {
    ElMessage.warning('请先加载高德地图API')
    return
  }

  const AMap = (window as any).AMap

  map = new AMap.Map('amap-container', {
    zoom: zoomLevel.value,
    center: [116.397428, 39.90923], // 北京天安门
    viewMode: '2D'
  })

  // 添加地图控件
  AMap.plugin(['AMap.ToolBar', 'AMap.Scale', 'AMap.MapType'], () => {
    map.addControl(new AMap.ToolBar())
    map.addControl(new AMap.Scale())
    map.addControl(new AMap.MapType())
  })

  // 点击地图添加标记
  map.on('click', (e: any) => {
    const lng = e.lnglat.getLng()
    const lat = e.lnglat.getLat()
    addMarkerAt(lng, lat, `标记点${markers.value.length + 1}`)
  })
}

// 搜索地点
const searchLocation = () => {
  if (!searchKeyword.value) {
    ElMessage.warning('请输入搜索关键词')
    return
  }

  const AMap = (window as any).AMap
  AMap.plugin('AMap.PlaceSearch', () => {
    const placeSearch = new AMap.PlaceSearch({
      pageSize: 5,
      pageIndex: 1,
      city: '北京'
    })

    placeSearch.search(searchKeyword.value, (status: string, result: any) => {
      if (status === 'complete' && result.info === 'OK') {
        const poi = result.poiList.pois[0]
        if (poi) {
          map.setCenter([poi.location.lng, poi.location.lat])
          addMarkerAt(poi.location.lng, poi.location.lat, poi.name)
          ElMessage.success(`已定位到: ${poi.name}`)
        }
      } else {
        ElMessage.error('未找到相关地点')
      }
    })
  })
}

// 获取当前位置
const getCurrentLocation = () => {
  const AMap = (window as any).AMap
  AMap.plugin('AMap.Geolocation', () => {
    const geolocation = new AMap.Geolocation({
      enableHighAccuracy: true,
      timeout: 10000,
      buttonOffset: new AMap.Pixel(10, 20),
      zoomToAccuracy: true
    })

    map.addControl(geolocation)
    geolocation.getCurrentPosition((status: string, result: any) => {
      if (status === 'complete') {
        const { position, formattedAddress } = result
        addMarkerAt(position.lng, position.lat, '当前位置')
        ElMessage.success(`定位成功: ${formattedAddress}`)
      } else {
        ElMessage.error('定位失败')
      }
    })
  })
}

// 添加标记
const addMarker = () => {
  const center = map.getCenter()
  addMarkerAt(center.lng, center.lat, `标记点${markers.value.length + 1}`)
}

// 在指定位置添加标记
const addMarkerAt = (lng: number, lat: number, title: string) => {
  const AMap = (window as any).AMap
  const marker = new AMap.Marker({
    position: [lng, lat],
    title: title,
    draggable: true
  })

  marker.setMap(map)
  currentMarkers.push(marker)
  markers.value.push({ title, lng, lat })

  // 添加信息窗体
  const infoWindow = new AMap.InfoWindow({
    content: `<div style="padding: 10px;"><strong>${title}</strong><br/>经度: ${lng}<br/>纬度: ${lat}</div>`,
    offset: new AMap.Pixel(0, -30)
  })

  marker.on('click', () => {
    infoWindow.open(map, marker.getPosition())
  })
}

// 移除标记
const removeMarker = (index: number) => {
  if (currentMarkers[index]) {
    currentMarkers[index].setMap(null)
    currentMarkers.splice(index, 1)
    markers.value.splice(index, 1)
    ElMessage.success('标记已删除')
  }
}

// 居中到标记
const centerOnMarker = (marker: { lng: number; lat: number }) => {
  map.setCenter([marker.lng, marker.lat])
  map.setZoom(15)
}

// 切换地图类型
const changeMapType = () => {
  const AMap = (window as any).AMap
  if (mapType.value === 'satellite') {
    map.setLayers([new AMap.TileLayer.Satellite()])
  } else {
    map.setLayers([new AMap.TileLayer()])
  }
}

// 切换实时路况
const toggleTraffic = () => {
  const AMap = (window as any).AMap
  if (showTraffic.value) {
    trafficLayer = new AMap.TileLayer.Traffic({
      zIndex: 10
    })
    trafficLayer.setMap(map)
  } else if (trafficLayer) {
    trafficLayer.setMap(null)
  }
}

// 切换路网
const toggleRoad = () => {
  const AMap = (window as any).AMap
  if (showRoad.value) {
    roadNetLayer = new AMap.TileLayer.RoadNet({
      zIndex: 10
    })
    roadNetLayer.setMap(map)
  } else if (roadNetLayer) {
    roadNetLayer.setMap(null)
  }
}

// 改变缩放级别
const changeZoom = () => {
  map.setZoom(zoomLevel.value)
}

// 路径规划
const planRoute = () => {
  if (!routeStart.value || !routeEnd.value) {
    ElMessage.warning('请输入起点和终点')
    return
  }

  const AMap = (window as any).AMap
  const routeTypeMap: Record<string, string> = {
    driving: 'AMap.Driving',
    walking: 'AMap.Walking',
    riding: 'AMap.Riding'
  }

  AMap.plugin(routeTypeMap[routeType.value], () => {
    const RouteClass = (AMap as any)[routeTypeMap[routeType.value].split('.')[1]]
    currentRoute = new RouteClass({
      map: map,
      panel: 'route-panel'
    })

    currentRoute.search([
      { keyword: routeStart.value },
      { keyword: routeEnd.value }
    ], (status: string, result: any) => {
      if (status === 'complete') {
        const route = result.routes[0]
        routeInfo.value = {
          distance: (route.distance / 1000).toFixed(2),
          duration: Math.ceil(route.time / 60)
        }
        ElMessage.success('路线规划成功')
      } else {
        ElMessage.error('路线规划失败')
      }
    })
  })
}

// 清除路线
const clearRoute = () => {
  if (currentRoute) {
    currentRoute.clear()
    currentRoute = null
  }
  routeInfo.value = null
  ElMessage.success('路线已清除')
}

// 从地图选点
let selectingPoint: 'start' | 'end' | null = null
const setStartFromMap = () => {
  selectingPoint = 'start'
  ElMessage.info('请在地图上点击选择起点')
}

const setEndFromMap = () => {
  selectingPoint = 'end'
  ElMessage.info('请在地图上点击选择终点')
}

// 高德地图配置
const amapKey = ref('')
const amapSecurityConfig = ref('')

// 加载高德地图配置并初始化（带重试机制）
const loadAmapConfig = async (retryCount = 0) => {
  try {
    // 使用参数管理接口获取高德地图配置
    const data = await getParamValues('amap.key,amap.security.config') as Record<string, string>
    if (data) {
      amapKey.value = data['amap.key'] || ''
      amapSecurityConfig.value = data['amap.security.config'] || ''

      if (!amapKey.value) {
        ElMessage.warning('高德地图Key未配置，请在参数管理中设置')
        return
      }

      // 动态加载高德地图API
      const script = document.createElement('script')
      // 如果有安全密钥，需要在URL中添加安全密钥参数
      if (amapSecurityConfig.value) {
        script.src = `https://webapi.amap.com/maps?v=2.0&key=${amapKey.value}&securityConfig=${amapSecurityConfig.value}`
      } else {
        script.src = `https://webapi.amap.com/maps?v=2.0&key=${amapKey.value}`
      }
      script.onload = () => {
        initMap()
      }
      script.onerror = () => {
        ElMessage.error('高德地图API加载失败，请检查Key是否正确')
      }
      document.head.appendChild(script)
    }
  } catch (error) {
    console.error('获取高德地图配置失败:', error)
    // 重试机制：最多重试3次，每次间隔2秒
    if (retryCount < 3) {
      setTimeout(() => {
        loadAmapConfig(retryCount + 1)
      }, 2000)
    } else {
      ElMessage.error('获取高德地图配置失败，请检查网络连接或联系管理员')
    }
  }
}

onMounted(() => {
  loadAmapConfig()
})

onUnmounted(() => {
  if (map) {
    map.destroy()
  }
})
</script>

<style scoped lang="scss">
.page-container {
  padding: 20px;
  background-color: var(--bg-secondary);
  min-height: calc(100vh - 120px);
}

.content-wrapper {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.section-header {
  padding: 20px 24px;
  background: var(--bg-primary);
  border-radius: var(--radius-xl);
  border: 1px solid var(--border-light);
  box-shadow: var(--shadow-sm);
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
  flex-wrap: wrap;
}

.header-main {
  display: flex;
  align-items: center;
  gap: 32px;
  flex: 1;
  flex-wrap: wrap;
}

.title-area {
  display: flex;
  align-items: center;
  gap: 12px;
  
  .title-icon {
    color: var(--color-primary);
  }
  
  .title-text {
    display: flex;
    flex-direction: column;
    gap: 2px;
    
    .main-title {
      font-size: 18px;
      font-weight: 600;
      color: var(--text-primary);
      line-height: 1.3;
    }
    
    .sub-title {
      font-size: 12px;
      color: var(--text-tertiary);
    }
  }
}

.search-area {
  .search-input {
    width: 250px;
  }
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.map-container {
  display: flex;
  gap: 20px;
  height: 600px;

  .amap-container {
    flex: 1;
    border-radius: var(--radius-xl);
    overflow: hidden;
    border: 1px solid var(--border-light);
  }

  .map-controls {
    width: 300px;
    display: flex;
    flex-direction: column;

    .marker-list {
      max-height: 300px;
      overflow-y: auto;

      .marker-item {
        padding: 10px;
        border-bottom: 1px solid var(--border-light);
        cursor: pointer;
        position: relative;
        transition: all 0.3s;

        &:hover {
          background: var(--primary-50);

          .delete-icon {
            opacity: 1;
          }
        }

        .marker-title {
          font-weight: 600;
          color: var(--text-primary);
        }

        .marker-coord {
          font-size: 12px;
          color: var(--text-tertiary);
          margin-top: 4px;
        }

        .delete-icon {
          position: absolute;
          right: 10px;
          top: 50%;
          transform: translateY(-50%);
          opacity: 0;
          transition: opacity 0.3s;
          color: var(--error-500);
          cursor: pointer;
        }
      }
    }
  }
}

.route-card {
  border-radius: var(--radius-xl);
  border: 1px solid var(--border-light);
  box-shadow: var(--shadow-sm);

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .route-info {
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid var(--border-light);
  }
}

@media (max-width: 768px) {
  .section-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .header-main {
    flex-direction: column;
    align-items: flex-start;
    width: 100%;
  }
  
  .search-area {
    width: 100%;
    
    .search-input {
      width: 100%;
    }
  }
  
  .header-actions {
    width: 100%;
    justify-content: flex-end;
  }
  
  .map-container {
    flex-direction: column;
    height: auto;
    
    .amap-container {
      height: 400px;
    }
    
    .map-controls {
      width: 100%;
    }
  }
}
</style>
