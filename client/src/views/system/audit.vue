<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '@/api/request'
import { Search, Refresh } from '@element-plus/icons-vue'

const tableData = ref([])
const total = ref(0)
const loading = ref(false)

const queryParams = reactive({ page: 1, size: 15, username: '', operation: '', module: '' })

const operationOptions = ['LOGIN', 'LOGOUT', 'CREATE', 'UPDATE', 'DELETE', 'EXPORT']

async function loadData() {
  loading.value = true
  const res = await request.get('/system/audit-log/list', { params: queryParams })
  tableData.value = res.data.records
  total.value = res.data.total
  loading.value = false
}

function handleSearch() { queryParams.page = 1; loadData() }
function handleReset() {
  Object.assign(queryParams, { page: 1, size: 15, username: '', operation: '', module: '' })
  loadData()
}
function handlePageChange(page) { queryParams.page = page; loadData() }

onMounted(() => loadData())
</script>

<template>
  <div class="audit-page">
    <el-card style="margin-bottom:16px">
      <el-form :model="queryParams" inline>
        <el-form-item label="操作人">
          <el-input v-model="queryParams.username" placeholder="用户名" clearable style="width:140px" />
        </el-form-item>
        <el-form-item label="操作类型">
          <el-select v-model="queryParams.operation" placeholder="全部" clearable style="width:120px">
            <el-option v-for="o in operationOptions" :key="o" :label="o" :value="o" />
          </el-select>
        </el-form-item>
        <el-form-item label="模块">
          <el-input v-model="queryParams.module" placeholder="如 farmland" clearable style="width:140px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <template #header><span>操作审计日志</span></template>
      <el-table :data="tableData" v-loading="loading" border stripe size="small">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="操作人" width="100" />
        <el-table-column label="操作" width="90">
          <template #default="{ row }">
            <el-tag :type="row.operation === 'DELETE' ? 'danger' : row.operation === 'LOGIN' ? 'success' : ''" size="small">
              {{ row.operation }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="module" label="模块" width="100" />
        <el-table-column prop="targetType" label="对象类型" width="100" />
        <el-table-column prop="requestUrl" label="请求URL" min-width="200" show-overflow-tooltip />
        <el-table-column prop="requestMethod" label="方法" width="70" />
        <el-table-column prop="ipAddress" label="IP" width="130" />
        <el-table-column prop="responseStatus" label="状态码" width="70" />
        <el-table-column prop="durationMs" label="耗时(ms)" width="80" />
        <el-table-column prop="createTime" label="时间" width="170" />
      </el-table>
      <div style="margin-top:16px;text-align:right">
        <el-pagination v-model:current-page="queryParams.page" :page-size="queryParams.size"
          :total="total" layout="total, prev, pager, next" @current-change="handlePageChange" />
      </div>
    </el-card>
  </div>
</template>
