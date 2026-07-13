<template>
  <div class="agri-stats">
    <div class="page-header">
      <h3>📈 商丘市农业统计概览</h3>
      <span class="subtitle">数据来源：商丘市统计局 / 国家统计局商丘调查队 / 市农业农村局</span>
    </div>

    <!-- 加载中 -->
    <div v-if="loading" class="loading">加载中...</div>

    <!-- 统计卡片 -->
    <div v-else>
      <div class="stat-cards">
        <div class="stat-card" v-for="(items, catName) in data?.categories" :key="catName">
          <div class="card-header">{{ catName }}</div>
          <div class="card-body">
            <div class="stat-row" v-for="item in items.slice(0, 8)" :key="item.name">
              <span class="stat-name">{{ item.name }}</span>
              <span class="stat-value">
                {{ item.value }} <small>{{ item.unit }}</small>
                <span v-if="item.yoy != null" :class="item.yoy >= 0 ? 'up' : 'down'">
                  {{ item.yoy >= 0 ? '↑' : '↓' }}{{ Math.abs(item.yoy) }}%
                </span>
              </span>
              <span v-if="item.rank" class="stat-rank">全省第{{ item.rank }}位</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 关键亮点 -->
      <div class="highlights">
        <div class="highlight-card green">
          <div class="hl-value">147.05<small>亿斤</small></div>
          <div class="hl-label">2025年粮食总产量</div>
          <div class="hl-desc">连续10年稳定在140亿斤以上</div>
        </div>
        <div class="highlight-card blue">
          <div class="hl-value">1,025<small>万亩</small></div>
          <div class="hl-label">耕地总面积</div>
          <div class="hl-desc">基本农田保有率91%</div>
        </div>
        <div class="highlight-card orange">
          <div class="hl-value">98.92<small>%</small></div>
          <div class="hl-label">耕种收综合机械化率</div>
          <div class="hl-desc">良种覆盖率98%以上</div>
        </div>
        <div class="highlight-card purple">
          <div class="hl-value">20<small>个</small></div>
          <div class="hl-label">国家地理标志保护产品</div>
          <div class="hl-desc">全省排名第二，年产值超170亿元</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { fetchAgriStatsOverview } from '@/api/reference'

const data = ref(null)
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await fetchAgriStatsOverview()
    data.value = res.data
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.page-header { margin-bottom: 20px; }
.page-header h3 { margin: 0; font-size: 20px; }
.subtitle { color: #999; font-size: 12px; }
.stat-cards { display: grid; grid-template-columns: repeat(auto-fill, minmax(420px, 1fr)); gap: 16px; }
.stat-card { background: #fff; border-radius: 8px; box-shadow: 0 1px 4px rgba(0,0,0,.08); overflow: hidden; }
.card-header { background: #fafafa; padding: 10px 16px; font-weight: 600; font-size: 14px; border-bottom: 1px solid #f0f0f0; }
.card-body { padding: 6px 16px; }
.stat-row { display: flex; align-items: center; padding: 8px 0; border-bottom: 1px solid #f5f5f5; font-size: 13px; }
.stat-row:last-child { border-bottom: none; }
.stat-name { flex: 1; color: #666; }
.stat-value { font-weight: 600; margin: 0 8px; }
.stat-value small { font-weight: 400; color: #999; }
.stat-value .up { color: #e74c3c; font-size: 11px; margin-left: 4px; }
.stat-value .down { color: #27ae60; font-size: 11px; margin-left: 4px; }
.stat-rank { color: #1890ff; font-size: 11px; white-space: nowrap; }
.highlights { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-top: 20px; }
.highlight-card { padding: 20px; border-radius: 8px; color: #fff; }
.highlight-card.green { background: linear-gradient(135deg, #52c41a, #389e0d); }
.highlight-card.blue { background: linear-gradient(135deg, #1890ff, #096dd9); }
.highlight-card.orange { background: linear-gradient(135deg, #fa8c16, #d46b08); }
.highlight-card.purple { background: linear-gradient(135deg, #722ed1, #531dab); }
.hl-value { font-size: 28px; font-weight: 700; }
.hl-value small { font-size: 14px; opacity: .8; }
.hl-label { font-size: 14px; margin-top: 6px; opacity: .9; }
.hl-desc { font-size: 12px; margin-top: 4px; opacity: .7; }
.loading { text-align: center; padding: 60px; color: #999; }
@media (max-width: 900px) { .highlights { grid-template-columns: repeat(2, 1fr); } }
</style>
