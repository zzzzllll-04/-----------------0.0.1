<template>
  <div class="geo-products">
    <div class="page-header">
      <h3>🏅 商丘市地理标志农产品</h3>
      <span class="subtitle">全市共20个国家地理标志保护产品，97个省级以上知名农业品牌，全省排名第二</span>
    </div>

    <!-- 筛选 -->
    <div class="filters">
      <button :class="{ active: !county }" @click="county = ''">全部区县</button>
      <button v-for="c in counties" :key="c" :class="{ active: county === c }" @click="county = c">{{ c }}</button>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <!-- 产品卡片 -->
    <div v-else class="product-grid">
      <div class="product-card" v-for="p in filteredProducts" :key="p.id">
        <div class="card-badge" :class="p.certificationLevel">
          {{ levelLabel(p.certificationLevel) }}
        </div>
        <h4>{{ p.productName }}</h4>
        <div class="meta">
          <span class="tag">{{ p.county }}</span>
          <span class="tag">{{ p.category }}</span>
        </div>
        <p class="brand-level" v-if="p.brandLevelDesc">{{ p.brandLevelDesc }}</p>
        <p class="features" v-if="p.features">{{ p.features }}</p>
        <div class="footer-info" v-if="p.isNatlAdvantageZone">
          ⭐ 中国特色农产品优势区
        </div>
      </div>
      <div v-if="filteredProducts.length === 0" class="empty">暂无数据</div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { fetchGeoProducts } from '@/api/reference'

const products = ref([])
const loading = ref(true)
const county = ref('')

const counties = computed(() => [...new Set(products.value.map(p => p.county))].sort())

const filteredProducts = computed(() => {
  if (!county.value) return products.value
  return products.value.filter(p => p.county === county.value)
})

function levelLabel(level) {
  const map = {
    NATIONAL_BRAND: '中国农业品牌',
    GEOGRAPHICAL_INDICATION: '地理标志',
    WELL_KNOWN: '知名品牌'
  }
  return map[level] || level
}

onMounted(async () => {
  try {
    const res = await fetchGeoProducts()
    products.value = res.data || []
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
.filters button.active { background: #722ed1; color: #fff; border-color: #722ed1; }
.product-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 14px; }
.product-card { background: #fff; border-radius: 8px; padding: 16px; box-shadow: 0 1px 4px rgba(0,0,0,.08); position: relative; }
.card-badge { position: absolute; top: 12px; right: 12px; font-size: 10px; padding: 2px 8px; border-radius: 3px; color: #fff; }
.card-badge.NATIONAL_BRAND { background: #e74c3c; }
.card-badge.GEOGRAPHICAL_INDICATION { background: #1890ff; }
.card-badge.WELL_KNOWN { background: #fa8c16; }
.product-card h4 { margin: 0 80px 8px 0; font-size: 16px; }
.meta { display: flex; gap: 6px; margin-bottom: 6px; }
.tag { font-size: 11px; padding: 2px 8px; background: #f0f0f0; border-radius: 3px; color: #666; }
.brand-level { font-size: 12px; color: #fa8c16; margin: 4px 0; }
.features { font-size: 12px; color: #555; margin: 6px 0 0; }
.footer-info { font-size: 12px; color: #e74c3c; margin-top: 8px; padding-top: 8px; border-top: 1px solid #f0f0f0; }
.loading, .empty { text-align: center; padding: 60px; color: #999; }
</style>
