<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDeviceList, createDevice, updateDevice, deleteDevice, getUnresolvedAlerts, getDeviceAlerts, resolveAlert, getAlertDetail } from '@/api/device'
import { Search, Plus, Edit, Delete, Bell } from '@element-plus/icons-vue'

const tableData = ref([])
const total = ref(0)
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref(null)
const unresolvedAlerts = ref([])

// 告警详情弹窗
const alertDialogVisible = ref(false)
const selectedAlert = ref(null)
const resolveNote = ref('')
const resolving = ref(false)

const queryParams = reactive({ page: 1, size: 10, deviceType: '', status: '', districtCode: '' })

const formData = reactive({
  deviceCode: '', deviceName: '', deviceType: 'SOIL_SENSOR', farmlandId: null,
  districtCode: '', lng: null, lat: null, status: 'OFFLINE', remark: ''
})

const typeOptions = [
  { label: '土壤传感器', value: 'SOIL_SENSOR' },
  { label: '气象站', value: 'WEATHER_STATION' },
  { label: '虫情监测', value: 'CAMERA' },
  { label: '水泵控制器', value: 'PUMP' },
  { label: '水肥一体', value: 'FERTIGATION' },
  { label: '大棚控制', value: 'GREENHOUSE_CTRL' },
  { label: '孢子捕捉', value: 'SPORAD_CAPTURE' },
  { label: '水位监测', value: 'WATER_LEVEL' }
]

const statusMap = { ONLINE: 'success', OFFLINE: 'info', FAULT: 'danger' }
const statusText = { ONLINE: '在线', OFFLINE: '离线', FAULT: '故障' }
const alertLevelMap = { INFO: 'info', WARNING: 'warning', ERROR: 'danger', CRITICAL: 'danger' }
const alertTypeMap = { OFFLINE: '设备离线', FAULT: '设备故障', THRESHOLD: '阈值超限', FLOW_ANOMALY: '流量异常', LOW_BATTERY: '电量低' }

async function loadData() {
  loading.value = true
  try {
    const res = await getDeviceList(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

async function loadAlerts() {
  try {
    const res = await getUnresolvedAlerts()
    unresolvedAlerts.value = res.data || []
  } catch {}
}

async function showAlertDetail(alert) {
  try {
    const res = await getAlertDetail(alert.id)
    selectedAlert.value = res.data
  } catch {
    selectedAlert.value = alert
  }
  resolveNote.value = ''
  alertDialogVisible.value = true
}

async function handleResolve() {
  resolving.value = true
  try {
    await resolveAlert(selectedAlert.value.id, { note: resolveNote.value || '已处理' })
    ElMessage.success('告警已解决')
    alertDialogVisible.value = false
    loadAlerts()
  } catch {
    ElMessage.error('操作失败')
  } finally { resolving.value = false }
}

function handleSearch() { queryParams.page = 1; loadData() }
function handlePageChange(page) { queryParams.page = page; loadData() }

function handleCreate() {
  isEdit.value = false
  Object.assign(formData, {
    deviceCode: '', deviceName: '', deviceType: 'SOIL_SENSOR', farmlandId: null,
    districtCode: '', lng: null, lat: null, status: 'OFFLINE', remark: ''
  })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  currentId.value = row.id
  Object.assign(formData, {
    deviceCode: row.deviceCode, deviceName: row.deviceName,
    deviceType: row.deviceType, farmlandId: row.farmlandId,
    districtCode: row.districtCode, lng: row.lng, lat: row.lat,
    status: row.status, remark: row.remark
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  const data = { ...formData }
  if (isEdit.value) {
    await updateDevice(currentId.value, data)
    ElMessage.success('更新成功')
  } else {
    await createDevice(data)
    ElMessage.success('注册成功')
  }
  dialogVisible.value = false
  loadData()
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除设备「${row.deviceName}」吗？`, '确认删除', { type: 'warning' })
  await deleteDevice(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(() => { loadData(); loadAlerts() })
</script>

<template>
  <div class="device-page">
    <!-- 未解决告警 -->
    <div v-if="unresolvedAlerts.length > 0" class="alert-bar" @click="showAlertDetail(unresolvedAlerts[0])">
      <div class="alert-bar-icon">⚠️</div>
      <div class="alert-bar-info">
        <strong>{{ unresolvedAlerts.length }} 条未解决告警</strong>
        <span class="alert-bar-latest">最新: {{ unresolvedAlerts[0]?.message }}</span>
      </div>
      <el-button type="warning" plain size="small">查看详情</el-button>
    </div>

    <el-card style="margin-bottom:16px">
      <el-form :model="queryParams" inline>
        <el-form-item label="设备类型">
          <el-select v-model="queryParams.deviceType" placeholder="全部" clearable style="width:140px">
            <el-option v-for="o in typeOptions" :key="o.value" :label="o.label" :value="o.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width:110px">
            <el-option label="在线" value="ONLINE" />
            <el-option label="离线" value="OFFLINE" />
            <el-option label="故障" value="FAULT" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <template #header>
        <div class="card-header">
          <span>设备列表</span>
          <el-button type="primary" :icon="Plus" @click="handleCreate">注册设备</el-button>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" border stripe @row-click="(row) => {}">
        <el-table-column prop="deviceCode" label="设备编码" width="150" />
        <el-table-column prop="deviceName" label="设备名称" width="200" />
        <el-table-column label="设备类型" width="120">
          <template #default="{ row }">
            {{ typeOptions.find(o => o.value === row.deviceType)?.label || row.deviceType }}
          </template>
        </el-table-column>
        <el-table-column prop="districtCode" label="区划" width="90" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status]" size="small">{{ statusText[row.status] || row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastHeartbeat" label="最后心跳" width="170" />
        <el-table-column label="告警" width="60">
          <template #default="{ row }">
            <el-icon v-if="row.status !== 'ONLINE'" color="#e6a23c" :size="16"><Bell /></el-icon>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link size="small" :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="margin-top:16px;text-align:right">
        <el-pagination v-model:current-page="queryParams.page" :page-size="queryParams.size"
          :total="total" layout="total, prev, pager, next" @current-change="handlePageChange" />
      </div>
    </el-card>

    <!-- 设备编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑设备' : '注册设备'" width="520px" destroy-on-close>
      <el-form :model="formData" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="设备编码">
              <el-input v-model="formData.deviceCode" :disabled="isEdit" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设备名称">
              <el-input v-model="formData.deviceName" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="设备类型">
              <el-select v-model="formData.deviceType" style="width:100%">
                <el-option v-for="o in typeOptions" :key="o.value" :label="o.label" :value="o.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="区划编码">
              <el-input v-model="formData.districtCode" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="经度">
              <el-input-number v-model="formData.lng" :precision="7" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="纬度">
              <el-input-number v-model="formData.lat" :precision="7" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="formData.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 告警详情弹窗 -->
    <el-dialog v-model="alertDialogVisible" title="⚠️ 告警详情" width="500px" destroy-on-close>
      <div v-if="selectedAlert" class="alert-detail">
        <div class="ad-row">
          <span class="ad-label">告警类型</span>
          <el-tag :type="alertLevelMap[selectedAlert.alertLevel] || 'info'" effect="dark">
            {{ alertTypeMap[selectedAlert.alertType] || selectedAlert.alertType }}
          </el-tag>
        </div>
        <div class="ad-row">
          <span class="ad-label">严重级别</span>
          <span :style="{ color: selectedAlert.alertLevel === 'ERROR' ? '#f56c6c' : selectedAlert.alertLevel === 'WARNING' ? '#e6a23c' : '#909399', fontWeight: 600 }">
            {{ { INFO: 'ℹ️ 信息', WARNING: '⚠️ 警告', ERROR: '🔴 错误', CRITICAL: '💥 严重' }[selectedAlert.alertLevel] || selectedAlert.alertLevel }}
          </span>
        </div>
        <div class="ad-row">
          <span class="ad-label">告警信息</span>
          <span style="color:#333;font-weight:500">{{ selectedAlert.message }}</span>
        </div>
        <div class="ad-row" v-if="selectedAlert.metricName">
          <span class="ad-label">监测指标</span>
          <span>{{ selectedAlert.metricName }}</span>
        </div>
        <div class="ad-row" v-if="selectedAlert.metricValue">
          <span class="ad-label">当前值</span>
          <span style="color:#f56c6c;font-weight:600">{{ selectedAlert.metricValue }}</span>
        </div>
        <div class="ad-row" v-if="selectedAlert.thresholdValue">
          <span class="ad-label">阈值</span>
          <span>{{ selectedAlert.thresholdValue }}</span>
        </div>
        <div class="ad-row">
          <span class="ad-label">发生时间</span>
          <span>{{ selectedAlert.createTime }}</span>
        </div>
        <div class="ad-row" v-if="selectedAlert.isResolved">
          <span class="ad-label">解决时间</span>
          <span>{{ selectedAlert.resolvedTime }}</span>
        </div>
        <div class="ad-row" v-if="selectedAlert.resolutionNote">
          <span class="ad-label">处理备注</span>
          <span>{{ selectedAlert.resolutionNote }}</span>
        </div>

        <!-- 解决表单（仅未解决告警显示） -->
        <div v-if="!selectedAlert.isResolved" style="margin-top:16px;padding-top:16px;border-top:1px solid #f0f0f0">
          <div style="font-weight:600;margin-bottom:8px;color:#333">🔧 处理此告警</div>
          <el-input
            v-model="resolveNote"
            type="textarea"
            :rows="2"
            placeholder="请输入处理备注，例如：已重启设备、已更换电池..."
          />
          <div style="margin-top:10px;text-align:right">
            <el-button type="primary" @click="handleResolve" :loading="resolving">
              ✅ 标记为已解决
            </el-button>
          </div>
        </div>
        <div v-else style="margin-top:12px;padding:8px 12px;background:#f0f9eb;border-radius:6px;color:#67c23a;font-size:13px">
          ✅ 此告警已解决
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }

/* 告警栏 */
.alert-bar {
  display: flex; align-items: center; gap: 12px;
  background: #fef0f0; border: 1px solid #fde2e2;
  border-radius: 8px; padding: 12px 16px; margin-bottom: 16px;
  cursor: pointer; transition: all 0.2s;
}
.alert-bar:hover { background: #fde2e2; border-color: #fab6b6; }
.alert-bar-icon { font-size: 28px; flex-shrink: 0; }
.alert-bar-info { flex: 1; display: flex; flex-direction: column; gap: 2px; }
.alert-bar-latest { font-size: 12px; color: #999; }

/* 告警详情 */
.alert-detail { font-size: 13px; }
.ad-row { display: flex; margin: 8px 0; align-items: center; }
.ad-label { width: 80px; color: #999; flex-shrink: 0; }
</style>
