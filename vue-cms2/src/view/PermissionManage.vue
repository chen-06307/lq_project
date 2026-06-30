<script setup lang="ts">
import {computed, onBeforeUnmount, onMounted, reactive, ref, watch} from 'vue'
import type {FormInstance, FormRules, TagProps} from 'element-plus'
import {ElMessage, ElMessageBox} from 'element-plus'
import {
  createPermission,
  deletePermission,
  getPermissionPage,
  getPermissionTree,
  updatePermission,
  type PermissionPayload,
} from '@/http/permission.ts'
import {hasPermission} from '@/util/permission.ts'

interface PermissionItem {
  id: number
  name: string
  menuType: string
  code?: string
  path?: string
  parentId: number
  sort: number
  createTime?: string
  children?: PermissionItem[]
}

interface PermissionForm {
  name: string
  menuType: string
  code: string
  path: string
  parentId: number
  sort: number
}

interface ParentOption {
  id: number
  label: string
  disabled: boolean
}

type TagType = TagProps['type']

const emptyPermissionForm = (): PermissionForm => ({
  name: '',
  menuType: 'MENU',
  code: '',
  path: '',
  parentId: 0,
  sort: 0,
})

const permissionTypeOptions = [
  {label: '目录', value: 'DIRECTORY'},
  {label: '菜单', value: 'MENU'},
  {label: '按钮', value: 'BUTTON'},
]

const permissionTypeTextMap: Record<string, string> = {
  DIRECTORY: '目录',
  MENU: '菜单',
  BUTTON: '按钮',
}

const permissionTypeTagMap: Record<string, TagType> = {
  DIRECTORY: 'primary',
  MENU: 'success',
  BUTTON: 'warning',
}

const rules: FormRules<PermissionForm> = {
  name: [{required: true, message: '请输入权限名称', trigger: 'blur'}],
  menuType: [{required: true, message: '请选择权限类型', trigger: 'change'}],
}

const tableLoading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const formRef = ref<FormInstance>()
const editingId = ref<number | null>(null)
const permissionList = ref<PermissionItem[]>([])
const permissionTree = ref<PermissionItem[]>([])
const currentPage = ref(1)
const pageSize = ref(5)
const total = ref(0)
let requestSeq = 0
let searchTimer: ReturnType<typeof setTimeout> | null = null
const permissionForm = ref<PermissionForm>(emptyPermissionForm())
const queryForm = reactive({
  name: '',
  code: '',
  menuType: '',
})

const normalizeMenuType = (menuType?: string) => (menuType || '').toUpperCase()

const formatDateTime = (value?: string) => {
  if (!value) {
    return '-'
  }
  return value.replace('T', ' ').slice(0, 19)
}

const collectChildIds = (permission: PermissionItem, ids: Set<number>) => {
  permission.children?.forEach((child) => {
    ids.add(child.id)
    collectChildIds(child, ids)
  })
}

const editingDescendantIds = computed(() => {
  const ids = new Set<number>()
  if (!editingId.value) {
    return ids
  }

  const findEditingNode = (permissions: PermissionItem[]) => {
    for (const permission of permissions) {
      if (permission.id === editingId.value) {
        collectChildIds(permission, ids)
        return true
      }
      if (findEditingNode(permission.children || [])) {
        return true
      }
    }
    return false
  }

  findEditingNode(permissionTree.value)
  return ids
})

const flattenPermissions = (permissions: PermissionItem[], level = 0): ParentOption[] => {
  return permissions.flatMap((permission) => {
    const disabled = permission.id === editingId.value || editingDescendantIds.value.has(permission.id)
    return [
      {
        id: permission.id,
        label: `${'　'.repeat(level)}${level > 0 ? '└ ' : ''}${permission.name}`,
        disabled,
      },
      ...flattenPermissions(permission.children || [], level + 1),
    ]
  })
}

const parentOptions = computed(() => flattenPermissions(permissionTree.value))

const parentNameMap = computed(() => {
  const map = new Map<number, string>()
  const walk = (permissions: PermissionItem[]) => {
    permissions.forEach((permission) => {
      map.set(permission.id, permission.name)
      walk(permission.children || [])
    })
  }
  walk(permissionTree.value)
  return map
})

const getPermissions = async () => {
  const requestId = ++requestSeq
  tableLoading.value = true
  try {
    const result: any = await getPermissionPage({
      currentPage: currentPage.value,
      pageSize: pageSize.value,
      params: [
        {name: 'name', value: queryForm.name},
        {name: 'code', value: queryForm.code},
        {name: 'menuType', value: queryForm.menuType},
      ],
    })
    if (requestId !== requestSeq) {
      return
    }
    permissionList.value = result.data?.records || []
    total.value = Number(result.data?.total || 0)
  } finally {
    if (requestId === requestSeq) {
      tableLoading.value = false
    }
  }
}

const clearSearchTimer = () => {
  if (searchTimer) {
    clearTimeout(searchTimer)
    searchTimer = null
  }
}

const scheduleGetPermissions = () => {
  clearSearchTimer()
  searchTimer = setTimeout(() => {
    getPermissions()
  }, 300)
}

const getPermissionTreeData = async () => {
  const result: any = await getPermissionTree()
  permissionTree.value = result.data || []
}

const handleSizeChange = (size: number) => {
  clearSearchTimer()
  pageSize.value = size
  currentPage.value = 1
  getPermissions()
}

const handleCurrentChange = (page: number) => {
  clearSearchTimer()
  currentPage.value = page
  getPermissions()
}

const openPermissionDialog = async (row?: PermissionItem) => {
  editingId.value = row?.id || null
  permissionForm.value = row
      ? {
        name: row.name,
        menuType: normalizeMenuType(row.menuType),
        code: row.code || '',
        path: row.path || '',
        parentId: row.parentId || 0,
        sort: row.sort || 0,
      }
      : emptyPermissionForm()
  await getPermissionTreeData()
  formRef.value?.clearValidate()
  dialogVisible.value = true
}

const submitPermission = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) {
    return
  }

  saving.value = true
  try {
    const payload: PermissionPayload = {
      name: permissionForm.value.name,
      menuType: permissionForm.value.menuType,
      code: permissionForm.value.code,
      path: permissionForm.value.path,
      parentId: permissionForm.value.parentId,
      sort: permissionForm.value.sort,
    }

    const result: any = editingId.value
        ? await updatePermission(editingId.value, payload)
        : await createPermission(payload)

    ElMessage.success(result.message || (editingId.value ? '权限已更新' : '权限已新增'))
    dialogVisible.value = false
    await Promise.all([getPermissions(), getPermissionTreeData()])
  } finally {
    saving.value = false
  }
}

const handleDelete = async (row: PermissionItem) => {
  await ElMessageBox.confirm(`确认删除权限“${row.name}”吗？`, '删除确认', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning',
  })

  const result: any = await deletePermission(row.id)
  ElMessage.success(result.message || '权限已删除')
  if (permissionList.value.length === 1 && currentPage.value > 1) {
    currentPage.value -= 1
  }
  await Promise.all([getPermissions(), getPermissionTreeData()])
}

watch(queryForm, () => {
  currentPage.value = 1
  scheduleGetPermissions()
}, {deep: true, immediate: true})

onMounted(async () => {
  await getPermissionTreeData()
})

onBeforeUnmount(() => {
  clearSearchTimer()
})
</script>

<template>
  <div class="permission-management">
    <el-card shadow="never" class="search-card">
      <el-input
          v-model="queryForm.name"
          clearable
          placeholder="请输入权限名称"
          class="search-input"
      />
      <el-input
          v-model="queryForm.code"
          clearable
          placeholder="请输入权限标识"
          class="search-input"
      />
      <el-select v-model="queryForm.menuType" clearable placeholder="全部类型" class="type-select">
        <el-option v-for="item in permissionTypeOptions" :key="item.value" :label="item.label" :value="item.value"/>
      </el-select>
      <el-button type="primary" :disabled="!hasPermission('permission:add')" @click="openPermissionDialog()">
        新增权限
      </el-button>
    </el-card>

    <el-table v-loading="tableLoading" :data="permissionList" border style="width: 100%">
      <el-table-column prop="id" label="权限ID" width="90"/>
      <el-table-column prop="name" label="权限名称" min-width="150" show-overflow-tooltip/>
      <el-table-column label="类型" width="110">
        <template #default="{ row }">
          <el-tag :type="permissionTypeTagMap[normalizeMenuType(row.menuType)] || 'info'" size="small">
            {{ permissionTypeTextMap[normalizeMenuType(row.menuType)] || row.menuType }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="code" label="权限标识" min-width="180" show-overflow-tooltip>
        <template #default="{ row }">{{ row.code || '-' }}</template>
      </el-table-column>
      <el-table-column prop="path" label="路由路径" min-width="170" show-overflow-tooltip>
        <template #default="{ row }">{{ row.path || '-' }}</template>
      </el-table-column>
      <el-table-column label="父级权限" min-width="140" show-overflow-tooltip>
        <template #default="{ row }">{{ parentNameMap.get(row.parentId) || '顶级权限' }}</template>
      </el-table-column>
      <el-table-column prop="sort" label="排序" width="90"/>
      <el-table-column label="创建时间" width="170">
        <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="170" fixed="right">
        <template #default="{ row }">
          <el-button
              type="primary"
              size="small"
              :disabled="!hasPermission('permission:edit')"
              @click="openPermissionDialog(row)"
          >
            编辑
          </el-button>
          <el-button
              type="danger"
              size="small"
              :disabled="!hasPermission('permission:delete')"
              @click="handleDelete(row)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrapper">
      <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[5, 10, 20]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
      />
    </div>

    <el-dialog
        v-model="dialogVisible"
        :title="editingId ? '编辑权限' : '新增权限'"
        width="560px"
        destroy-on-close
        align-center
    >
      <el-form ref="formRef" :model="permissionForm" :rules="rules" label-width="92px">
        <el-form-item label="权限名称" prop="name">
          <el-input v-model="permissionForm.name" maxlength="50" placeholder="请输入权限名称"/>
        </el-form-item>
        <el-form-item label="权限类型" prop="menuType">
          <el-select v-model="permissionForm.menuType" placeholder="请选择权限类型" style="width: 100%">
            <el-option v-for="item in permissionTypeOptions" :key="item.value" :label="item.label" :value="item.value"/>
          </el-select>
        </el-form-item>
        <el-form-item label="父级权限">
          <el-select v-model="permissionForm.parentId" filterable placeholder="请选择父级权限" style="width: 100%">
            <el-option label="顶级权限" :value="0"/>
            <el-option
                v-for="option in parentOptions"
                :key="option.id"
                :label="option.label"
                :value="option.id"
                :disabled="option.disabled"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="权限标识">
          <el-input v-model="permissionForm.code" maxlength="100" placeholder="例如 role:add"/>
        </el-form-item>
        <el-form-item label="路由路径">
          <el-input v-model="permissionForm.path" maxlength="255" placeholder="例如 /permission/list"/>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="permissionForm.sort" :min="0" :max="9999" controls-position="right"/>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitPermission">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.permission-management {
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

.type-select {
  width: 160px;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
