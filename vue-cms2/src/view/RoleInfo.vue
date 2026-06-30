<script setup lang="ts">
import {computed, nextTick, onBeforeUnmount, ref, watch} from 'vue'
import type {FormInstance, TagProps, TreeInstance} from 'element-plus'
import {ElMessage, ElMessageBox} from 'element-plus'
import {
  authorizeRole,
  createRole,
  deleteRole,
  getPermissionTree,
  getRoleInfoPage,
  getRolePermissionIds,
  updateRole
} from "@/http/role.ts";
import {hasPermission} from "@/util/permission.ts";

// --------------- 类型 ---------------
interface Role { id: number; name: string }

interface PermissionNode {
  id: number
  name: string
  menuType: string
  children?: PermissionNode[]
}

type TagType = TagProps['type']

// --------------- 角色列表 ---------------
const allRoles = ref<Role[]>([])
const searchKeyWord = ref('')
const currentPage = ref(1)
const pageSize = ref(5)
const total = ref(0)
let requestSeq = 0
let searchTimer: ReturnType<typeof setTimeout> | null = null

const roleDialogVisible = ref(false)
const roleDialogMode = ref<'add' | 'edit'>('add')
const roleFormRef = ref<FormInstance>()
const roleForm = ref({id: 0, name: ''})
const roleSaving = ref(false)

// --------------- 权限树 ---------------
const authorizeDialogVisible = ref(false)
const authorizeLoading = ref(false)
const permissionLoading = ref(false)
const currentRole = ref<Role | null>(null)
const permissionTree = ref<PermissionNode[]>([])
const permissionTreeRef = ref<TreeInstance>()
const permissionTreeProps = { label: 'name', children: 'children' }

// 【核心】用户显式勾选的节点 id 集合
const checkedIds = ref(new Set<number>())

// --------------- 常量 ---------------
const roleRules = { name: [{required: true, message: '请输入角色名称', trigger: 'blur'}] }
const permissionTypeTagMap: Record<string, TagType> = { DIRECTORY: 'primary', MENU: 'success', BUTTON: 'warning' }
const permissionTypeLabelMap: Record<string, string> = { DIRECTORY: '目录', MENU: '菜单', BUTTON: '按钮' }
const normalizePermissionType = (s: string) => (s || '').toUpperCase()
const getPermissionTagType = (s: string): TagType => permissionTypeTagMap[normalizePermissionType(s)] || 'info'
const getPermissionTypeLabel = (s: string) => permissionTypeLabelMap[normalizePermissionType(s)] || s

// --------------- 树工具函数 ---------------
const isLeaf = (n: PermissionNode) => !n.children || n.children.length === 0

/** 递归建 id → 节点 映射 */
const nodeMap = computed(() => {
  const m = new Map<number, PermissionNode>()
  const walk = (nodes: PermissionNode[]) => {
    for (const n of nodes) { m.set(n.id, n); if (n.children) walk(n.children) }
  }
  walk(permissionTree.value)
  return m
})

/** 收一个节点下的所有叶子 id */
const collectLeafIds = (node: PermissionNode): number[] => {
  if (isLeaf(node)) return [node.id]
  return (node.children || []).flatMap(collectLeafIds)
}

/** 递归判断某个节点子树的生效状态 */
const getSubtreeEffectiveState = (node: PermissionNode): 'full' | 'partial' | 'none' => {
  if (isLeaf(node)) {
    return checkedIds.value.has(node.id) ? 'full' : 'none'
  }

  const children = node.children || []
  if (children.length === 0) {
    return checkedIds.value.has(node.id) ? 'full' : 'none'
  }

  let allFull = true
  let anyNonNone = false

  for (const child of children) {
    if (checkedIds.value.has(child.id)) {
      // 子节点自己显式勾了，计数生效
      anyNonNone = true
      const subtreeState = getSubtreeEffectiveState(child)
      if (subtreeState !== 'full') allFull = false
    } else {
      const subtreeState = getSubtreeEffectiveState(child)
      if (subtreeState === 'partial') { allFull = false; anyNonNone = true }
      else if (subtreeState === 'full') { anyNonNone = true }
      else { allFull = false }
    }
  }

  if (!anyNonNone) return 'none'
  if (allFull) return 'full'
  return 'partial'
}

// --------------- 每个节点的勾选视觉态 ---------------
const getNodeCheckState = (id: number): { checked: boolean; indeterminate: boolean } => {
  const node = nodeMap.value.get(id)
  if (!node) return { checked: false, indeterminate: false }

  // 叶子节点：只看自己是否显式勾选
  if (isLeaf(node)) {
    return { checked: checkedIds.value.has(id), indeterminate: false }
  }

  // 非叶子节点：视觉态由子树决定
  // checkedIds 只影响「该节点的权限码是否保存」，不影响显示
  const state = getSubtreeEffectiveState(node)
  if (state === 'full')  return { checked: true,  indeterminate: false }
  if (state === 'partial') return { checked: false, indeterminate: true  }

  // 子树全空，但节点本身显式勾了 → 仍显示全选（"他可以勾"）
  if (checkedIds.value.has(id)) return { checked: true, indeterminate: false }

  return { checked: false, indeterminate: false }
}

/** 切换某个节点的显式勾选，不影响任何子节点 */
const handleNodeToggle = (id: number, val: boolean) => {
  const next = new Set(checkedIds.value)
  if (val) next.add(id); else next.delete(id)
  checkedIds.value = next
}

// --------------- 角色 CRUD ---------------
const getRoleData = async () => {
  const reqId = ++requestSeq
  const res = await getRoleInfoPage({ currentPage: currentPage.value, pageSize: pageSize.value, params: [{name: 'roleName', value: searchKeyWord.value}] })
  if (reqId !== requestSeq) return
  const {records = [], total: totalCount = 0} = res.data || {}
  allRoles.value = records; total.value = totalCount
}

const clearSearchTimer = () => { if (searchTimer) { clearTimeout(searchTimer); searchTimer = null } }
const scheduleGetRoleData = () => { clearSearchTimer(); searchTimer = setTimeout(getRoleData, 300) }
watch(searchKeyWord, () => { currentPage.value = 1; scheduleGetRoleData() }, {immediate: true})

const handleSizeChange = (v: number) => { clearSearchTimer(); pageSize.value = v; currentPage.value = 1; getRoleData() }
const handleCurrentChange = (v: number) => { clearSearchTimer(); currentPage.value = v; getRoleData() }
const openAddDialog = () => { roleDialogMode.value = 'add'; roleForm.value = {id: 0, name: ''}; roleDialogVisible.value = true }
const openEditDialog = (r: Role) => { roleDialogMode.value = 'edit'; roleForm.value = {...r}; roleDialogVisible.value = true }

const saveRole = async () => {
  await roleFormRef.value?.validate()
  roleSaving.value = true
  try {
    roleDialogMode.value === 'add'
      ? (await createRole({name: roleForm.value.name}), ElMessage.success('新增成功'))
      : (await updateRole(roleForm.value.id, {name: roleForm.value.name}), ElMessage.success('更新成功'))
    roleDialogVisible.value = false
    await getRoleData()
  } finally { roleSaving.value = false }
}

const handleDelete = async (id: number) => {
  await ElMessageBox.confirm('确定删除该角色吗？', '删除确认', {type: 'warning'})
  await deleteRole(id)
  ElMessage.success('删除成功')
  if (allRoles.value.length === 1 && currentPage.value > 1) currentPage.value -= 1
  await getRoleData()
}

// --------------- 权限树数据加载 ---------------
const getPermissionTreeData = async () => {
  const res = await getPermissionTree()
  permissionTree.value = res.data || []
}

// --------------- 打开授权弹窗 ---------------

/** 递归判断 savedIds 中是否存在某节点的有效后代（不只看叶子） */
const hasCheckedDescendant = (node: PermissionNode, savedSet: Set<number>): boolean => {
  for (const child of node.children || []) {
    if (savedSet.has(child.id)) return true
    if (hasCheckedDescendant(child, savedSet)) return true
  }
  return false
}

const handleAuthorize = async (role: Role) => {
  currentRole.value = role
  authorizeDialogVisible.value = true
  permissionLoading.value = true

  try {
    await getPermissionTreeData()
    const res = await getRolePermissionIds(role.id)
    const savedIds: number[] = res.data || []
    const savedSet = new Set(savedIds)

    const newChecked = new Set<number>()

    for (const id of savedIds) {
      const nd = nodeMap.value.get(id)
      if (!nd) continue

      if (isLeaf(nd)) {
        // 叶子 → 直接加入勾选
        newChecked.add(id)
      } else if (!hasCheckedDescendant(nd, savedSet)) {
        // 非叶子，但其所有后代都不在 savedIds 里 → 是被独立勾选的
        newChecked.add(id)
      }
      // 否则是非叶子且有后代被保存 → 半选/全选，不放入 checkedIds，视觉态自行推算
    }

    checkedIds.value = newChecked
    await nextTick()
  } finally {
    permissionLoading.value = false
  }
}

// --------------- 保存授权 ---------------

/** 递归收集保存时需要补全的上级节点 */
const collectEffectiveAncestors = (node: PermissionNode, ids: Set<number>) => {
  if (isLeaf(node)) return
  for (const child of node.children || []) {
    collectEffectiveAncestors(child, ids)
  }
  // 只要子树不是全空，该节点就应保存（半选或全选）
  const state = getSubtreeEffectiveState(node)
  if (state !== 'none' && !ids.has(node.id)) {
    ids.add(node.id)
  }
}

const handleSaveAuthorize = async () => {
  if (!currentRole.value) return
  authorizeLoading.value = true
  try {
    const ids = new Set(checkedIds.value)

    // 递归补全所有生效的父级节点
    for (const topNode of permissionTree.value) {
      collectEffectiveAncestors(topNode, ids)
    }

    await authorizeRole({ roleId: currentRole.value.id, permissionIds: [...ids] })
    ElMessage.success('授权保存成功')
    authorizeDialogVisible.value = false
  } finally { authorizeLoading.value = false }
}

const handleAuthorizeDialogClosed = () => {
  checkedIds.value = new Set()
  currentRole.value = null
}

onBeforeUnmount(clearSearchTimer)
</script>

<template>
  <div class="role-management">
    <el-card shadow="never" class="search-card">
      <el-input v-model="searchKeyWord" placeholder="请输入角色名称搜索" clearable class="search-input"/>
      <el-button type="primary" :disabled="!hasPermission('role:add')" @click="openAddDialog">新增角色</el-button>
    </el-card>

    <el-table :data="allRoles" border style="width: 100%">
      <el-table-column prop="id" label="角色ID" width="120"/>
      <el-table-column prop="name" label="角色名称"/>
      <el-table-column label="操作" width="280">
        <template #default="scope">
          <el-button size="small" type="primary" :disabled="!hasPermission('role:edit')" @click="openEditDialog(scope.row)">编辑</el-button>
          <el-button size="small" type="success" :disabled="!hasPermission('role:assign-permission')" @click="handleAuthorize(scope.row)">授权</el-button>
          <el-button size="small" type="danger" :disabled="!hasPermission('role:delete')" @click="handleDelete(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="currentPage" v-model:page-size="pageSize" :total="total"
        layout="total, sizes, prev, pager, next, jumper" :page-sizes="[5, 10, 20]"
        @size-change="handleSizeChange" @current-change="handleCurrentChange"
      />
    </div>

    <el-dialog v-model="roleDialogVisible" :title="roleDialogMode === 'add' ? '新增角色' : '编辑角色'" width="420px">
      <el-form ref="roleFormRef" :model="roleForm" :rules="roleRules" label-width="90px">
        <el-form-item label="角色名称" prop="name">
          <el-input v-model="roleForm.name" placeholder="请输入角色名称"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="roleSaving" @click="saveRole">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="authorizeDialogVisible"
      :title="currentRole ? `角色授权 - ${currentRole.name}` : '角色授权'"
      width="640px"
      @closed="handleAuthorizeDialogClosed"
    >
      <div v-loading="permissionLoading" class="permission-tree-wrapper">
        <el-empty v-if="!permissionLoading && permissionTree.length === 0" description="暂无权限数据"/>
        <el-tree
          v-else
          ref="permissionTreeRef"
          :data="permissionTree"
          :props="permissionTreeProps"
          node-key="id"
          default-expand-all
        >
          <template #default="{ node, data }">
            <div
              class="permission-tree-node"
              :class="{ 'is-leaf': isLeaf(data) }"
            >
              <el-checkbox
                :model-value="getNodeCheckState(data.id).checked"
                :indeterminate="getNodeCheckState(data.id).indeterminate"
                @click.stop
                @change="(val: unknown) => handleNodeToggle(data.id, !!val)"
              />
              <span class="permission-name">{{ node.label }}</span>
              <el-tag class="permission-type-tag" size="small" :type="getPermissionTagType(data.menuType)">
                {{ getPermissionTypeLabel(data.menuType) }}
              </el-tag>
            </div>
          </template>
        </el-tree>
      </div>
      <template #footer>
        <el-button @click="authorizeDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="authorizeLoading" @click="handleSaveAuthorize">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.role-management { padding: 20px; }
.search-card :deep(.el-card__body) { display: flex; gap: 12px; }
.search-card { margin-bottom: 20px; }
.search-input { width: 300px; }
.pagination-wrapper { margin-top: 20px; display: flex; justify-content: flex-end; }
.permission-tree-wrapper {
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 6px;
  max-height: 420px;
  overflow-y: auto;
  padding: 10px 12px;
}
.permission-tree-node {
  align-items: center;
  display: flex;
  gap: 8px;
  width: 100%;
}
.permission-name { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.permission-type-tag { margin-left: auto; }
</style>
