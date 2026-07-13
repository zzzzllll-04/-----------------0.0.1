<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getFarmlandById } from '@/api/farmland'
import request from '@/api/request'

const route = useRoute()
const router = useRouter()
const id = ref(route.params.id)
const farmland = ref(null)
const loading = ref(true)
const activeTab = ref('soil')

const soilProfiles = ref([])
const cropRecords = ref([])
const greenhouses = ref([])

onMounted(async () => {
  try {
    const res = await getFarmlandById(id.value)
    farmland.value = res.data

    // 加载关联数据
    const [soilRes, cropRes, greenhouseRes] = await Promise.all([
      request.get(`/farmland/${id.value}/soil-profiles`),
      request.get(`/farmland/${id.value}/crop-records`),
      request.get(`/farmland/${id.value}/greenhouses`)
    ])
    soilProfiles.value = soilRes.data || []
    cropRecords.value = cropRes.data || []
    greenhouses.value = greenhouseRes.data || []
  } finally {
    loading.value = false
  }
})

function goBack() {
  router.back()
}
</script>

<template>
  <div class="farmland-detail" v-loading="loading">
    <el-page-header @back="goBack" :content="farmland?.farmlandName || '地块详情'" />

    <!-- 基本信息 -->
    <el-card v-if="farmland" style="margin-top:16px">
      <template #header><span>📋 基本信息</span></template>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="地块编码">{{ farmland.farmlandCode }}</el-descriptions-item>
        <el-descriptions-item label="地块名称">{{ farmland.farmlandName }}</el-descriptions-item>
        <el-descriptions-item label="面积">{{ farmland.areaMu }} 亩</el-descriptions-item>
        <el-descriptions-item label="行政区划">{{ farmland.districtCode }}</el-descriptions-item>
        <el-descriptions-item label="行政村">{{ farmland.villageName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="土地类型">
          <el-tag :type="farmland.landType === 'CULTIVATED' ? 'success' : 'warning'" size="small">
            {{ farmland.landType === 'CULTIVATED' ? '耕地' : farmland.landType === 'GARDEN' ? '园地' : '设施农业' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="土壤类型">{{ farmland.soilType || '-' }}</el-descriptions-item>
        <el-descriptions-item label="经营主体">{{ farmland.ownerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="灌溉方式">{{ farmland.irrigationType || '-' }}</el-descriptions-item>
        <el-descriptions-item label="高标准农田">
          <el-tag :type="farmland.isHighStd === 1 ? 'success' : 'info'" size="small">
            {{ farmland.isHighStd === 1 ? '是' : '否' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="中心坐标">{{ farmland.lng }}, {{ farmland.lat }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="farmland.status === 'ACTIVE' ? 'success' : 'info'" size="small">
            {{ farmland.status === 'ACTIVE' ? '使用中' : farmland.status === 'FALLOW' ? '休耕' : '撂荒' }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 关联数据标签页 -->
    <el-card style="margin-top:16px">
      <el-tabs v-model="activeTab">
        <!-- 土壤剖面 -->
        <el-tab-pane label="土壤剖面" name="soil">
          <el-table :data="soilProfiles" border stripe size="small">
            <el-table-column prop="sampleYear" label="采样年份" width="100" />
            <el-table-column prop="ph" label="pH值" width="80" />
            <el-table-column prop="organicMatter" label="有机质(g/kg)" width="110" />
            <el-table-column prop="totalN" label="全氮(g/kg)" width="100" />
            <el-table-column prop="availP" label="有效磷(mg/kg)" width="110" />
            <el-table-column prop="availK" label="速效钾(mg/kg)" width="110" />
            <el-table-column prop="soilTexture" label="土壤质地" width="100" />
            <el-table-column prop="samplingDepth" label="采样深度" width="100" />
          </el-table>
          <el-empty v-if="soilProfiles.length === 0" description="暂无土壤数据" />
        </el-tab-pane>

        <!-- 作物记录 -->
        <el-tab-pane label="作物记录" name="crop">
          <el-table :data="cropRecords" border stripe size="small">
            <el-table-column prop="cropType" label="作物" width="90" />
            <el-table-column prop="variety" label="品种" width="120" />
            <el-table-column prop="season" label="种植季" width="90" />
            <el-table-column prop="sowDate" label="播种日期" width="110" />
            <el-table-column prop="harvestDate" label="收获日期" width="110" />
            <el-table-column prop="expectedYield" label="预估产量" width="90" />
            <el-table-column prop="actualYield" label="实际产量" width="90" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag size="small">{{ row.status === 'GROWING' ? '生长中' : row.status === 'HARVESTED' ? '已收获' : '已播种' }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="cropRecords.length === 0" description="暂无作物记录" />
        </el-tab-pane>

        <!-- 设施大棚 -->
        <el-tab-pane label="设施大棚" name="greenhouse">
          <el-table :data="greenhouses" border stripe size="small">
            <el-table-column prop="greenhouseCode" label="大棚编码" width="130" />
            <el-table-column prop="greenhouseType" label="类型" width="120" />
            <el-table-column prop="areaMu" label="面积(亩)" width="90" />
            <el-table-column prop="lengthM" label="长(m)" width="80" />
            <el-table-column prop="widthM" label="宽(m)" width="80" />
            <el-table-column prop="coverMaterial" label="覆盖材料" width="100" />
            <el-table-column prop="currentCrop" label="当前作物" width="110" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag size="small">{{ row.status === 'ACTIVE' ? '使用中' : row.status === 'IDLE' ? '闲置' : '维护中' }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="greenhouses.length === 0" description="暂无大棚数据" />
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<style scoped>
.farmland-detail { max-width: 1200px; }
</style>
