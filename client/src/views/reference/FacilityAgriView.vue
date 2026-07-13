<template>
  <div class="facility-page">
    <div class="page-header">
      <h3>🏠 设施农业概览</h3>
      <span class="subtitle">{{ stats?.cityOverview }}</span>
    </div>

    <!-- 筛选 -->
    <div class="filters">
      <button :class="{ active: !district }" @click="district = ''">全部区县</button>
      <button v-for="d in districts" :key="d" :class="{ active: district === d }" @click="district = d">{{ d }}</button>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else class="facility-grid">
      <div class="facility-card" v-for="f in filteredFacilities" :key="f.id">
        <div class="card-header">
          <span class="district-tag">{{ f.district }}</span>
          <span class="town-name">{{ f.town }}</span>
        </div>
        <div class="card-body">
          <div class="info-row" v-if="f.mainCrop">
            <span class="label">🌱 主要作物</span>
            <span class="value crop">{{ f.mainCrop }}</span>
          </div>
          <div class="info-row" v-if="f.greenhouseCount">
            <span class="label">🏗️ 大棚规模</span>
            <span class="value">{{ f.greenhouseCount }}</span>
          </div>
          <div class="info-row" v-if="f.areaMu">
            <span class="label">📐 种植面积</span>
            <span class="value">{{ f.areaMu }}</span>
          </div>
          <div class="info-row" v-if="f.annualOutputValue">
            <span class="label">💰 年产值</span>
            <span class="value highlight">{{ f.annualOutputValue }}</span>
          </div>
          <div class="info-row" v-if="f.employment">
            <span class="label">👥 带动就业</span>
            <span class="value">{{ f.employment }}</span>
          </div>
          <p class="features" v-if="f.features">{{ f.features }}</p>
        </div>
      </div>
      <div v-if="filteredFacilities.length === 0" class="empty">暂无数据</div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { fetchFacilityAgri } from '@/api/reference'

const facilities = ref([])
const loading = ref(true)
const district = ref('')
const stats = ref(null)

const districts = computed(() => [...new Set(facilities.value.map(f => f.district))].sort())
const filteredFacilities = computed(() => {
  if (!district.value) return facilities.value
  return facilities.value.filter(f => f.district === district.value)
})

onMounted(async () => {
  try {
    const [facRes, statsRes] = await Promise.all([
      fetchFacilityAgri(),
      fetch('/api/v1/reference/facility-agri/stats').then(r => r.json())
    ])
    facilities.value = facRes.data || []
    stats.value = statsRes.data || null
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.page-header { margin-bottom: 16px; }
.page-header h3 { margin: 0 0 4px; font-size: 20px; }
.subtitle { color: #999; font-size: 12px; }
.filters { display: flex; gap: 6px; margin-bottom: 20px; flex-wrap: wrap; }
.filters button { padding: 4px 14px; border: 1px solid #d9d9d9; border-radius: 3px; background: #fff; cursor: pointer; font-size: 12px; }
.filters button.active { background: #52c41a; color: #fff; border-color: #52c41a; }
.facility-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(320px, 1fr)); gap: 14px; }
.facility-card { background: #fff; border-radius: 8px; overflow: hidden; box-shadow: 0 1px 4px rgba(0,0,0,.08); border-left: 4px solid #52c41a; }
.card-header { display: flex; align-items: center; gap: 10px; padding: 12px 16px; background: #f6ffed; border-bottom: 1px solid #f0f0f0; }
.district-tag { font-size: 11px; padding: 2px 8px; background: #52c41a; color: #fff; border-radius: 3px; }
.town-name { font-weight: 600; font-size: 14px; }
.card-body { padding: 12px 16px; }
.info-row { display: flex; justify-content: space-between; padding: 4px 0; font-size: 13px; border-bottom: 1px solid #fafafa; }
.info-row:last-child { border-bottom: none; }
.label { color: #888; }
.value { font-weight: 500; }
.value.crop { color: #1890ff; font-weight: 600; }
.value.highlight { color: #e74c3c; font-weight: 600; }
.features { font-size: 12px; color: #666; margin: 8px 0 0; padding-top: 8px; border-top: 1px solid #f0f0f0; }
.loading, .empty { text-align: center; padding: 60px; color: #999; }
</style>
