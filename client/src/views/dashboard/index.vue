<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getDashboardStats } from '@/api/dashboard'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { BarChart, PieChart, LineChart, GaugeChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent, GraphicComponent } from 'echarts/components'

use([CanvasRenderer, BarChart, PieChart, LineChart, GaugeChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent, GraphicComponent])

const router = useRouter()
const userStore = useUserStore()
const stats = ref({})
const loading = ref(true)
const currentTime = ref('')
const recentAlerts = ref([])

let timer = null

onMounted(async () => {
  if (!userStore.userInfo) await userStore.fetchCurrentUser()
  try {
    const res = await getDashboardStats()
    stats.value = res.data || {}
  } finally { loading.value = false }

  // 加载最近告警
  try {
    const alertRes = await fetch('/api/v1/dashboard/alerts/recent')
    const json = await alertRes.json()
    recentAlerts.value = json.data || []
  } catch { /* ignore */ }

  updateTime()
  timer = setInterval(updateTime, 1000)
})

onUnmounted(() => { if (timer) clearInterval(timer) })

function updateTime() {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', { hour12: false })
}

// ---- 导航跳转 ----
function goTo(path) { router.push(path) }

const quickActions = [
  { label: '农田管理', icon: '🌾', path: '/farmland', desc: '查看全部地块' },
  { label: '设备管理', icon: '📡', path: '/iot/device', desc: '物联网设备监控' },
  { label: '农事任务', icon: '📋', path: '/farming', desc: '任务安排与跟踪' },
  { label: '病虫害', icon: '🐛', path: '/pest', desc: '监测与预警' },
  { label: 'GIS地图', icon: '🗺️', path: '/map', desc: '地块分布地图' },
  { label: 'AI助手', icon: '🤖', path: '/ai/assistant', desc: '智能农技问答' },
]

// 统计卡片（带跳转）
const statCards = computed(() => [
  { label: '农田总面积', value: (stats.value.totalAreaMu || 0).toLocaleString() + ' 亩', icon: '🌾', color: 'linear-gradient(135deg, #67c23a, #85ce61)', path: '/farmland' },
  { label: '地块总数', value: stats.value.farmlandCount + ' 块', icon: '🗺️', color: 'linear-gradient(135deg, #409eff, #66b1ff)', path: '/farmland' },
  { label: '在线设备', value: stats.value.onlineDevices + ' / ' + stats.value.deviceCount, icon: '📡', color: 'linear-gradient(135deg, #36cfc9, #87e8de)', path: '/iot/device' },
  { label: '未解决告警', value: stats.value.unresolvedAlerts + ' 条', icon: '⚠️', color: stats.value.unresolvedAlerts > 0 ? 'linear-gradient(135deg, #e6a23c, #ebb563)' : 'linear-gradient(135deg, #909399, #b4b4b4)', path: '/iot/device' },
  { label: '注册用户', value: stats.value.userCount + ' 人', icon: '👥', color: 'linear-gradient(135deg, #9b59b6, #c39bd3)', path: '/system/user' },
  { label: '待办任务', value: stats.value.pendingTasks + ' 项', icon: '📋', color: 'linear-gradient(135deg, #e74c3c, #f1948a)', path: '/farming' },
])

// ---- 图表配置 ----

const landTypeOption = computed(() => {
  const dist = stats.value.landTypeDistribution || {}
  const map = { CULTIVATED: '大田作物', GREENHOUSE: '设施大棚', ORCHARD: '果园' }
  const data = Object.entries(dist).map(([k, v]) => ({ name: map[k] || k, value: v }))
  return {
    tooltip: { trigger: 'item', formatter: '{b}: {c} 块 ({d}%)' },
    legend: { bottom: '0%', textStyle: { color: '#ccc' } },
    series: [{
      type: 'pie', radius: ['45%', '70%'], center: ['50%', '45%'],
      label: { color: '#ccc' },
      data: data.length > 0 ? data : [{ name: '暂无数据', value: 1 }],
      emphasis: { itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0,0,0,0.5)' } }
    }]
  }
})

const deviceTypeOption = computed(() => {
  const dist = stats.value.deviceTypeDistribution || {}
  const map = { SOIL_SENSOR: '土壤传感器', WEATHER_STATION: '气象站', CAMERA: '虫情监测', PUMP: '水泵', FERTIGATION: '水肥一体', GREENHOUSE_CTRL: '大棚控制', SPORAD_CAPTURE: '孢子捕捉', WATER_LEVEL: '水位监测' }
  return {
    tooltip: { trigger: 'item', formatter: '{b}: {c} 台 ({d}%)' },
    legend: { bottom: '0%', textStyle: { color: '#ccc' }, type: 'scroll' },
    series: [{
      type: 'pie', radius: ['45%', '70%'], center: ['50%', '45%'],
      label: { color: '#ccc', formatter: '{b}\n{d}%' },
      data: Object.entries(dist).map(([k, v]) => ({ name: map[k] || k, value: v }))
    }]
  }
})

const districtBarOption = computed(() => {
  const list = stats.value.districtStats || []
  return {
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: list.map(d => d.name), axisLabel: { color: '#ccc', rotate: 30 } },
    yAxis: { type: 'value', name: '面积(亩)', axisLabel: { color: '#ccc' } },
    series: [
      { name: '农田面积', type: 'bar', data: list.map(d => Math.round(d.area || 0)), itemStyle: { borderRadius: [4, 4, 0, 0], color: '#67c23a' }, barWidth: '50%' },
      { name: '地块数量', type: 'bar', data: list.map(d => d.count || 0), itemStyle: { borderRadius: [4, 4, 0, 0], color: '#409eff' }, barWidth: '50%' }
    ],
    legend: { textStyle: { color: '#ccc' } },
    grid: { top: 30, right: 20, bottom: 50, left: 60 }
  }
})

const monthlyTaskOption = computed(() => {
  const list = stats.value.monthlyTasks || []
  return {
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: list.map(d => d.month), axisLabel: { color: '#ccc' } },
    yAxis: { type: 'value', axisLabel: { color: '#ccc' } },
    series: [
      { name: '已完成', type: 'line', data: list.map(d => d.completed), smooth: true, lineStyle: { color: '#67c23a' }, itemStyle: { color: '#67c23a' } },
      { name: '待执行', type: 'line', data: list.map(d => d.pending), smooth: true, lineStyle: { color: '#e6a23c' }, itemStyle: { color: '#e6a23c' } }
    ],
    legend: { textStyle: { color: '#ccc' } },
    grid: { top: 30, right: 20, bottom: 30, left: 50 }
  }
})

const severityOption = computed(() => {
  const dist = stats.value.severityDistribution || {}
  const map = { LOW: '轻度', MEDIUM: '中度', HIGH: '重度', CRITICAL: '严重' }
  const colors = { LOW: '#67c23a', MEDIUM: '#e6a23c', HIGH: '#f56c6c', CRITICAL: '#f00' }
  return {
    tooltip: { trigger: 'item', formatter: '{b}: {c} 次 ({d}%)' },
    series: [{
      type: 'pie', radius: '70%', center: ['50%', '50%'],
      label: { color: '#ccc' },
      data: Object.entries(dist).map(([k, v]) => ({ name: map[k] || k, value: v, itemStyle: { color: colors[k] || '#999' } })),
    }]
  }
})

// ---- 图表点击事件 ----
function onDistrictClick(params) {
  const list = stats.value.districtStats || []
  const item = list[params.dataIndex]
  if (item?.code) {
    router.push({ path: '/farmland', query: { districtCode: item.code } })
  }
}
function onLandTypeClick(params) {
  const typeMap = { '大田作物': 'CULTIVATED', '设施大棚': 'GREENHOUSE', '果园': 'ORCHARD' }
  const lt = typeMap[params.name]
  if (lt) router.push({ path: '/farmland', query: { landType: lt } })
}
</script>

<template>
  <div class="dashboard" v-loading="loading">
    <!-- 顶部标题栏 -->
    <div class="dash-header">
      <div class="header-left">
        <h1>🌾 商丘市智能农田管理平台</h1>
        <span class="subtitle">Shangqiu Smart Farmland Management</span>
      </div>
      <div class="header-right">
        <div class="datetime">{{ currentTime }}</div>
        <el-tag type="success" size="large" effect="dark">系统运行中</el-tag>
      </div>
    </div>

    <!-- 快捷操作栏 -->
    <div class="quick-actions">
      <div
        v-for="act in quickActions"
        :key="act.path"
        class="action-chip"
        @click="goTo(act.path)"
      >
        <span class="action-icon">{{ act.icon }}</span>
        <span class="action-label">{{ act.label }}</span>
        <span class="action-desc">{{ act.desc }}</span>
      </div>
    </div>

    <!-- 核心指标卡片 -->
    <el-row :gutter="16" class="stat-cards">
      <el-col :xs="12" :sm="8" :md="4" v-for="card in statCards" :key="card.label">
        <div class="stat-card clickable" :style="{ background: card.color }" @click="goTo(card.path)">
          <div class="stat-icon">{{ card.icon }}</div>
          <div class="stat-info">
            <div class="stat-value">{{ card.value }}</div>
            <div class="stat-label">{{ card.label }}</div>
          </div>
          <div class="stat-arrow">›</div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="16" style="margin-top:16px">
      <!-- 区县农田分布（柱状图 — 可点击跳转） -->
      <el-col :xs="24" :lg="14">
        <div class="chart-card">
          <div class="chart-title">
            📊 商丘市区县农田分布
            <span class="chart-hint">点击柱体查看该区县地块</span>
          </div>
          <v-chart :option="districtBarOption" autoresize style="height:320px"
            @click="onDistrictClick" />
        </div>
      </el-col>

      <!-- 土地类型分布（饼图 — 可点击跳转） -->
      <el-col :xs="12" :lg="5">
        <div class="chart-card">
          <div class="chart-title">
            🥧 土地类型分布
            <span class="chart-hint">点击扇区筛选</span>
          </div>
          <v-chart :option="landTypeOption" autoresize style="height:320px"
            @click="onLandTypeClick" />
        </div>
      </el-col>

      <!-- 病虫害严重程度 -->
      <el-col :xs="12" :lg="5">
        <div class="chart-card">
          <div class="chart-title">🦗 病虫害程度</div>
          <v-chart :option="severityOption" autoresize style="height:320px" />
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top:16px">
      <!-- 月度农事趋势 -->
      <el-col :xs="24" :lg="14">
        <div class="chart-card">
          <div class="chart-title">📈 月度农事任务趋势</div>
          <v-chart :option="monthlyTaskOption" autoresize style="height:280px" />
        </div>
      </el-col>

      <!-- 设备类型分布 + 最近告警 -->
      <el-col :xs="24" :lg="10">
        <div class="chart-card">
          <div class="chart-title">📡 设备类型分布</div>
          <v-chart :option="deviceTypeOption" autoresize style="height:280px" />
        </div>
      </el-col>
    </el-row>

    <!-- 最近告警 + 底部信息 -->
    <el-row :gutter="16" style="margin-top:16px">
      <el-col :xs="24" :lg="16">
        <div class="chart-card">
          <div class="chart-title">
            ⚠️ 最近告警
            <el-button text size="small" style="float:right;color:#409eff" @click="goTo('/iot/device')">
              查看全部 →
            </el-button>
          </div>
          <div v-if="recentAlerts.length === 0" style="color:#999;text-align:center;padding:20px">
            🎉 暂无未解决告警
          </div>
          <div v-else class="alert-list">
            <div v-for="a in recentAlerts.slice(0, 6)" :key="a.id" class="alert-item"
              @click="goTo('/iot/device')">
              <el-tag :type="a.level === 'ERROR' ? 'danger' : a.level === 'WARNING' ? 'warning' : 'info'"
                size="small" effect="dark">{{ a.level }}</el-tag>
              <span class="alert-msg">{{ a.message }}</span>
              <span class="alert-time">{{ a.time?.substring(5, 16) }}</span>
            </div>
          </div>
        </div>
      </el-col>

      <el-col :xs="24" :lg="8">
        <div class="chart-card" style="text-align:center;padding:20px">
          <div style="font-size:40px;margin-bottom:8px">🌾</div>
          <div style="color:#ccc;font-size:14px;margin-bottom:12px">商丘市农业农村局</div>
          <div style="color:#999;font-size:12px;line-height:1.8">
            智能农田管理系统 v1.0<br>
            当前登录：{{ userStore.realName }}（{{ userStore.username }}）<br>
            覆盖2区6县1市 · 52个地块 · 204台设备
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.dashboard {
  max-width: 1600px;
  color: #eee;
  margin: -20px;
  padding: 20px;
  min-height: calc(100vh - 60px);
  background: #0f0f23;
}

.dash-header {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 12px; padding: 12px 0;
}
.dash-header h1 { font-size: 24px; color: #fff; margin: 0; }
.subtitle { font-size: 12px; color: #999; letter-spacing: 2px; }
.datetime { font-size: 14px; color: #ccc; margin-right: 12px; font-family: monospace; }
.header-right { display: flex; align-items: center; }

/* 快捷操作 */
.quick-actions { display: flex; gap: 10px; margin-bottom: 16px; flex-wrap: wrap; }
.action-chip {
  display: flex; align-items: center; gap: 6px;
  background: rgba(255,255,255,0.06); border: 1px solid rgba(255,255,255,0.1);
  border-radius: 8px; padding: 8px 14px; cursor: pointer;
  transition: all 0.2s; flex: 1; min-width: 120px; max-width: 200px;
}
.action-chip:hover { background: rgba(255,255,255,0.12); border-color: rgba(255,255,255,0.25); transform: translateY(-1px); }
.action-icon { font-size: 18px; flex-shrink: 0; }
.action-label { font-size: 13px; color: #ddd; font-weight: 500; white-space: nowrap; }
.action-desc { font-size: 10px; color: #888; display: none; }
@media (min-width: 1200px) { .action-desc { display: inline; } }

/* 统计卡片 */
.stat-cards { margin-bottom: 0 !important; }
.stat-card {
  border-radius: 12px; padding: 20px; color: #fff;
  display: flex; align-items: center; gap: 14px;
  height: 90px; margin-bottom: 16px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.2);
  transition: transform 0.2s, box-shadow 0.2s;
  position: relative; overflow: hidden;
}
.stat-card.clickable { cursor: pointer; }
.stat-card.clickable:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 20px rgba(0,0,0,0.35);
}
.stat-arrow {
  position: absolute; right: 12px; top: 50%; transform: translateY(-50%);
  font-size: 24px; opacity: 0; transition: opacity 0.2s;
}
.stat-card.clickable:hover .stat-arrow { opacity: 0.6; }
.stat-icon { font-size: 36px; flex-shrink: 0; }
.stat-info { flex: 1; min-width: 0; }
.stat-value { font-size: 20px; font-weight: 700; white-space: nowrap; }
.stat-label { font-size: 12px; opacity: 0.85; margin-top: 2px; }

/* 图表卡片 */
.chart-card {
  background: #1a1a2e; border-radius: 12px; padding: 16px;
  margin-bottom: 0; box-shadow: 0 2px 8px rgba(0,0,0,0.3);
}
.chart-title { font-size: 15px; font-weight: 600; color: #eee; margin-bottom: 8px; }
.chart-hint { font-size: 11px; color: #666; font-weight: 400; margin-left: 8px; }

/* 告警列表 */
.alert-list { max-height: 260px; overflow-y: auto; }
.alert-item {
  display: flex; align-items: center; gap: 8px;
  padding: 8px 6px; border-bottom: 1px solid rgba(255,255,255,0.05);
  cursor: pointer; transition: background 0.15s;
}
.alert-item:hover { background: rgba(255,255,255,0.04); }
.alert-item:last-child { border-bottom: none; }
.alert-msg { flex: 1; font-size: 12px; color: #ccc; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.alert-time { font-size: 11px; color: #666; white-space: nowrap; flex-shrink: 0; }
</style>
