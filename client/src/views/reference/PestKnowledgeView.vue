<template>
  <div class="pest-knowledge">
    <div class="page-header">
      <h3>🐛 病虫害知识库</h3>
      <span class="subtitle">数据来源：商丘市农林科学院 / 市农业农村局 / 全国农技中心 / 中国农药信息网</span>
    </div>

    <!-- 搜索与筛选 -->
    <div class="filters">
      <input v-model="keyword" placeholder="搜索病虫害名称..." class="search-input" @input="doSearch" />
      <button :class="{ active: !pestType }" @click="pestType = ''">全部</button>
      <button :class="{ active: pestType === 'DISEASE' }" @click="pestType = 'DISEASE'">🦠 病害</button>
      <button :class="{ active: pestType === 'INSECT' }" @click="pestType = 'INSECT'">🐜 虫害</button>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <!-- 知识卡片列表 -->
    <div v-else class="knowledge-list">
      <div class="knowledge-card" v-for="k in filteredKnowledge" :key="k.id" @click="toggleExpand(k.id)">
        <div class="card-header">
          <span class="type-badge" :class="k.pestType">{{ k.pestType === 'DISEASE' ? '病害' : '虫害' }}</span>
          <h4>{{ k.pestName }}</h4>
          <span class="sci-name" v-if="k.scientificName">{{ k.scientificName }}</span>
          <span class="expand-icon">{{ expanded === k.id ? '▼' : '▶' }}</span>
        </div>

        <!-- 展开详情 -->
        <div class="card-detail" v-if="expanded === k.id">
          <div class="detail-grid">
            <div class="detail-item" v-if="k.affectedCrops">
              <span class="label">🌾 危害作物：</span>{{ k.affectedCrops }}
            </div>
            <div class="detail-item" v-if="k.symptom">
              <span class="label">🔍 症状表现：</span>{{ k.symptom }}
            </div>
            <div class="detail-item" v-if="k.occurrenceRule">
              <span class="label">📅 发生规律：</span>{{ k.occurrenceRule }}
            </div>
            <div class="detail-item" v-if="k.controlMethod">
              <span class="label">🛡️ 防治方法：</span>{{ k.controlMethod }}
            </div>
            <div class="detail-item highlight" v-if="k.recommendedPesticide">
              <span class="label">💊 推荐药剂：</span>{{ k.recommendedPesticide }}
            </div>
            <div class="detail-meta">
              <span v-if="k.safetyInterval">安全间隔期：{{ k.safetyInterval }}天</span>
              <span v-if="k.severityIndex">危害指数：{{ '⭐'.repeat(k.severityIndex) }}</span>
            </div>
          </div>
        </div>
      </div>
      <div v-if="filteredKnowledge.length === 0" class="empty">未找到匹配的病虫害信息</div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { fetchPestKnowledge } from '@/api/reference'

const knowledge = ref([])
const loading = ref(true)
const pestType = ref('')
const keyword = ref('')
const expanded = ref(null)

const filteredKnowledge = computed(() => {
  let list = knowledge.value
  if (pestType.value) list = list.filter(k => k.pestType === pestType.value)
  return list
})

function toggleExpand(id) {
  expanded.value = expanded.value === id ? null : id
}

async function doSearch() {
  loading.value = true
  try {
    const res = await fetchPestKnowledge(null, keyword.value || null)
    knowledge.value = res.data || []
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  try {
    const res = await fetchPestKnowledge()
    knowledge.value = res.data || []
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
.search-input { flex: 1; max-width: 300px; padding: 6px 12px; border: 1px solid #d9d9d9; border-radius: 4px; font-size: 13px; }
.filters button { padding: 6px 16px; border: 1px solid #d9d9d9; border-radius: 4px; background: #fff; cursor: pointer; font-size: 13px; }
.filters button.active { background: #52c41a; color: #fff; border-color: #52c41a; }
.knowledge-list { display: flex; flex-direction: column; gap: 10px; }
.knowledge-card { background: #fff; border-radius: 8px; padding: 14px 18px; box-shadow: 0 1px 4px rgba(0,0,0,.06); cursor: pointer; transition: box-shadow .2s; }
.knowledge-card:hover { box-shadow: 0 2px 8px rgba(0,0,0,.12); }
.card-header { display: flex; align-items: center; gap: 10px; }
.type-badge { font-size: 11px; padding: 2px 8px; border-radius: 3px; color: #fff; }
.type-badge.DISEASE { background: #e74c3c; }
.type-badge.INSECT { background: #fa8c16; }
.card-header h4 { margin: 0; font-size: 15px; }
.sci-name { color: #999; font-size: 12px; font-style: italic; }
.expand-icon { margin-left: auto; font-size: 12px; color: #bbb; }
.card-detail { margin-top: 12px; padding-top: 12px; border-top: 1px solid #f0f0f0; }
.detail-grid { display: flex; flex-direction: column; gap: 6px; }
.detail-item { font-size: 13px; color: #555; line-height: 1.6; }
.detail-item .label { font-weight: 600; color: #333; }
.detail-item.highlight { background: #fff7e6; padding: 8px; border-radius: 4px; border-left: 3px solid #fa8c16; }
.detail-meta { display: flex; gap: 16px; font-size: 12px; color: #999; margin-top: 4px; }
.loading, .empty { text-align: center; padding: 60px; color: #999; }
</style>
