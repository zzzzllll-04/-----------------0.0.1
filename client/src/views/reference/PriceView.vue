<template>
  <div class="price-page">
    <div class="page-header">
      <h3>💰 农产品价格参考</h3>
      <span class="subtitle">数据来源：国家发改委 / 河南省粮食和物资储备局 / 国家粮油信息中心</span>
    </div>

    <!-- 筛选 -->
    <div class="filters">
      <button :class="{ active: !priceType }" @click="priceType = ''">全部价格</button>
      <button :class="{ active: priceType === 'MIN_PURCHASE' }" @click="priceType = 'MIN_PURCHASE'">📋 最低收购价</button>
      <button :class="{ active: priceType === 'MARKET' }" @click="priceType = 'MARKET'">📈 市场参考价</button>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else class="price-grid">
      <div class="price-card" v-for="p in filteredPrices" :key="p.id" :class="p.priceType === 'MIN_PURCHASE' ? 'min-card' : 'market-card'">
        <div class="card-top">
          <span class="type-badge" :class="p.priceType">{{ p.priceType === 'MIN_PURCHASE' ? '最低收购价' : '市场参考' }}</span>
          <span class="crop-icon">{{ cropIcon(p.cropType) }}</span>
        </div>
        <h4>{{ p.cropName }}</h4>
        <div class="price-value">
          <span class="amount">{{ p.price }}</span>
          <small>元/斤</small>
          <span v-if="p.trend === 'UP'" class="trend up">↑</span>
          <span v-if="p.trend === 'DOWN'" class="trend down">↓</span>
          <span v-if="p.trend === 'STABLE'" class="trend stable">→</span>
        </div>
        <p v-if="p.grade" class="grade">{{ p.grade }}</p>
        <p class="year">{{ p.priceYear }}</p>
        <p class="notes" v-if="p.notes">{{ p.notes }}</p>
      </div>
      <div v-if="filteredPrices.length === 0" class="empty">暂无数据</div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'

const prices = ref([])
const loading = ref(true)
const priceType = ref('')

const filteredPrices = computed(() => {
  if (!priceType.value) return prices.value
  return prices.value.filter(p => p.priceType === priceType.value)
})

function cropIcon(type) {
  const map = { WHEAT: '🌾', CORN: '🌽', SOYBEAN: '🫘', PEANUT: '🥜', RICE: '🍚' }
  return map[type] || '📦'
}

onMounted(async () => {
  try {
    const res = await fetch('/api/v1/reference/crop-prices')
    const json = await res.json()
    prices.value = json.data || []
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.page-header { margin-bottom: 16px; }
.page-header h3 { margin: 0 0 4px; font-size: 20px; }
.subtitle { color: #999; font-size: 12px; }
.filters { display: flex; gap: 8px; margin-bottom: 20px; }
.filters button { padding: 6px 16px; border: 1px solid #d9d9d9; border-radius: 4px; background: #fff; cursor: pointer; font-size: 13px; }
.filters button.active { background: #fa8c16; color: #fff; border-color: #fa8c16; }
.price-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(200px, 1fr)); gap: 14px; }
.price-card { background: #fff; border-radius: 8px; padding: 16px; box-shadow: 0 1px 4px rgba(0,0,0,.08); border-top: 3px solid #1890ff; }
.price-card.min-card { border-top-color: #e74c3c; }
.price-card.market-card { border-top-color: #fa8c16; }
.card-top { display: flex; justify-content: space-between; margin-bottom: 6px; }
.type-badge { font-size: 10px; padding: 1px 6px; border-radius: 3px; color: #fff; }
.type-badge.MIN_PURCHASE { background: #e74c3c; }
.type-badge.MARKET { background: #fa8c16; }
.crop-icon { font-size: 22px; }
.price-card h4 { margin: 4px 0; font-size: 15px; }
.price-value { margin: 6px 0; }
.amount { font-size: 26px; font-weight: 700; color: #e74c3c; }
.amount + small { font-size: 12px; color: #999; margin-left: 2px; }
.trend { margin-left: 6px; font-weight: bold; }
.trend.up { color: #e74c3c; }
.trend.down { color: #27ae60; }
.trend.stable { color: #999; }
.grade { font-size: 12px; color: #666; margin: 2px 0; }
.year { font-size: 11px; color: #999; }
.notes { font-size: 11px; color: #888; margin-top: 4px; }
.loading, .empty { text-align: center; padding: 60px; color: #999; }
</style>
