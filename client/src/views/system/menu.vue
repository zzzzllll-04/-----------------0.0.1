<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMenuList, createMenu, updateMenu, deleteMenu } from '@/api/system'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'

const tableData = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref(null)

const parentOptions = ref([])

const formData = reactive({
  menuName: '', parentId: 0, menuType: 'MENU', path: '',
  component: '', perms: '', icon: '', sortOrder: 0, status: 1, visible: 1
})

const typeOptions = [
  { label: '目录', value: 'DIRECTORY' },
  { label: '菜单', value: 'MENU' },
  { label: '按钮', value: 'BUTTON' }
]

const iconList = ['Odometer', 'Grid', 'Cpu', 'User', 'Avatar', 'Setting', 'Document', 'DataAnalysis', 'Monitor', 'Bell']

async function loadData() {
  loading.value = true
  try {
    const res = await getMenuList()
    tableData.value = res.data || []
    parentOptions.value = (res.data || []).filter(m => m.menuType !== 'BUTTON')
  } finally { loading.value = false }
}

function handleCreate(parentId = 0) {
  isEdit.value = false
  Object.assign(formData, {
    menuName: '', parentId, menuType: 'MENU', path: '',
    component: '', perms: '', icon: '', sortOrder: 0, status: 1, visible: 1
  })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  currentId.value = row.id
  Object.assign(formData, {
    menuName: row.menuName, parentId: row.parentId, menuType: row.menuType,
    path: row.path || '', component: row.component || '',
    perms: row.perms || '', icon: row.icon || '',
    sortOrder: row.sortOrder || 0, status: row.status, visible: row.visible
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  const data = { ...formData }
  if (isEdit.value) {
    await updateMenu(currentId.value, data)
    ElMessage.success('更新成功')
  } else {
    await createMenu(data)
    ElMessage.success('创建成功')
  }
  dialogVisible.value = false
  loadData()
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除菜单「${row.menuName}」吗？子菜单也会一并处理。`, '确认删除', { type: 'warning' })
  await deleteMenu(row.id)
  ElMessage.success('删除成功')
  loadData()
}

// 扁平列表转树形显示
function getParentName(pid) {
  const p = parentOptions.value.find(m => m.id === pid)
  return p ? p.menuName : '顶级'
}

onMounted(() => loadData())
</script>

<template>
  <div class="menu-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>菜单管理</span>
          <el-button type="primary" :icon="Plus" @click="handleCreate(0)">新增顶级菜单</el-button>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" border stripe row-key="id"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }">
        <el-table-column prop="menuName" label="菜单名称" width="200" />
        <el-table-column label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="row.menuType === 'DIRECTORY' ? '' : row.menuType === 'MENU' ? 'success' : 'info'" size="small">
              {{ row.menuType === 'DIRECTORY' ? '目录' : row.menuType === 'MENU' ? '菜单' : '按钮' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" width="160" />
        <el-table-column prop="component" label="组件路径" width="200" />
        <el-table-column prop="perms" label="权限标识" width="170" />
        <el-table-column prop="icon" label="图标" width="90" />
        <el-table-column prop="sortOrder" label="排序" width="60" align="center" />
        <el-table-column label="状态" width="70" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button type="success" link size="small" :icon="Plus"
              v-if="row.menuType !== 'BUTTON'" @click="handleCreate(row.id)">添加子级</el-button>
            <el-button type="primary" link size="small" :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link size="small" :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑菜单' : '新增菜单'" width="550px" destroy-on-close>
      <el-form :model="formData" label-width="80px">
        <el-row :gutter="16">
          <el-col :span="14">
            <el-form-item label="菜单名称" required>
              <el-input v-model="formData.menuName" />
            </el-form-item>
          </el-col>
          <el-col :span="10">
            <el-form-item label="菜单类型">
              <el-select v-model="formData.menuType" style="width:100%">
                <el-option v-for="o in typeOptions" :key="o.value" :label="o.label" :value="o.value" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="父级菜单">
              <el-select v-model="formData.parentId" style="width:100%" clearable placeholder="顶级菜单">
                <el-option v-for="p in parentOptions" :key="p.id" :label="p.menuName" :value="p.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序号">
              <el-input-number v-model="formData.sortOrder" :min="0" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="路由路径" v-if="formData.menuType !== 'BUTTON'">
          <el-input v-model="formData.path" placeholder="如 /system/user" />
        </el-form-item>
        <el-form-item label="组件路径" v-if="formData.menuType === 'MENU'">
          <el-input v-model="formData.component" placeholder="如 views/system/user.vue" />
        </el-form-item>
        <el-form-item label="权限标识" v-if="formData.menuType === 'BUTTON'">
          <el-input v-model="formData.perms" placeholder="如 sys:user:delete" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="formData.icon" placeholder="Element Plus 图标名">
            <template #prefix>
              <el-icon v-if="formData.icon"><component :is="formData.icon" /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="状态">
              <el-switch v-model="formData.status" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="可见">
              <el-switch v-model="formData.visible" :active-value="1" :inactive-value="0" />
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
