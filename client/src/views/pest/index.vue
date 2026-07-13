<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getDetectList, createDetect, getWarningList, createWarning, getKnowledgeList, createKnowledge, deleteKnowledge } from '@/api/pest'
import { getFarmlandList } from '@/api/farmland'
import { Search, Plus, Delete } from '@element-plus/icons-vue'

const tabs = ref('detect')
const tableData = ref([])
const total = ref(0)
const loading = ref(false)
const farmlands = ref([])
const knowledgeData = ref([])

const queryParams = reactive({ page: 1, size: 10, farmlandId: null, pestType: '', severityLevel: '' })
const queryWarning = reactive({ page: 1, size: 10, status: 'ACTIVE' })

const pestTypes = [{ label: '病害', value: 'DISEASE' }, { label: '虫害', value: 'INSECT' }, { label: '草害', value: 'WEED' }]
const severityLevels = [{ label: '轻度', value: 'LOW' }, { label: '中度', value: 'MEDIUM' }, { label: '重度', value: 'HIGH' }, { label: '严重', value: 'CRITICAL' }]

async function loadDetect() {
  loading.value = true
  const res = await getDetectList(queryParams)
  tableData.value = res.data.records; total.value = res.data.total
  loading.value = false
}

const warningData = ref([])
const warningTotal = ref(0)

async function loadWarnings() {
  const res = await getWarningList(queryWarning)
  warningData.value = res.data.records; warningTotal.value = res.data.total
}

async function loadKnowledge() {
  const res = await getKnowledgeList({})
  knowledgeData.value = res.data || []
}

async function loadFarmlands() {
  const res = await getFarmlandList({ page: 1, size: 1000 })
  farmlands.value = res.data.records || []
}

function handleSearch() { queryParams.page = 1; loadDetect() }
function handlePageChange(p) { queryParams.page = p; loadDetect() }

function handleTabChange(t) {
  tabs.value = t
  if (t === 'detect') loadDetect()
  else if (t === 'warning') loadWarnings()
  else if (t === 'knowledge') loadKnowledge()
}

function getFarmlandName(id) { return farmlands.value.find(f => f.id === id)?.farmlandName || '-' }

onMounted(() => { loadDetect(); loadWarnings(); loadKnowledge(); loadFarmlands() })
</script>

<template>
  <div class="pest-page">
    <el-card>
      <el-tabs v-model="tabs" @tab-change="handleTabChange">
        <!-- 监测记录 -->
        <el-tab-pane label="监测记录" name="detect">
          <el-form :model="queryParams" inline style="margin-bottom:12px">
            <el-form-item label="地块">
              <el-select v-model="queryParams.farmlandId" placeholder="全部" clearable style="width:160px">
                <el-option v-for="f in farmlands" :key="f.id" :label="f.farmlandName" :value="f.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="类型">
              <el-select v-model="queryParams.pestType" placeholder="全部" clearable style="width:100px">
                <el-option v-for="t in pestTypes" :key="t.value" :label="t.label" :value="t.value" />
              </el-select>
            </el-form-item>
            <el-form-item label="严重程度">
              <el-select v-model="queryParams.severityLevel" placeholder="全部" clearable style="width:100px">
                <el-option v-for="s in severityLevels" :key="s.value" :label="s.label" :value="s.value" />
              </el-select>
            </el-form-item>
            <el-form-item><el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button></el-form-item>
          </el-form>
          <el-table :data="tableData" v-loading="loading" border stripe size="small">
            <el-table-column label="地块" width="130"><template #default="{row}">{{ getFarmlandName(row.farmlandId) }}</template></el-table-column>
            <el-table-column prop="pestName" label="病虫害" width="120" />
            <el-table-column label="类型" width="70"><template #default="{row}">{{ pestTypes.find(t=>t.value===row.pestType)?.label }}</template></el-table-column>
            <el-table-column label="监测方式" width="90"><template #default="{row}">{{ row.detectMethod === 'MANUAL' ? '人工' : row.detectMethod === 'IMAGE' ? '图像识别' : row.detectMethod === 'DRONE' ? '无人机' : '诱捕器' }}</template></el-table-column>
            <el-table-column label="严重程度" width="90"><template #default="{row}"><el-tag :type="row.severityLevel==='CRITICAL'?'danger':row.severityLevel==='HIGH'?'warning':row.severityLevel==='MEDIUM'?'':'success'" size="small">{{ severityLevels.find(s=>s.value===row.severityLevel)?.label }}</el-tag></template></el-table-column>
            <el-table-column prop="affectedAreaMu" label="受害面积(亩)" width="110" />
            <el-table-column prop="detectDate" label="发现日期" width="110" />
            <el-table-column label="确认" width="70"><template #default="{row}"><el-tag :type="row.isConfirmed?'success':'info'" size="small">{{ row.isConfirmed ? '已确认' : '待确认' }}</el-tag></template></el-table-column>
            <el-table-column prop="symptom" label="症状" min-width="150" show-overflow-tooltip />
          </el-table>
          <div style="margin-top:12px;text-align:right">
            <el-pagination v-model:current-page="queryParams.page" :page-size="queryParams.size" :total="total" layout="total,prev,pager,next" @current-change="handlePageChange" />
          </div>
        </el-tab-pane>

        <!-- 预警列表 -->
        <el-tab-pane label="病虫害预警" name="warning">
          <el-table :data="warningData" border stripe size="small">
            <el-table-column prop="title" label="标题" width="250" />
            <el-table-column prop="pestName" label="病虫害" width="120" />
            <el-table-column label="级别" width="80"><template #default="{row}"><el-tag :type="row.warningLevel==='CRITICAL'?'danger':'warning'" size="small">{{ row.warningLevel }}</el-tag></template></el-table-column>
            <el-table-column prop="warningScope" label="范围" width="80" />
            <el-table-column prop="publishTime" label="发布时间" width="170" />
            <el-table-column label="状态" width="80"><template #default="{row}"><el-tag :type="row.status==='ACTIVE'?'danger':'info'" size="small">{{ row.status==='ACTIVE'?'生效中':'已过期' }}</el-tag></template></el-table-column>
            <el-table-column prop="suggestion" label="防治建议" min-width="200" show-overflow-tooltip />
          </el-table>
        </el-tab-pane>

        <!-- 知识库 -->
        <el-tab-pane label="病虫害知识库" name="knowledge">
          <el-table :data="knowledgeData" border stripe size="small" max-height="500">
            <el-table-column prop="pestName" label="名称" width="130" />
            <el-table-column prop="scientificName" label="学名" width="180" />
            <el-table-column label="类型" width="70"><template #default="{row}">{{ pestTypes.find(t=>t.value===row.pestType)?.label }}</template></el-table-column>
            <el-table-column prop="affectedCrops" label="受害作物" width="150" />
            <el-table-column label="严重指数" width="80"><template #default="{row}"><el-progress :percentage="row.severityIndex*10" :color="row.severityIndex>7?'#f56c6c':row.severityIndex>4?'#e6a23c':'#67c23a'" /></template></el-table-column>
            <el-table-column prop="recommendedPesticide" label="推荐药剂" width="180" />
            <el-table-column prop="safetyInterval" label="安全间隔(天)" width="110" />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>
