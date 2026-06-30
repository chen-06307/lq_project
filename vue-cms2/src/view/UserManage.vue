<script setup lang="ts">
import {onBeforeUnmount, ref, watch} from 'vue'
import type {FormInstance} from 'element-plus'
import {ElMessage, ElMessageBox} from 'element-plus'
import {createUser, deleteUser, getUserInfoPage, getUserRoleIds, updateUser} from '@/http/user.ts'
import {getRoleInfoPage} from '@/http/role.ts'
import {hasPermission} from '@/util/permission.ts'

interface UserRow {
  id: number
  username: string
  roleName: string
}

interface RoleOption {
  id: number
  name: string
}

const tableData = ref<UserRow[]>([])
const roleOptions = ref<RoleOption[]>([])
const currentPage = ref(1)
const pageSize = ref(5)
const total = ref(0)
let requestSeq = 0
let searchTimer: ReturnType<typeof setTimeout> | null = null

const keyWord = ref({
  username: '',
  roleName: ''
})

const dialogVisible = ref(false)
const dialogMode = ref<'add' | 'edit'>('add')
const formRef = ref<FormInstance>()
const saving = ref(false)
const form = ref({
  id: 0,
  username: '',
  password: '',
  roleIds: [] as number[]
})

const rules = {
  username: [{required: true, message: '请输入用户名', trigger: 'blur'}]
}

const getUserData = async () => {
  const requestId = ++requestSeq
  const data = {
    currentPage: currentPage.value,
    pageSize: pageSize.value,
    params: [
      {name: 'username', value: keyWord.value.username},
      {name: 'roleName', value: keyWord.value.roleName}
    ]
  }

  const res: any = await getUserInfoPage(data)
  if (requestId !== requestSeq) {
    return
  }
  const {records = [], total: totalCount = 0} = res.data || {}
  tableData.value = records
  total.value = totalCount
}

const clearSearchTimer = () => {
  if (searchTimer) {
    clearTimeout(searchTimer)
    searchTimer = null
  }
}

const scheduleGetUserData = () => {
  clearSearchTimer()
  searchTimer = setTimeout(() => {
    getUserData()
  }, 300)
}

const loadRoleOptions = async () => {
  const res: any = await getRoleInfoPage({
    currentPage: 1,
    pageSize: 1000,
    params: [{name: 'roleName', value: ''}]
  })
  roleOptions.value = res.data?.records || []
}

watch(keyWord, () => {
  currentPage.value = 1
  scheduleGetUserData()
}, {deep: true, immediate: true})

const handleSizeChange = (val: number) => {
  clearSearchTimer()
  pageSize.value = val
  currentPage.value = 1
  getUserData()
}

const handleCurrentChange = (val: number) => {
  clearSearchTimer()
  currentPage.value = val
  getUserData()
}

const openAddDialog = async () => {
  dialogMode.value = 'add'
  form.value = {id: 0, username: '', password: '', roleIds: []}
  await loadRoleOptions()
  dialogVisible.value = true
}

const openEditDialog = async (user: UserRow) => {
  dialogMode.value = 'edit'
  await loadRoleOptions()
  const res: any = await getUserRoleIds(user.id)
  form.value = {
    id: user.id,
    username: user.username,
    password: '',
    roleIds: res.data || []
  }
  dialogVisible.value = true
}

const saveUser = async () => {
  await formRef.value?.validate()
  saving.value = true
  try {
    const password = form.value.password.trim()
    const payload: { username: string; roleIds: number[]; password?: string } = {
      username: form.value.username,
      roleIds: form.value.roleIds
    }
    if (password) {
      payload.password = password
    }
    if (dialogMode.value === 'add') {
      await createUser(payload)
      ElMessage.success('新增成功')
    } else {
      await updateUser(form.value.id, payload)
      ElMessage.success('更新成功')
    }
    dialogVisible.value = false
    await getUserData()
  } finally {
    saving.value = false
  }
}

const handleDelete = async (id: number) => {
  await ElMessageBox.confirm('确定删除该用户吗？', '删除确认', {type: 'warning'})
  await deleteUser(id)
  ElMessage.success('删除成功')
  if (tableData.value.length === 1 && currentPage.value > 1) {
    currentPage.value -= 1
  }
  await getUserData()
}

onBeforeUnmount(() => {
  clearSearchTimer()
})
</script>

<template>
  <div class="user-management">
    <el-card shadow="never" class="search-card">
      <el-input v-model="keyWord.username" placeholder="请输入用户名搜索" clearable class="search-input"/>
      <el-input v-model="keyWord.roleName" placeholder="请输入角色名搜索" clearable class="search-input"/>
      <el-button type="primary" :disabled="!hasPermission('user:add')" @click="openAddDialog">新增用户</el-button>
    </el-card>

    <el-table :data="tableData" border style="width: 100%">
      <el-table-column prop="id" label="用户ID" width="120"/>
      <el-table-column prop="username" label="用户名" width="180"/>
      <el-table-column prop="roleName" label="角色名称"/>
      <el-table-column label="操作" width="220">
        <template #default="scope">
          <el-button size="small" type="primary" :disabled="!hasPermission('user:edit')" @click="openEditDialog(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" :disabled="!hasPermission('user:delete')" @click="handleDelete(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrapper">
      <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          :page-sizes="[5, 10, 20]"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogMode === 'add' ? '新增用户' : '编辑用户'" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名"/>
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password :placeholder="dialogMode === 'add' ? '默认 123456' : '不填则不修改'"/>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.roleIds" multiple clearable placeholder="请选择角色" style="width: 100%">
            <el-option v-for="role in roleOptions" :key="role.id" :label="role.name" :value="role.id"/>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveUser">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.user-management {
  padding: 20px;
}

.search-card {
  margin-bottom: 20px;
}

.search-card :deep(.el-card__body) {
  display: flex;
  gap: 12px;
}

.search-input {
  width: 240px;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
