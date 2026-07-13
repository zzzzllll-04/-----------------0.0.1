<template>
  <div class="crop-varieties">
    <div class="page-header">
      <h3>🌱 作物品种推荐</h3>
      <span class="subtitle">数据来源：河南省农业农村厅品种布局意见(2024-2025) / 商丘市农业农村局</span>
    </div>

    <!-- 筛选 -->
    <div class="filters">
      <button :class="{ active: cropType === '' }" @click="cropType = ''">全部</button>
      <button :class="{ active: cropType === 'WHEAT' }" @click="cropType = 'WHEAT'">🌾 小麦</button>
      <button :class="{ active: cropType === 'CORN' }" @click="cropType = 'CORN'">🌽 玉米</button>
      <select v-model="recommendLevel" class="level-select">
        <option value="">全部级别</option>
        <option value="LEADING">主导品种</option>
        <option value="SUPPORTING">搭配品种</option>
        <option value="DEMO">示范品种</option>
      </select>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <!-- 品种列表 -->
    <div v-else class="variety-grid">
      <div class="variety-card" v-for="v in filteredVarieties" :key="v.id">
        <div class="card-top">
          <span class="level-badge" :class="v.recommendLevel">{{ levelLabel(v.recommendLevel) }}</span>
          <span class="crop-tag">{{ v.cropType === 'WHEAT' ? '🌾' : '🌽' }}</span>
        </div>
        <h4>{{ v.varietyName }}</h4>
        <p class="type-info" v-if="v.varietyType">{{ v.varietyType }}</p>
        <div class="info-row" v-if="v.provinceAreaLevel">
          <span>📊 推广面积：</span>{{ v.provinceAreaLevel }}
        </div>
        <div class="info-row" v-if="v.applicableRegion">
          <span>📍 适用区域：</span>{{ v.applicableRegion }}
        </div>
        <div class="info-row" v-if="v.recommendedDistricts">
          <span>🏘️ 推荐区县：</span>{{ v.recommendedDistricts }}
        </div>
        <p class="features" v-if="v.features">{{ v.features }}</p>
      </div>
      <div v-if="filteredVarieties.length === 0" class="empty">暂无数据</div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { fetchCropVarieties } from '@/api/reference'

const varieties = ref([])
const loading = ref(true)
const cropType = ref('')
const recommendLevel = ref('')

const filteredVarieties = computed(() => {
  let list = varieties.value
  if (cropType.value) list = list.filter(v => v.cropType === cropType.value)
  if (recommendLevel.value) list = list.filter(v => v.recommendLevel === recommendLevel.value)
  return list
})

function levelLabel(level) {
  const map = { LEADING: '主导', SUPPORTING: '搭配', DEMO: '示范', LATE: '晚茬' }
  return map[level] || level
}

onMounted(async () => {
  try {
    const res = await fetchCropVarieties()
    varieties.value = res.data || []
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.page-header { margin-bottom: 16px; }
.page-header h3 { margin: 0 0 4px; font-size: 20px; }
.subtitle { color: #999; font-size: 12px; }
.filters { display: flex; gap: 8px; margin-bottom: 20px; align-items: center; }
.filters button { padding: 6px 16px; border: 1px solid #d9d9d9; border-radius: 4px; background: #fff; cursor: pointer; font-size: 13px; }
.filters button.active { background: #1890ff; color: #fff; border-color: #1890ff; }
.level-select { padding: 6px 12px; border: 1px solid #d9d9d9; border-radius: 4px; font-size: 13px; margin-left: auto; }
.variety-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 16px; }
.variety-card { background: #fff; border-radius: 8px; padding: 16px; box-shadow: 0 1px 4px rgba(0,0,0,.08); }
.card-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.level-badge { font-size: 11px; padding: 2px 8px; border-radius: 3px; color: #fff; }
.level-badge.LEADING { background: #e74c3c; }
.level-badge.SUPPORTING { background: #fa8c16; }
.level-badge.DEMO { background: #722ed1; }
.level-badge.LATE { background: #999; }
.crop-tag { font-size: 20px; }
.variety-card h4 { margin: 0 0 4px; font-size: 16px; }
.type-info { color: #666; font-size: 12px; margin: 0 0 8px; }
.info-row { font-size: 12px; color: #888; margin: 2px 0; }
.info-row span { color: #666; }
.features { font-size: 12px; color: #555; margin: 8px 0 0; padding-top: 8px; border-top: 1px solid #f0f0f0; }
.loading, .empty { text-align: center; padding: 60px; color: #999; }
</style>
