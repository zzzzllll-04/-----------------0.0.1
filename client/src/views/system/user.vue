<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserList, createUser, updateUser, deleteUser, resetPassword } from '@/api/system'
import { getRoleList } from '@/api/system'
import { Search, Refresh, Plus, Edit, Delete, Key } from '@element-plus/icons-vue'

// 状态
const tableData = ref([])
const total = ref(0)
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增用户')
const isEdit = ref(false)
const currentId = ref(null)
const roles = ref([])

const queryParams = reactive({
  page: 1, size: 10, username: '', realName: '', status: null
})

const formData = reactive({
  username: '', password: '', realName: '', phone: '', email: '',
  districtCode: '', deptId: null, status: 1, roleIds: []
})

const formRules = {
  username: [{ required: true, message: '用户名不能为空', trigger: 'blur' }],
  realName: [{ required: true, message: '真实姓名不能为空', trigger: 'blur' }],
  password: isEdit.value ? [] : [{ required: true, message: '密码不能为空', trigger: 'blur' }]
}

const formRef = ref(null)

// 加载数据
async function loadData() {
  loading.value = true
  try {
    const res = await getUserList(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

async function loadRoles() {
  const res = await getRoleList()
  roles.value = res.data || []
}

// 搜索
function handleSearch() {
  queryParams.page = 1
  loadData()
}

function handleReset() {
  Object.assign(queryParams, { page: 1, size: 10, username: '', realName: '', status: null })
  loadData()
}

// 分页
function handlePageChange(page) {
  queryParams.page = page
  loadData()
}

// 打开新增对话框
function handleCreate() {
  isEdit.value = false
  dialogTitle.value = '新增用户'
  Object.assign(formData, {
    username: '', password: '', realName: '', phone: '', email: '',
    districtCode: '', deptId: null, status: 1, roleIds: []
  })
  loadRoles()
  dialogVisible.value = true
}

// 打开编辑对话框
function handleEdit(row) {
  isEdit.value = true
  dialogTitle.value = '编辑用户'
  currentId.value = row.id
  Object.assign(formData, {
    username: row.username,
    password: '',
    realName: row.realName,
    phone: row.phone || '',
    email: row.email || '',
    districtCode: row.districtCode || '',
    deptId: row.deptId,
    status: row.status,
    roleIds: row.roleCodes || []
  })
  loadRoles()
  dialogVisible.value = true
}

// 提交表单
async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  const data = { ...formData }
  if (isEdit.value) {
    delete data.username
    if (!data.password) delete data.password
    await updateUser(currentId.value, data)
    ElMessage.success('更新成功')
  } else {
    await createUser(data)
    ElMessage.success('创建成功')
  }
  dialogVisible.value = false
  loadData()
}

// 删除
async function handleDelete(row) {
  await ElMessageBox.confirm(`确定删除用户「${row.realName}」吗？`, '确认删除', {
    type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消'
  })
  await deleteUser(row.id)
  ElMessage.success('删除成功')
  loadData()
}

// 重置密码
async function handleResetPwd(row) {
  const { value } = await ElMessageBox.prompt('请输入新密码', '重置密码', {
    confirmButtonText: '确定', cancelButtonText: '取消',
    inputType: 'password', inputValidator: (v) => v && v.length >= 6 ? true : '密码至少6位'
  })
  await resetPassword(row.id, value)
  ElMessage.success('密码重置成功')
}

onMounted(() => {
  loadData()
})
</script>

<template>
  <div class="user-page">
    <!-- 搜索栏 -->
    <el-card style="margin-bottom:16px">
      <el-form :model="queryParams" inline>
        <el-form-item label="用户名">
          <el-input v-model="queryParams.username" placeholder="输入用户名" clearable style="width:160px" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="queryParams.realName" placeholder="输入姓名" clearable style="width:160px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width:120px">
            <el-option label="正常" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户列表</span>
          <el-button type="primary" :icon="Plus" @click="handleCreate">新增用户</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="用户名" width="130" />
        <el-table-column prop="realName" label="真实姓名" width="100" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="districtCode" label="行政区划" width="110" />
        <el-table-column label="角色" width="160">
          <template #default="{ row }">
            <el-tag v-for="r in row.roleCodes" :key="r" size="small" style="margin:2px">{{ r }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastLoginTime" label="最后登录" width="170" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" link size="small" :icon="Key" @click="handleResetPwd(row)">重置密码</el-button>
            <el-button type="danger" link size="small" :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top:16px;text-align:right">
        <el-pagination
          v-model:current-page="queryParams.page"
          :page-size="queryParams.size"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="550px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="用户名" prop="username" v-if="!isEdit">
          <el-input v-model="formData.username" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!isEdit">
          <el-input v-model="formData.password" type="password" show-password />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="formData.realName" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="formData.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="formData.email" />
        </el-form-item>
        <el-form-item label="行政区划">
          <el-input v-model="formData.districtCode" placeholder="如 411402" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="formData.status" :active-value="1" :inactive-value="0" active-text="正常" inactive-text="停用" />
        </el-form-item>
        <el-form-item label="角色">
          <el-checkbox-group v-model="formData.roleIds">
            <el-checkbox v-for="r in roles" :key="r.id" :label="r.id" :value="r.id">
              {{ r.roleName }}
            </el-checkbox>
          </el-checkbox-group>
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
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
