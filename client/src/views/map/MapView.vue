<template>
  <div class="map-page">
    <div class="page-header">
      <h3>🗺️ 商丘市农田GIS地图</h3>
      <span class="subtitle">高德卫星地图 — 全部地块与设施农业分布（标注开关在右上角）</span>
    </div>

    <div class="map-area">
      <AmapView
        :markers="mapMarkers"
        :center="[115.656, 34.414]"
        :zoom="11"
        @marker-click="handleMarkerClick"
      />
    </div>

    <!-- 数据统计面板 -->
    <div class="data-panel">
      <div class="panel-card" v-for="stat in statsCards" :key="stat.key">
        <h4>{{ stat.icon }} {{ stat.title }}</h4>
        <div class="panel-count">{{ stat.count }}</div>
        <div class="panel-sub">{{ stat.sub }}</div>
      </div>
    </div>

    <!-- 跳转确认对话框 -->
    <el-dialog v-model="dialogVisible" title="地块详情" width="420px" :close-on-click-modal="true">
      <div v-if="selectedFarmland" class="farmland-preview">
        <div class="fp-row"><span class="fp-label">编码</span><span>{{ selectedFarmland.farmlandCode }}</span></div>
        <div class="fp-row"><span class="fp-label">名称</span><span>{{ selectedFarmland.name }}</span></div>
        <div class="fp-row"><span class="fp-label">面积</span><span>{{ selectedFarmland.areaMu }} 亩</span></div>
        <div class="fp-row"><span class="fp-label">类型</span><span>{{ selectedFarmland.landType }}</span></div>
        <div class="fp-row"><span class="fp-label">土壤</span><span>{{ selectedFarmland.soilType }}</span></div>
        <div class="fp-row"><span class="fp-label">灌溉</span><span>{{ selectedFarmland.irrigation }}</span></div>
        <div class="fp-row"><span class="fp-label">经营主体</span><span>{{ selectedFarmland.owner }}</span></div>
      </div>
      <template #footer>
        <el-button @click="dialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="goFarmlandDetail">📋 查看完整详情</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import AmapView from '@/components/map/AmapView.vue'
import { fetchFacilityAgri } from '@/api/reference'
import request from '@/api/request'

const router = useRouter()
const mapMarkers = ref([])
const dialogVisible = ref(false)
const selectedFarmland = ref(null)

// 地块类型映射
const landTypeLabels = { CULTIVATED: '大田作物', GREENHOUSE: '设施大棚', ORCHARD: '果园', AQUACULTURE: '水产养殖' }
const irrigLabels = { SPRINKLER: '喷灌', DRIP: '滴灌', FLOOD: '漫灌', RAIN_FED: '雨养' }

// 统计卡片数据
const statsCards = computed(() => {
  const farmlands = mapMarkers.value.filter(m => m.group === 'farmland' || m.group === 'greenhouse' || m.group === 'orchard')
  const facilities = mapMarkers.value.filter(m => m.group === 'facility')
  const greenhouses = mapMarkers.value.filter(m => m.group === 'greenhouse')
  const orchards = mapMarkers.value.filter(m => m.group === 'orchard')
  const highStd = farmlands.filter(m => m.isHighStd).length

  return [
    { key: 'total', icon: '🌾', title: '地块总数', count: farmlands.length, sub: '含大田/大棚/果园' },
    { key: 'highstd', icon: '⭐', title: '高标准农田', count: highStd, sub: `占比 ${farmlands.length ? Math.round(highStd / farmlands.length * 100) : 0}%` },
    { key: 'greenhouse', icon: '🏠', title: '设施大棚', count: greenhouses.length, sub: '温室/大棚' },
    { key: 'orchard', icon: '🍎', title: '果园', count: orchards.length, sub: '水果/经济林' },
    { key: 'facility', icon: '🏭', title: '设施农业基地', count: facilities.length, sub: '乡镇级产业基地' },
  ]
})

onMounted(async () => {
  const markers = []

  // 1. 加载农田地块数据
  try {
    const res = await request.get('/farmland/map-markers')
    const farmlands = res.data || []
    farmlands.forEach(f => {
      const group = f.landType === 'GREENHOUSE' ? 'greenhouse'
        : f.landType === 'ORCHARD' ? 'orchard' : 'farmland'
      const highTag = f.isHighStd ? '⭐' : ''
      const landLabel = landTypeLabels[f.landType] || f.landType
      const irrigLabel = irrigLabels[f.irrigationType] || f.irrigationType || '—'

      markers.push({
        lng: f.lng, lat: f.lat,
        name: f.farmlandName,
        label: `${highTag}${landLabel.slice(0, 2)}`,
        color: group === 'greenhouse' ? '#52c41a'
             : group === 'orchard' ? '#fa8c16' : '#1890ff',
        group,
        content: `<b>${f.farmlandName}</b> ${highTag}<br>
                  编码: ${f.farmlandCode}<br>
                  面积: ${f.areaMu}亩 | ${landLabel}<br>
                  土壤: ${f.soilType || '—'} | 灌溉: ${irrigLabel}<br>
                  经营: ${f.ownerName || '—'}`,
        detailUrl: `/farmland/${f.id}`,
        // 传参给跳转用
        id: f.id,
        farmlandCode: f.farmlandCode,
        name: f.farmlandName,
        areaMu: f.areaMu,
        landType: landLabel,
        soilType: f.soilType,
        irrigation: irrigLabel,
        owner: f.ownerName,
        isHighStd: f.isHighStd
      })
    })
  } catch (e) {
    console.warn('农田地块数据加载失败:', e)
  }

  // 2. 加载设施农业基地数据
  try {
    const res = await fetchFacilityAgri()
    const facilities = res.data || []
    facilities.forEach(f => {
      markers.push({
        lng: f.lng, lat: f.lat,
        name: f.district + f.town,
        label: '🏠' + (f.mainCrop || '设施'),
        color: '#eb2f96',
        group: 'facility',
        content: `<b>${f.district}${f.town}</b><br>
                  ${f.mainCrop || '—'} | 大棚: ${f.greenhouseCount || '—'}<br>
                  面积: ${f.areaMu || '—'} | 产值: ${f.annualOutputValue || '—'}<br>
                  ${f.features || ''}`,
        detailUrl: null // 设施农业暂时没有详情页
      })
    })
  } catch (e) {
    console.warn('设施农业数据加载失败:', e)
  }

  mapMarkers.value = markers
})

function handleMarkerClick(item) {
  if (!item.id) return
  selectedFarmland.value = item
  dialogVisible.value = true
}

function goFarmlandDetail() {
  dialogVisible.value = false
  if (selectedFarmland.value?.id) {
    router.push(`/farmland/${selectedFarmland.value.id}`)
  }
}
</script>

<style scoped>
.map-page { display: flex; flex-direction: column; height: calc(100vh - 120px); }
.page-header { margin-bottom: 12px; }
.page-header h3 { margin: 0 0 2px; font-size: 20px; }
.subtitle { color: #999; font-size: 12px; }
.map-area { flex: 1; min-height: 420px; border-radius: 8px; overflow: hidden; box-shadow: 0 2px 8px rgba(0,0,0,.1); }

/* 数据面板 */
.data-panel { display: flex; gap: 10px; margin-top: 10px; flex-wrap: wrap; }
.panel-card {
  background: #fff; padding: 12px 16px; border-radius: 8px; flex: 1; min-width: 130px;
  box-shadow: 0 1px 4px rgba(0,0,0,.06); text-align: center;
}
.panel-card h4 { margin: 0 0 6px; font-size: 13px; color: #666; }
.panel-count { font-size: 28px; font-weight: 700; color: #333; }
.panel-sub { font-size: 11px; color: #999; margin-top: 2px; }

/* 预览对话框 */
.farmland-preview { padding: 4px 0; }
.fp-row { display: flex; margin: 6px 0; font-size: 13px; }
.fp-label { width: 70px; color: #999; flex-shrink: 0; }
</style>
