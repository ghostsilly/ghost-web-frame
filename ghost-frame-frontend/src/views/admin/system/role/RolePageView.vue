<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'
import { listMenus } from '../../../../api/admin/system/menu'
import {
  deletePermissionRole,
  getPermissionRole,
  pagePermissionRoles,
  savePermissionRole,
} from '../../../../api/admin/system/role'
import { roleStatusLabel } from '../../../../constants/admin/system/role'

const MENU_EXPAND_LEVEL = 3

const loading = ref(false)
const saving = ref(false)
const records = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref()
const menuTree = ref([])
const menuTreeKey = ref(0)
const menuTreeRef = ref()
const checkedMenuIds = ref([])
const expandedMenuIds = ref([])

const query = reactive({
  pageNum: 1,
  pageSize: 20,
  roleName: '',
})

const form = reactive(emptyForm())

const dialogTitle = computed(() => (form.id ? '编辑角色' : '新增角色'))

const rules = {
  name: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入角色编码', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
}

function emptyForm() {
  return {
    id: null,
    name: '',
    code: '',
    status: 'ENABLED',
    remark: '',
  }
}

function resetForm(source) {
  const next = source ?? emptyForm()
  form.id = next.id ?? null
  form.name = next.name ?? ''
  form.code = next.code ?? ''
  form.status = next.status ?? 'ENABLED'
  form.remark = next.remark ?? ''
}

function buildMenuTree(list) {
  const nodes = list.map((item) => ({ ...item }))
  const byId = new Map(nodes.map((item) => [item.id, item]))
  const roots = []
  for (const item of nodes) {
    const parent = item.parentId != null ? byId.get(item.parentId) : undefined
    if (!parent || parent.id === item.id) {
      roots.push(item)
      continue
    }
    if (!parent.children) {
      parent.children = []
    }
    parent.children.push(item)
  }
  sortMenuNodes(roots)
  return roots
}

function sortMenuNodes(nodes) {
  nodes.sort((a, b) => (a.sortOrder ?? 0) - (b.sortOrder ?? 0) || a.id - b.id)
  for (const item of nodes) {
    if (item.children?.length) {
      sortMenuNodes(item.children)
    }
  }
}

function formatTime(value) {
  if (!value) {
    return ''
  }
  return String(value).replace('T', ' ').slice(0, 19)
}

async function load() {
  loading.value = true
  try {
    const data = await pagePermissionRoles({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      roleName: query.roleName || undefined,
    })
    records.value = data?.records ?? []
    total.value = Number(data?.total ?? 0)
  } catch (err) {
    records.value = []
    total.value = 0
    ElMessage.error(err.message || '查询角色失败')
  } finally {
    loading.value = false
  }
}

function search() {
  query.pageNum = 1
  load()
}

function reset() {
  query.roleName = ''
  query.pageNum = 1
  load()
}

function onPageChange(page) {
  query.pageNum = page
  load()
}

function onSizeChange(size) {
  query.pageSize = size
  query.pageNum = 1
  load()
}

function expandedKeysToLevel(tree, level) {
  const keys = []
  const walk = (nodes, depth) => {
    for (const node of nodes) {
      if (depth >= level || !node.children?.length) {
        continue
      }
      keys.push(node.id)
      walk(node.children, depth + 1)
    }
  }
  walk(tree, 1)
  return keys
}

function boundLeafIds(tree, boundIds) {
  const idSet = new Set(boundIds)
  const leaves = []
  const walk = (nodes) => {
    for (const node of nodes) {
      if (node.children?.length) {
        walk(node.children)
        continue
      }
      if (idSet.has(node.id)) {
        leaves.push(node.id)
      }
    }
  }
  walk(tree)
  return leaves
}

async function loadMenuTree(boundIds = []) {
  const list = await listMenus()
  const tree = buildMenuTree(list ?? [])
  checkedMenuIds.value = boundLeafIds(tree, boundIds)
  expandedMenuIds.value = expandedKeysToLevel(tree, MENU_EXPAND_LEVEL)
  menuTreeKey.value += 1
  menuTree.value = tree
}

async function openCreate() {
  resetForm()
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    await loadMenuTree()
  } catch (err) {
    ElMessage.error(err.message || '查询菜单失败')
  } finally {
    dialogLoading.value = false
  }
}

async function openEdit(row) {
  resetForm(row)
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    const data = await getPermissionRole(row.id)
    if (!data?.id) {
      dialogVisible.value = false
      ElMessage.error('角色不存在')
      return
    }
    resetForm(data)
    await loadMenuTree((data.bindMenuVOList ?? []).map((item) => item.id))
  } catch (err) {
    dialogVisible.value = false
    ElMessage.error(err.message || '获取角色失败')
  } finally {
    dialogLoading.value = false
  }
}

function checkedMenus() {
  const tree = menuTreeRef.value
  if (!tree) {
    return []
  }
  // 父节点只勾了部分子节点时是半选，授权也要带上，否则目录不会入库
  return tree.getCheckedNodes(false, true).map((node) => ({
    menuId: node.id,
    menuName: node.name,
    menuType: node.type,
    routeName: node.routeName || null,
  }))
}

function toPayload() {
  return {
    roleId: form.id ?? undefined,
    roleName: form.name.trim(),
    roleCode: form.code.trim(),
    status: form.status,
    remark: form.remark.trim(),
    roleBindMenuDTOList: checkedMenus(),
  }
}

async function submit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) {
    return
  }
  saving.value = true
  try {
    const message = await savePermissionRole(toPayload())
    ElMessage.success(message || (form.id ? '更新成功' : '新增成功'))
    dialogVisible.value = false
    await load()
  } catch (err) {
    ElMessage.error(err.message || '保存角色失败')
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除角色「${row.name}」？`, '删除角色', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      confirmButtonClass: 'el-button--danger',
    })
  } catch {
    return
  }
  try {
    const message = await deletePermissionRole(row.id)
    ElMessage.success(message || '删除成功')
    if (records.value.length === 1 && query.pageNum > 1) {
      query.pageNum -= 1
    }
    await load()
  } catch (err) {
    ElMessage.error(err.message || '删除角色失败')
  }
}

onMounted(load)
</script>

<template>
  <div class="role-page">
    <el-card shadow="never">
      <el-form :inline="true" @submit.prevent="search">
        <el-form-item label="角色名称">
          <el-input v-model="query.roleName" clearable placeholder="角色名称" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">查询</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>

      <div class="toolbar">
        <el-button type="primary" @click="openCreate">新增</el-button>
      </div>

      <el-table v-loading="loading" :data="records" border>
        <el-table-column prop="name" label="角色名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="code" label="角色编码" min-width="140" show-overflow-tooltip />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'DISABLED' ? 'info' : 'success'">
              {{ roleStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="备注" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.remark">{{ row.remark }}</span>
            <span v-else class="cell-empty">—</span>
          </template>
        </el-table-column>
        <el-table-column label="更新时间" width="180">
          <template #default="{ row }">{{ formatTime(row.updatedDate) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <div class="row-actions">
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="remove(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next"
          :current-page="query.pageNum"
          :page-size="query.pageSize"
          :page-sizes="[20, 50, 100]"
          :total="total"
          @current-change="onPageChange"
          @size-change="onSizeChange"
        />
      </div>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="820px"
      align-center
    >
      <div v-loading="dialogLoading" class="role-dialog-body">
        <el-form ref="formRef" class="role-form" :model="form" :rules="rules" label-width="88px">
          <el-form-item label="角色名称" prop="name">
            <el-input v-model="form.name" maxlength="50" placeholder="角色名称" />
          </el-form-item>
          <el-form-item label="角色编码" prop="code">
            <el-input v-model="form.code" maxlength="50" placeholder="角色编码" />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="form.status" placeholder="状态">
              <el-option label="启用" value="ENABLED" />
              <el-option label="停用" value="DISABLED" />
            </el-select>
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="form.remark" type="textarea" :rows="4" maxlength="255" placeholder="备注" />
          </el-form-item>
        </el-form>
        <section class="menu-grant">
          <div class="menu-grant-title">菜单授权</div>
          <el-tree
            ref="menuTreeRef"
            :key="menuTreeKey"
            class="menu-grant-tree"
            :data="menuTree"
            node-key="id"
            show-checkbox
            :default-expanded-keys="expandedMenuIds"
            :default-checked-keys="checkedMenuIds"
            :props="{ label: 'name', children: 'children' }"
            empty-text="暂无菜单"
          />
        </section>
      </div>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" :disabled="dialogLoading" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.toolbar {
  margin-bottom: 12px;
}

.row-actions {
  display: inline-flex;
  align-items: center;
  white-space: nowrap;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.cell-empty {
  color: var(--el-text-color-placeholder);
}

.role-dialog-body {
  display: flex;
  align-items: stretch;
  gap: 20px;
  min-height: 120px;
}

.role-form {
  flex: 1;
  min-width: 0;
}

.role-form :deep(.el-select) {
  width: 100%;
}

.role-form :deep(.el-form-item:last-child) {
  margin-bottom: 0;
}

.menu-grant {
  display: flex;
  flex-direction: column;
  width: 320px;
  flex-shrink: 0;
  border: 1px solid var(--el-border-color-lighter);
  border-radius: var(--el-border-radius-base);
  background: var(--el-fill-color-blank);
}

.menu-grant-title {
  padding: 10px 12px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.menu-grant-tree {
  flex: 1;
  min-height: 240px;
  max-height: 360px;
  overflow: auto;
  padding: 8px 4px 8px 0;
}
</style>
