<template>
  <div class="climate-page">
    <div class="page-header">
      <h3>🌤️ 商丘市天气与气候</h3>
      <span class="subtitle">实时天气 + 历史记录 + 气候参考</span>
    </div>

    <!-- ==================== 实时天气卡片 ==================== -->
    <div class="realtime-section" v-loading="realtimeLoading">
      <div class="section-title">📍 实时天气</div>
      <div class="realtime-cards">
        <el-card class="weather-main-card" :class="weatherCardClass">
          <div class="weather-main">
            <div class="weather-icon">{{ weatherIcon }}</div>
            <div class="weather-info">
              <div class="temp">{{ realtime?.temperature ?? '--' }}<small>°C</small></div>
              <div class="weather-desc">{{ realtime?.weather || '暂无数据' }}</div>
              <div class="update-time" v-if="realtime?.reportTime">
                更新于 {{ formatTime(realtime.reportTime) }}
              </div>
            </div>
          </div>
        </el-card>

        <el-card class="weather-detail-card">
          <div class="detail-grid">
            <div class="detail-item">
              <span class="detail-label">💧 湿度</span>
              <span class="detail-value">{{ realtime?.humidity ?? '--' }}<small>%</small></span>
            </div>
            <div class="detail-item">
              <span class="detail-label">🌬️ 风向</span>
              <span class="detail-value">{{ realtime?.windDirection || '--' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">💨 风力</span>
              <span class="detail-value">{{ realtime?.windPower ? realtime.windPower + '级' : '--' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">🌧️ 降水</span>
              <span class="detail-value">{{ realtime?.rainfall ? realtime.rainfall + 'mm' : '无' }}</span>
            </div>
          </div>
        </el-card>

        <el-card class="weather-action-card">
          <div class="action-info">
            <span>数据源：{{ realtime?.source === 'AMAP' ? '高德天气API' : '本地数据库' }}</span>
          </div>
          <el-button type="primary" @click="refreshWeather" :loading="fetching" size="small">
            刷新天气
          </el-button>
        </el-card>
      </div>
    </div>

    <!-- ==================== 历史天气记录 ==================== -->
    <div class="history-section" v-loading="historyLoading">
      <div class="section-header">
        <span class="section-title">📊 历史天气记录</span>
        <el-radio-group v-model="historyDays" @change="loadHistory" size="small">
          <el-radio-button :value="7">近7天</el-radio-button>
          <el-radio-button :value="14">近14天</el-radio-button>
          <el-radio-button :value="30">近30天</el-radio-button>
        </el-radio-group>
      </div>

      <!-- 天气趋势简图 -->
      <div class="weather-timeline" v-if="historyRecords.length > 0">
        <div
          class="timeline-item"
          v-for="(rec, i) in groupedHistory"
          :key="i"
        >
          <div class="timeline-date">{{ formatDate(rec.reportTime) }}</div>
          <div class="timeline-icon">{{ getWeatherIcon(rec.weather) }}</div>
          <div class="timeline-temp">
            <span class="temp-val">{{ rec.temperature }}°C</span>
          </div>
          <div class="timeline-humi">💧{{ rec.humidity }}%</div>
          <div class="timeline-wind">🌬️{{ rec.windDirection }}{{ rec.windPower }}级</div>
          <div class="timeline-rain" v-if="rec.rainfall">🌧️{{ rec.rainfall }}mm</div>
        </div>
      </div>

      <el-empty v-else description="暂无历史天气记录" :image-size="80" />

      <!-- 详细表格 -->
      <el-table
        :data="historyRecords"
        stripe
        size="small"
        v-if="historyRecords.length > 0"
        style="margin-top: 12px"
      >
        <el-table-column prop="reportTime" label="时间" width="160">
          <template #default="{ row }">{{ formatTime(row.reportTime) }}</template>
        </el-table-column>
        <el-table-column label="天气" width="100">
          <template #default="{ row }">{{ getWeatherIcon(row.weather) }} {{ row.weather }}</template>
        </el-table-column>
        <el-table-column label="温度" width="90">
          <template #default="{ row }">{{ row.temperature }}°C</template>
        </el-table-column>
        <el-table-column label="湿度" width="80">
          <template #default="{ row }">{{ row.humidity }}%</template>
        </el-table-column>
        <el-table-column label="风向" width="80">
          <template #default="{ row }">{{ row.windDirection }}</template>
        </el-table-column>
        <el-table-column label="风力" width="70">
          <template #default="{ row }">{{ row.windPower }}级</template>
        </el-table-column>
        <el-table-column label="降水" width="90">
          <template #default="{ row }">{{ row.rainfall ? row.rainfall + 'mm' : '—' }}</template>
        </el-table-column>
        <el-table-column label="来源" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="row.source === 'AMAP' ? 'success' : 'info'">
              {{ row.source === 'AMAP' ? 'API' : '历史' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- ==================== 气候参考数据 ==================== -->
    <div class="climate-section" v-loading="climateLoading">
      <div class="section-title">📋 商丘市气候参考数据（历史均值）</div>
      <div class="climate-grid">
        <div class="climate-card" v-for="(items, catName) in climateData" :key="catName">
          <div class="card-header">{{ catIcon(catName) }} {{ catName }}</div>
          <table class="data-table">
            <thead><tr><th>指标</th><th>均值</th><th>范围</th><th>说明</th></tr></thead>
            <tbody>
              <tr v-for="item in items" :key="item.id">
                <td class="indicator-name">{{ item.indicatorName }}</td>
                <td class="value-cell">
                  <span class="mean-value" v-if="item.meanValue">{{ item.meanValue }}</span>
                  <span v-else>—</span>
                  <small v-if="item.valueUnit">{{ item.valueUnit }}</small>
                </td>
                <td class="range-cell">
                  <span v-if="item.minValue || item.maxValue">
                    {{ item.minValue || '—' }} ~ {{ item.maxValue || '—' }}
                    <small v-if="item.valueUnit">{{ item.valueUnit }}</small>
                  </span>
                  <span v-else>—</span>
                </td>
                <td class="note-cell">{{ item.notes || item.seasonalDistribution || '—' }}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchWeatherRealtime, fetchWeatherHistory, fetchWeatherFetch } from '@/api/reference'

const realtime = ref(null)
const realtimeLoading = ref(true)
const fetching = ref(false)

const historyRecords = ref([])
const historyDays = ref(7)
const historyLoading = ref(true)

const climateData = ref({})
const climateLoading = ref(true)

// 天气图标映射
function getWeatherIcon(weather) {
  if (!weather) return '🌈'
  const w = weather.toLowerCase()
  if (w.includes('晴')) return '☀️'
  if (w.includes('多云')) return '⛅'
  if (w.includes('阴')) return '☁️'
  if (w.includes('小雨') || w.includes('阵雨')) return '🌦️'
  if (w.includes('中雨')) return '🌧️'
  if (w.includes('大雨') || w.includes('暴雨')) return '⛈️'
  if (w.includes('雷')) return '⚡'
  if (w.includes('雪')) return '❄️'
  if (w.includes('雾') || w.includes('霾')) return '🌫️'
  return '🌈'
}

const weatherIcon = computed(() => getWeatherIcon(realtime.value?.weather))

const weatherCardClass = computed(() => {
  const w = (realtime.value?.weather || '').toLowerCase()
  if (w.includes('晴')) return 'weather-sunny'
  if (w.includes('多云')) return 'weather-cloudy'
  if (w.includes('雨')) return 'weather-rainy'
  if (w.includes('阴')) return 'weather-overcast'
  return ''
})

// 按天分组的历史记录（取每天第一条）
const groupedHistory = computed(() => {
  const seen = new Set()
  return historyRecords.value.filter(r => {
    const day = formatDate(r.reportTime)
    if (seen.has(day)) return false
    seen.add(day)
    return true
  })
})

function formatTime(t) {
  if (!t) return ''
  const d = new Date(t)
  return d.toLocaleString('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

function formatDate(t) {
  if (!t) return ''
  const d = new Date(t)
  return d.toLocaleString('zh-CN', { month: '2-digit', day: '2-digit' })
}

function catIcon(cat) {
  const map = { '温度': '🌡️', '降水': '🌧️', '日照': '☀️', '无霜期': '❄️', '风': '💨', '生长季': '🌱' }
  return map[cat] || '📊'
}

async function loadRealtime() {
  realtimeLoading.value = true
  try {
    const res = await fetchWeatherRealtime()
    if (res.code === 200) realtime.value = res.data
  } finally {
    realtimeLoading.value = false
  }
}

async function loadHistory() {
  historyLoading.value = true
  try {
    const res = await fetchWeatherHistory('商丘市', historyDays.value)
    if (res.code === 200) historyRecords.value = res.data || []
  } finally {
    historyLoading.value = false
  }
}

async function loadClimate() {
  climateLoading.value = true
  try {
    const res = await fetch('/api/v1/weather/climate')
    const json = await res.json()
    if (json.code === 200) {
      const { climateType, ...categories } = json.data
      climateData.value = categories
      climateData.value.climateType = climateType
    }
  } finally {
    climateLoading.value = false
  }
}

async function refreshWeather() {
  fetching.value = true
  try {
    const res = await fetchWeatherFetch()
    if (res.code === 200 && res.data?.temperature) {
      realtime.value = res.data
      // 刷新历史列表
      await loadHistory()
      ElMessage.success('天气数据已刷新')
    } else {
      ElMessage.warning('刷新失败，请检查高德API Key配置')
    }
  } finally {
    fetching.value = false
  }
}

onMounted(async () => {
  await Promise.all([loadRealtime(), loadHistory(), loadClimate()])
})
</script>

<style scoped>
/* 页面头部 */
.page-header { margin-bottom: 16px; }
.page-header h3 { margin: 0 0 4px; font-size: 20px; }
.subtitle { color: #999; font-size: 12px; }

/* 区块标题 */
.section-title { font-size: 15px; font-weight: 600; color: #333; margin-bottom: 12px; }
.section-header {
  display: flex; align-items: center; justify-content: space-between; margin-bottom: 12px;
}

/* ========== 实时天气卡片 ========== */
.realtime-section { margin-bottom: 20px; }
.realtime-cards {
  display: grid; grid-template-columns: 2fr 1.5fr 1fr; gap: 12px;
}

.weather-main-card { min-height: 140px; }
.weather-main-card.weather-sunny { background: linear-gradient(135deg, #fff7e6, #ffe7ba); }
.weather-main-card.weather-cloudy { background: linear-gradient(135deg, #f0f5ff, #d6e4ff); }
.weather-main-card.weather-rainy { background: linear-gradient(135deg, #f0f5ff, #bae0ff); }
.weather-main-card.weather-overcast { background: linear-gradient(135deg, #f5f5f5, #d9d9d9); }

.weather-main { display: flex; align-items: center; gap: 20px; }
.weather-icon { font-size: 56px; line-height: 1; }
.weather-info { flex: 1; }
.temp { font-size: 42px; font-weight: 700; color: #333; line-height: 1.2; }
.temp small { font-size: 20px; font-weight: 400; color: #666; }
.weather-desc { font-size: 16px; color: #666; margin-top: 4px; }
.update-time { font-size: 11px; color: #999; margin-top: 4px; }

/* 详情卡片 */
.weather-detail-card { min-height: 140px; }
.detail-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.detail-item { display: flex; flex-direction: column; gap: 4px; }
.detail-label { font-size: 12px; color: #999; }
.detail-value { font-size: 22px; font-weight: 600; color: #333; }
.detail-value small { font-size: 13px; font-weight: 400; color: #666; }

/* 操作卡片 */
.weather-action-card { min-height: 140px; display: flex; flex-direction: column; justify-content: center; align-items: center; gap: 12px; }
.action-info { font-size: 12px; color: #999; }

/* ========== 历史天气 ========== */
.history-section { margin-bottom: 20px; }

/* 天气时间线 */
.weather-timeline {
  display: flex; overflow-x: auto; gap: 8px; padding: 12px 0;
  background: #fff; border-radius: 8px; margin-bottom: 12px;
}
.timeline-item {
  flex: 0 0 auto; min-width: 100px; text-align: center;
  padding: 8px 12px; border-right: 1px solid #f0f0f0;
}
.timeline-item:last-child { border-right: none; }
.timeline-date { font-size: 12px; color: #999; margin-bottom: 4px; }
.timeline-icon { font-size: 24px; margin-bottom: 4px; }
.timeline-temp { font-weight: 600; font-size: 14px; color: #333; }
.timeline-humi, .timeline-wind, .timeline-rain { font-size: 11px; color: #999; margin-top: 2px; }

/* ========== 气候参考 ========== */
.climate-section { margin-bottom: 20px; }
.climate-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(450px, 1fr)); gap: 16px; }
.climate-card { background: #fff; border-radius: 8px; overflow: hidden; box-shadow: 0 1px 4px rgba(0,0,0,.06); }
.card-header { padding: 10px 16px; font-weight: 600; font-size: 14px; background: #fafafa; border-bottom: 1px solid #f0f0f0; }
.data-table { width: 100%; border-collapse: collapse; font-size: 13px; }
.data-table th { text-align: left; padding: 6px 12px; color: #999; font-weight: 500; background: #fafafa; font-size: 11px; }
.data-table td { padding: 8px 12px; border-bottom: 1px solid #f5f5f5; }
.data-table tbody tr:last-child td { border-bottom: none; }
.indicator-name { color: #333; }
.value-cell { white-space: nowrap; }
.mean-value { font-weight: 700; color: #1890ff; font-size: 15px; }
.value-cell small, .range-cell small { color: #999; font-size: 11px; }
.range-cell { color: #666; font-size: 12px; }
.note-cell { color: #888; font-size: 11px; max-width: 180px; }

/* ========== 响应式 ========== */
@media (max-width: 900px) {
  .realtime-cards { grid-template-columns: 1fr; }
  .climate-grid { grid-template-columns: 1fr; }
}
</style>
