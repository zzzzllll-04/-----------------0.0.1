<template>
  <div class="amap-wrapper">
    <div v-if="!mapReady" class="map-loading">📍 地图加载中...</div>
    <div ref="mapContainer" class="amap-container" :style="{ visibility: mapReady ? 'visible' : 'hidden' }"></div>

    <!-- 图层控制 -->
    <div v-show="mapReady" class="map-controls">
      <button :class="{ active: layerType === 'satellite' }" @click="setSatellite">🛰️ 卫星</button>
      <button :class="{ active: layerType === 'normal' }" @click="setNormal">🗺️ 标准</button>
      <button @click="resetView">📍 复位</button>
    </div>

    <!-- 标注开关面板 -->
    <div v-show="mapReady" class="marker-toggle-panel">
      <div class="toggle-title">📌 标注开关</div>
      <label class="toggle-row" v-for="group in markerGroups" :key="group.key">
        <el-switch
          :model-value="group.visible"
          @update:model-value="(val) => toggleGroup(group.key, val)"
          size="small"
          :active-color="group.color"
        />
        <span class="toggle-label">
          <span class="dot" :style="{ background: group.color }"></span>
          {{ group.label }}
          <em class="toggle-count">({{ group.count }})</em>
        </span>
      </label>
    </div>

    <!-- 图例 -->
    <div v-show="mapReady" class="map-legend">
      <span v-for="g in markerGroups.filter(x => x.visible)" :key="g.key" style="margin-right:10px">
        <span class="dot" :style="{ background: g.color }"></span> {{ g.label }}
      </span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, nextTick, onUnmounted, reactive, computed } from 'vue'

const props = defineProps({
  markers: { type: Array, default: () => [] },
  center: { type: Array, default: () => [115.656, 34.414] },
  zoom: { type: Number, default: 11 }
})

const emit = defineEmits(['marker-click'])

const mapContainer = ref(null)
const layerType = ref('satellite')
const mapReady = ref(false)
let map = null
let markersOnMap = []

// 标注分组状态
const markerGroups = reactive([
  { key: 'farmland', label: '农田地块', color: '#1890ff', visible: true, count: 0 },
  { key: 'greenhouse', label: '设施大棚', color: '#52c41a', visible: true, count: 0 },
  { key: 'orchard', label: '果园', color: '#fa8c16', visible: true, count: 0 },
  { key: 'facility', label: '设施农业基地', color: '#eb2f96', visible: true, count: 0 }
])

// 按分组整理的标记
const groupedMarkers = computed(() => {
  const groups = { farmland: [], greenhouse: [], orchard: [], facility: [] }
  props.markers.forEach(m => {
    const g = m.group || 'farmland'
    if (groups[g]) groups[g].push(m)
  })
  return groups
})

function toggleGroup(key, val) {
  const group = markerGroups.find(g => g.key === key)
  if (group) group.visible = val
  placeMarkers()
}

function waitForAMap() {
  return new Promise((resolve) => {
    if (window.AMap) { resolve(window.AMap); return }
    const check = setInterval(() => {
      if (window.AMap) { clearInterval(check); resolve(window.AMap) }
    }, 200)
  })
}

onMounted(async () => {
  const AMapLib = await waitForAMap()
  await nextTick()

  map = new AMapLib.Map(mapContainer.value, {
    center: props.center,
    zoom: props.zoom,
    viewMode: '2D'
  })

  map.setLayers([new AMapLib.TileLayer.Satellite(), new AMapLib.TileLayer.RoadNet()])
  map.addControl(new AMapLib.Scale({ position: 'LB' }))
  map.addControl(new AMapLib.ToolBar({ position: { top: 10, right: 10 } }))

  mapReady.value = true
  placeMarkers(AMapLib)
})

function placeMarkers(AMapLib) {
  if (!map) return
  AMapLib = AMapLib || window.AMap

  // 清除所有标注
  markersOnMap.forEach(m => {
    if (m.infoWindow) m.infoWindow.close()
    m.setMap(null)
  })
  markersOnMap = []

  // 遍历分组
  Object.entries(groupedMarkers.value).forEach(([key, markers]) => {
    const group = markerGroups.find(g => g.key === key)
    if (!group || !group.visible) return

    markers.forEach(item => {
      if (!item.lng || !item.lat) return

      const opts = {
        position: [item.lng, item.lat],
        title: item.name,
        icon: createMarkerIcon(item.color, item.label, AMapLib)
      }

      const marker = new AMapLib.Marker(opts)
      marker.setMap(map)
      marker._itemData = item

      // 点击弹窗 + 跳转
      if (item.content) {
        marker.on('click', () => {
          const infoWin = new AMapLib.InfoWindow({
            content: `<div style="padding:8px 12px;font-size:13px;line-height:1.7;max-width:260px">
              ${item.content}
              ${item.detailUrl ? `<br><a href="${item.detailUrl}" style="color:#1890ff;font-size:12px;text-decoration:none">📋 查看详情 →</a>` : ''}
            </div>`,
            offset: new AMapLib.Pixel(0, -36)
          })
          infoWin.open(map, marker.getPosition())
          if (item.detailUrl) {
            emit('marker-click', item)
          }
        })
      }

      markersOnMap.push(marker)
    })
  })

  // 更新计数
  Object.entries(groupedMarkers.value).forEach(([key, markers]) => {
    const group = markerGroups.find(g => g.key === key)
    if (group) group.count = markers.length
  })
}

function createMarkerIcon(color, label, AMapLib) {
  // 使用高德默认图标 + label
  if (!label) return undefined
  return new AMapLib.Icon({
    size: new AMapLib.Size(32, 32),
    imageSize: new AMapLib.Size(32, 32),
    image: `data:image/svg+xml,${encodeURIComponent(`<svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" viewBox="0 0 32 32"><circle cx="16" cy="12" r="10" fill="${color}" opacity="0.85" stroke="#fff" stroke-width="2"/><polygon points="16,28 8,18 24,18" fill="${color}" opacity="0.85" stroke="#fff" stroke-width="1.5"/></svg>`)}`
  })
}

function setSatellite() {
  layerType.value = 'satellite'
  map.setLayers([new AMap.TileLayer.Satellite(), new AMap.TileLayer.RoadNet()])
}

function setNormal() {
  layerType.value = 'normal'
  map.setLayers([new AMap.TileLayer()])
}

function resetView() {
  map.setZoomAndCenter(props.zoom, props.center)
}

watch(() => props.markers, () => {
  // 更新分组计数后再渲染
  nextTick(() => placeMarkers())
}, { deep: true })

onUnmounted(() => {
  if (map) { map.destroy(); map = null }
})
</script>

<style scoped>
.amap-wrapper { position: relative; width: 100%; height: 100%; border-radius: 8px; overflow: hidden; }
.amap-container { width: 100%; height: 100%; }
.map-loading {
  display: flex; align-items: center; justify-content: center;
  height: 100%; min-height: 300px; color: #999; font-size: 16px; background: #fafafa;
}

/* 图层控制 */
.map-controls {
  position: absolute; top: 10px; left: 10px; display: flex; gap: 6px; z-index: 100;
}
.map-controls button {
  padding: 5px 14px; border: none; border-radius: 4px;
  background: rgba(0,0,0,0.55); color: #fff; cursor: pointer; font-size: 12px;
}
.map-controls button.active { background: #1890ff; }

/* 标注开关面板 */
.marker-toggle-panel {
  position: absolute; top: 10px; right: 50px; z-index: 100;
  background: rgba(255,255,255,0.95); border-radius: 8px; padding: 10px 14px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.12); min-width: 160px;
}
.toggle-title { font-size: 13px; font-weight: 600; color: #333; margin-bottom: 8px; }
.toggle-row {
  display: flex; align-items: center; gap: 8px; margin: 6px 0;
  cursor: pointer; font-size: 12px;
}
.toggle-label { display: flex; align-items: center; gap: 5px; color: #555; }
.toggle-count { font-style: normal; color: #999; font-size: 11px; }
.dot { width: 8px; height: 8px; border-radius: 50%; display: inline-block; flex-shrink: 0; }

/* 图例 */
.map-legend {
  position: absolute; bottom: 10px; left: 10px;
  background: rgba(255,255,255,0.92); padding: 6px 12px;
  border-radius: 4px; font-size: 12px; z-index: 100; display: flex; gap: 10px;
}
</style>
