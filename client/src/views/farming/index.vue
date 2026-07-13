<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTaskList, createTask, updateTask, deleteTask, getFertilizerList, createFertilizer, getPesticideList, createPesticide, getIrrigationList, createIrrigation } from '@/api/farming'
import { getFarmlandList } from '@/api/farmland'
import { Search, Plus, Edit, Delete, View } from '@element-plus/icons-vue'

const tabs = ref('task')
const tableData = ref([])
const total = ref(0)
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref(null)
const farmlands = ref([])

const queryParams = reactive({ page: 1, size: 10, farmlandId: null, taskType: '', status: '' })

const taskTypes = [
  { label: '播种', value: 'SOW' }, { label: '施肥', value: 'FERTILIZE' }, { label: '施药', value: 'SPRAY' },
  { label: '灌溉', value: 'IRRIGATE' }, { label: '收获', value: 'HARVEST' }, { label: '耕作', value: 'TILLAGE' }
]
const taskStatus = [
  { label: '待执行', value: 'PENDING' }, { label: '进行中', value: 'IN_PROGRESS' },
  { label: '已完成', value: 'COMPLETED' }, { label: '已取消', value: 'CANCELLED' }
]

const formData = reactive({
  farmlandId: null, taskType: 'SOW', taskName: '', plannedDate: '', actualDate: null,
  status: 'PENDING', operatorName: '', detail: '', weatherCond: '', temperature: null, humidity: null, costYuan: null, remark: ''
})

// 关联记录
const fertilizerData = ref([])
const pesticideData = ref([])
const irrigationData = ref([])
const detailId = ref(null)
const detailDialog = ref(false)

async function loadData() {
  loading.value = true
  try {
    const res = await getTaskList(queryParams)
    tableData.value = res.data.records; total.value = res.data.total
  } finally { loading.value = false }
}

async function loadFarmlands() {
  const res = await getFarmlandList({ page: 1, size: 1000 })
  farmlands.value = res.data.records || []
}

function handleSearch() { queryParams.page = 1; loadData() }
function handlePageChange(p) { queryParams.page = p; loadData() }
function handleTabChange(t) { tabs.value = t; queryParams.page = 1; if (t === 'task') loadData() }

function handleCreate() {
  isEdit.value = false
  Object.assign(formData, { farmlandId: null, taskType: 'SOW', taskName: '', plannedDate: '', actualDate: null, status: 'PENDING', operatorName: '', detail: '', weatherCond: '', temperature: null, humidity: null, costYuan: null, remark: '' })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true; currentId.value = row.id
  Object.assign(formData, {
    farmlandId: row.farmlandId, taskType: row.taskType, taskName: row.taskName,
    plannedDate: row.plannedDate, actualDate: row.actualDate, status: row.status,
    operatorName: row.operatorName, detail: row.detail, weatherCond: row.weatherCond,
    temperature: row.temperature, humidity: row.humidity, costYuan: row.costYuan, remark: row.remark
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  if (isEdit.value) { await updateTask(currentId.value, formData); ElMessage.success('更新成功') }
  else { await createTask(formData); ElMessage.success('创建成功') }
  dialogVisible.value = false; loadData()
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该任务吗？', '确认', { type: 'warning' })
  await deleteTask(row.id); ElMessage.success('删除成功'); loadData()
}

async function handleDetail(row) {
  detailId.value = row.id
  const [fRes, pRes, iRes] = await Promise.all([
    getFertilizerList(row.farmlandId), getPesticideList(row.farmlandId), getIrrigationList(row.farmlandId)
  ])
  fertilizerData.value = fRes.data || []; pesticideData.value = pRes.data || []; irrigationData.value = iRes.data || []
  detailDialog.value = true
}

function getFarmlandName(id) { return farmlands.value.find(f => f.id === id)?.farmlandName || '-' }

onMounted(() => { loadData(); loadFarmlands() })
</script>

<template>
  <div class="farming-page">
    <el-card>
      <el-tabs v-model="tabs" @tab-change="handleTabChange">
        <el-tab-pane label="农事任务" name="task">
          <el-form :model="queryParams" inline style="margin-bottom:12px">
            <el-form-item label="地块">
              <el-select v-model="queryParams.farmlandId" placeholder="全部" clearable style="width:160px">
                <el-option v-for="f in farmlands" :key="f.id" :label="f.farmlandName" :value="f.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="类型">
              <el-select v-model="queryParams.taskType" placeholder="全部" clearable style="width:110px">
                <el-option v-for="t in taskTypes" :key="t.value" :label="t.label" :value="t.value" />
              </el-select>
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="queryParams.status" placeholder="全部" clearable style="width:110px">
                <el-option v-for="s in taskStatus" :key="s.value" :label="s.label" :value="s.value" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
              <el-button type="success" :icon="Plus" @click="handleCreate">新增任务</el-button>
            </el-form-item>
          </el-form>

          <el-table :data="tableData" v-loading="loading" border stripe size="small">
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column label="地块" width="140">
              <template #default="{ row }"><el-tag size="small" type="info">{{ getFarmlandName(row.farmlandId) }}</el-tag></template>
            </el-table-column>
            <el-table-column label="类型" width="80">
              <template #default="{ row }">{{ taskTypes.find(t=>t.value===row.taskType)?.label || row.taskType }}</template>
            </el-table-column>
            <el-table-column prop="taskName" label="任务名称" width="140" />
            <el-table-column prop="plannedDate" label="计划日期" width="110" />
            <el-table-column prop="actualDate" label="实际日期" width="110" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.status==='COMPLETED'?'success':row.status==='PENDING'?'warning':row.status==='IN_PROGRESS'?'':'info'" size="small">
                  {{ taskStatus.find(s=>s.value===row.status)?.label || row.status }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="operatorName" label="执行人" width="80" />
            <el-table-column prop="weatherCond" label="天气" width="70" />
            <el-table-column label="操作" width="210" fixed="right">
              <template #default="{ row }">
                <el-button type="success" link size="small" :icon="View" @click="handleDetail(row)">关联</el-button>
                <el-button type="primary" link size="small" :icon="Edit" @click="handleEdit(row)">编辑</el-button>
                <el-button type="danger" link size="small" :icon="Delete" @click="handleDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div style="margin-top:12px;text-align:right">
            <el-pagination v-model:current-page="queryParams.page" :page-size="queryParams.size" :total="total" layout="total,prev,pager,next" @current-change="handlePageChange" />
          </div>
        </el-tab-pane>

        <el-tab-pane label="施肥记录" name="fertilizer">
          <el-empty description="请在任务列表中点击「关联」查看" />
        </el-tab-pane>
        <el-tab-pane label="施药记录" name="pesticide">
          <el-empty description="请在任务列表中点击「关联」查看" />
        </el-tab-pane>
        <el-tab-pane label="灌溉记录" name="irrigation">
          <el-empty description="请在任务列表中点击「关联」查看" />
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 关联详情对话框 -->
    <el-dialog v-model="detailDialog" title="关联农事记录" width="900px">
      <el-tabs>
        <el-tab-pane label="施肥记录">
          <el-table :data="fertilizerData" border size="small">
            <el-table-column prop="fertilizerName" label="肥料" width="120" />
            <el-table-column prop="dosageKgMu" label="用量(kg/亩)" width="110" />
            <el-table-column prop="method" label="方式" width="80" />
            <el-table-column prop="applyDate" label="日期" width="110" />
            <el-table-column prop="operatorName" label="操作人" width="80" />
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="施药记录">
          <el-table :data="pesticideData" border size="small">
            <el-table-column prop="pesticideName" label="农药" width="120" />
            <el-table-column prop="concentration" label="浓度" width="100" />
            <el-table-column prop="applyDate" label="日期" width="110" />
            <el-table-column prop="safetyInterval" label="安全间隔(天)" width="110" />
            <el-table-column prop="operatorName" label="操作人" width="80" />
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="灌溉记录">
          <el-table :data="irrigationData" border size="small">
            <el-table-column prop="waterVolumeM3" label="用水量(m³)" width="110" />
            <el-table-column prop="method" label="方式" width="80" />
            <el-table-column prop="durationMin" label="时长(分)" width="80" />
            <el-table-column prop="soilMoistureBefore" label="灌溉前湿度" width="100" />
            <el-table-column prop="soilMoistureAfter" label="灌溉后湿度" width="100" />
            <el-table-column prop="operatorName" label="操作人" width="80" />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-dialog>

    <!-- 任务编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit?'编辑任务':'新增任务'" width="550px">
      <el-form :model="formData" label-width="80px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="关联地块"><el-select v-model="formData.farmlandId" style="width:100%"><el-option v-for="f in farmlands" :key="f.id" :label="f.farmlandName" :value="f.id" /></el-select></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="任务类型"><el-select v-model="formData.taskType" style="width:100%"><el-option v-for="t in taskTypes" :key="t.value" :label="t.label" :value="t.value" /></el-select></el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="任务名称"><el-input v-model="formData.taskName" /></el-form-item>
        <el-row :gutter="16">
          <el-col :span="8"><el-form-item label="计划日期"><el-date-picker v-model="formData.plannedDate" type="date" style="width:100%" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="实际日期"><el-date-picker v-model="formData.actualDate" type="date" style="width:100%" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="状态"><el-select v-model="formData.status" style="width:100%"><el-option v-for="s in taskStatus" :key="s.value" :label="s.label" :value="s.value" /></el-select></el-form-item></el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="8"><el-form-item label="执行人"><el-input v-model="formData.operatorName" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="天气"><el-input v-model="formData.weatherCond" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="温度(℃)"><el-input-number v-model="formData.temperature" :precision="1" style="width:100%" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="备注"><el-input v-model="formData.remark" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible=false">取消</el-button><el-button type="primary" @click="handleSubmit">确定</el-button></template>
    </el-dialog>
  </div>
</template>
