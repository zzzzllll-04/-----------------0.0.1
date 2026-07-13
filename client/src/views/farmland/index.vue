<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getFarmlandList, createFarmland, updateFarmland, deleteFarmland } from '@/api/farmland'
import { useRouter } from 'vue-router'
import { Search, Plus, Edit, Delete, View } from '@element-plus/icons-vue'

const router = useRouter()

const tableData = ref([])
const total = ref(0)
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref(null)

const queryParams = reactive({ page: 1, size: 10, districtCode: '', landType: '', status: '' })

const formData = reactive({
  farmlandCode: '', farmlandName: '', districtCode: '', townId: null,
  villageName: '', areaMu: null, landType: 'CULTIVATED', soilType: '',
  ownerType: '', ownerName: '', irrigationType: '', isHighStd: 0,
  lng: null, lat: null, address: '', status: 'ACTIVE'
})

const formRef = ref(null)

const landTypeOptions = [
  { label: '耕地', value: 'CULTIVATED' },
  { label: '园地', value: 'GARDEN' },
  { label: '设施农业', value: 'GREENHOUSE' }
]

async function loadData() {
  loading.value = true
  try {
    const res = await getFarmlandList(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

function handleSearch() { queryParams.page = 1; loadData() }

function handlePageChange(page) { queryParams.page = page; loadData() }

function handleCreate() {
  isEdit.value = false
  Object.assign(formData, {
    farmlandCode: '', farmlandName: '', districtCode: '', townId: null,
    villageName: '', areaMu: null, landType: 'CULTIVATED', soilType: '',
    ownerType: '', ownerName: '', irrigationType: '', isHighStd: 0,
    lng: null, lat: null, address: '', status: 'ACTIVE'
  })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  currentId.value = row.id
  Object.assign(formData, {
    farmlandCode: row.farmlandCode, farmlandName: row.farmlandName,
    districtCode: row.districtCode, townId: row.townId,
    villageName: row.villageName, areaMu: row.areaMu,
    landType: row.landType, soilType: row.soilType,
    ownerType: row.ownerType, ownerName: row.ownerName,
    irrigationType: row.irrigationType, isHighStd: row.isHighStd,
    lng: row.lng, lat: row.lat, address: row.address, status: row.status
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  const data = { ...formData }
  if (isEdit.value) {
    await updateFarmland(currentId.value, data)
    ElMessage.success('更新成功')
  } else {
    await createFarmland(data)
    ElMessage.success('创建成功')
  }
  dialogVisible.value = false
  loadData()
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除地块「${row.farmlandName}」吗？`, '确认删除', { type: 'warning' })
  await deleteFarmland(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(() => loadData())
</script>

<template>
  <div class="farmland-page">
    <el-card style="margin-bottom:16px">
      <el-form :model="queryParams" inline>
        <el-form-item label="行政区划">
          <el-input v-model="queryParams.districtCode" placeholder="如 411402" clearable style="width:140px" />
        </el-form-item>
        <el-form-item label="土地类型">
          <el-select v-model="queryParams.landType" placeholder="全部" clearable style="width:130px">
            <el-option v-for="o in landTypeOptions" :key="o.value" :label="o.label" :value="o.value" />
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
          <span>地块列表</span>
          <el-button type="primary" :icon="Plus" @click="handleCreate">新增地块</el-button>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="farmlandCode" label="地块编码" width="170" />
        <el-table-column prop="farmlandName" label="地块名称" width="180" />
        <el-table-column prop="districtCode" label="区划编码" width="100" />
        <el-table-column prop="areaMu" label="面积(亩)" width="90" />
        <el-table-column label="土地类型" width="90">
          <template #default="{ row }">
            {{ row.landType === 'CULTIVATED' ? '耕地' : row.landType === 'GARDEN' ? '园地' : '设施农业' }}
          </template>
        </el-table-column>
        <el-table-column prop="ownerName" label="经营主体" width="120" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'info'" size="small">
              {{ row.status === 'ACTIVE' ? '使用中' : row.status === 'FALLOW' ? '休耕' : '撂荒' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="success" link size="small" :icon="View" @click="router.push(`/farmland/${row.id}`)">详情</el-button>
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

    <!-- 对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑地块' : '新增地块'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="formData" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="地块编码">
              <el-input v-model="formData.farmlandCode" :disabled="isEdit" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="地块名称">
              <el-input v-model="formData.farmlandName" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="区划编码">
              <el-input v-model="formData.districtCode" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="行政村">
              <el-input v-model="formData.villageName" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="面积(亩)">
              <el-input-number v-model="formData.areaMu" :min="0" :precision="2" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="土地类型">
              <el-select v-model="formData.landType" style="width:100%">
                <el-option v-for="o in landTypeOptions" :key="o.value" :label="o.label" :value="o.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="经营主体">
              <el-input v-model="formData.ownerName" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="状态">
              <el-select v-model="formData.status" style="width:100%">
                <el-option label="使用中" value="ACTIVE" />
                <el-option label="休耕" value="FALLOW" />
                <el-option label="撂荒" value="ABANDONED" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
