<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/api/request'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'

const treeData = ref([])
const tableData = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref(null)

const formData = reactive({ code: '', name: '', parentCode: '411400', level: 2, sortOrder: 0 })

const levelOptions = [
  { label: '市级', value: 1 },
  { label: '区县级', value: 2 },
  { label: '乡镇级', value: 3 }
]

async function loadTree() {
  const res = await request.get('/system/district/tree')
  treeData.value = res.data || []
}

async function loadTable(level = 2) {
  loading.value = true
  const res = await request.get('/system/district/list', { params: { level } })
  tableData.value = res.data || []
  loading.value = false
}

function handleCreate(parentCode = '411400') {
  isEdit.value = false
  Object.assign(formData, { code: '', name: '', parentCode, level: parentCode === '411400' ? 2 : 3, sortOrder: 0 })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  currentId.value = row.id
  Object.assign(formData, {
    code: row.code, name: row.name, parentCode: row.parentCode,
    level: row.level, sortOrder: row.sortOrder
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  if (isEdit.value) {
    await request.put(`/system/district/${currentId.value}`, formData)
    ElMessage.success('更新成功')
  } else {
    await request.post('/system/district', formData)
    ElMessage.success('创建成功')
  }
  dialogVisible.value = false
  loadTree()
  loadTable(formData.level)
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除「${row.name}」吗？`, '确认删除', { type: 'warning' })
  await request.delete(`/system/district/${row.id}`)
  ElMessage.success('删除成功')
  loadTree()
  loadTable(row.level)
}

function handleLevelChange(level) {
  loadTable(level)
}

onMounted(() => {
  loadTree()
  loadTable(2)
})
</script>

<template>
  <div class="district-page">
    <el-row :gutter="20">
      <!-- 树形展示 -->
      <el-col :span="8">
        <el-card>
          <template #header><span>行政区划树</span></template>
          <el-tree :data="treeData" :props="{ children: 'children', label: 'name' }" node-key="id" default-expand-all>
            <template #default="{ data }">
              <span>{{ data.name }} <el-tag size="small" style="margin-left:6px">{{ data.code }}</el-tag></span>
            </template>
          </el-tree>
        </el-card>
      </el-col>

      <!-- 列表管理 -->
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <div>
                <el-radio-group v-model="formData.level" size="small" @change="handleLevelChange">
                  <el-radio-button :value="1">市级</el-radio-button>
                  <el-radio-button :value="2">区县级</el-radio-button>
                  <el-radio-button :value="3">乡镇级</el-radio-button>
                </el-radio-group>
              </div>
              <el-button type="primary" :icon="Plus" size="small" @click="handleCreate('411400')">新增</el-button>
            </div>
          </template>
          <el-table :data="tableData" v-loading="loading" border stripe max-height="500">
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="code" label="编码" width="110" />
            <el-table-column prop="name" label="名称" width="120" />
            <el-table-column prop="parentCode" label="父级编码" width="100" />
            <el-table-column label="层级" width="70">
              <template #default="{ row }">
                <el-tag size="small">{{ row.level === 1 ? '市' : row.level === 2 ? '区县' : '乡镇' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="sortOrder" label="排序" width="60" />
            <el-table-column label="操作" width="140" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" :icon="Edit" @click="handleEdit(row)">编辑</el-button>
                <el-button type="danger" link size="small" :icon="Delete" @click="handleDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑区划' : '新增区划'" width="450px">
      <el-form :model="formData" label-width="80px">
        <el-form-item label="编码" required>
          <el-input v-model="formData.code" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="名称" required>
          <el-input v-model="formData.name" />
        </el-form-item>
        <el-form-item label="父级编码">
          <el-input v-model="formData.parentCode" />
        </el-form-item>
        <el-form-item label="层级">
          <el-select v-model="formData.level" style="width:100%">
            <el-option v-for="o in levelOptions" :key="o.value" :label="o.label" :value="o.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="formData.sortOrder" :min="0" />
        </el-form-item>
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
