<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'
import {
  bindMenuApi,
  deleteMenu,
  getMenu,
  getMenuApis,
  listMenus,
  saveMenu,
  unbindMenuApi,
  updateMenu,
} from '../../../../api/admin/system/menu'
import { menuStatusLabel, menuTypeLabel } from '../../../../constants/admin/system/menu'

const METHOD_TAG = {
  GET: 'success',
  POST: 'primary',
  PUT: 'warning',
  PATCH: 'warning',
  DELETE: 'danger',
}

const loading = ref(false)
const saving = ref(false)
const records = ref([])
const menuList = ref([])
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref()
const apiVisible = ref(false)
const apiLoading = ref(false)
const apiMenuId = ref(null)
const apiMenuName = ref('')
const bindingApiId = ref(null)
const unbindingApiId = ref(null)
const bindingApis = ref([])
const notBindingApis = ref([])

const apiQuery = reactive({
  method: '',
  path: '',
  module: '',
})

const query = reactive({
  menuName: '',
})

const form = reactive(emptyForm())

const dialogTitle = computed(() => (form.id ? '编辑菜单' : '新增菜单'))

const filteredNotBindingApis = computed(() => {
  const method = apiQuery.method
  const path = apiQuery.path.trim().toLowerCase()
  const moduleName = apiQuery.module.trim().toLowerCase()
  return notBindingApis.value.filter((item) => {
    const methodMatched = !method || item.method === method
    const pathMatched = !path || String(item.path || '').toLowerCase().includes(path)
    const moduleMatched = !moduleName
      || String(item.module || '').toLowerCase().includes(moduleName)
    return methodMatched && pathMatched && moduleMatched
  })
})

const apiModuleOptions = computed(() => {
  const names = new Set()
  for (const item of [...bindingApis.value, ...notBindingApis.value]) {
    const name = String(item.module || '').trim()
    if (name) {
      names.add(name)
    }
  }
  return [...names].sort((a, b) => a.localeCompare(b, 'zh-CN'))
})

const parentChoices = computed(() => {
  const blocked = form.id ? collectDescendantIds(form.id, menuList.value) : new Set()
  if (form.id) {
    blocked.add(form.id)
  }
  return menuList.value.filter((item) => !blocked.has(item.id))
})

const nameById = computed(() => {
  const map = new Map()
  for (const item of menuList.value) {
    map.set(item.id, item.name)
  }
  return map
})

const treeData = computed(() => buildMenuTree(records.value))

const defaultExpandLevel = 3
const expandInitialized = ref(false)
const tableRef = ref()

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

function expandKeys(nodes, level, depth = 1, keys = []) {
  for (const item of nodes) {
    if (depth < level && item.children?.length) {
      keys.push(String(item.id))
      expandKeys(item.children, level, depth + 1, keys)
    }
  }
  return keys
}

async function expandDefault(nodes) {
  const searching = Boolean(query.menuName.trim())
  if (expandInitialized.value && !searching) {
    return
  }
  expandInitialized.value = true
  const keys = new Set(expandKeys(nodes, searching ? 99 : defaultExpandLevel))
  await nextTick()
  const walk = (list) => {
    for (const item of list) {
      if (keys.has(String(item.id))) {
        tableRef.value?.toggleRowExpansion(item, true)
      }
      if (item.children?.length) {
        walk(item.children)
      }
    }
  }
  walk(nodes)
}

function sortMenuNodes(nodes) {
  nodes.sort((a, b) => (a.sortOrder ?? 0) - (b.sortOrder ?? 0) || a.id - b.id)
  for (const item of nodes) {
    if (item.children?.length) {
      sortMenuNodes(item.children)
    }
  }
}

const rules = {
  name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
  routeName: [{
    validator: validateRouteName,
    trigger: 'blur',
  }],
}

function validateRouteName(_rule, value, callback) {
  if (form.type === 'PAGE' && !String(value || '').trim()) {
    callback(new Error('请输入路由名'))
    return
  }
  callback()
}

function emptyForm() {
  return {
    id: null,
    parentId: null,
    name: '',
    type: 'DIR',
    routeName: '',
    sortOrder: 0,
    status: 'ENABLED',
    remark: '',
  }
}

function formatTime(value) {
  if (!value) {
    return ''
  }
  return String(value).replace('T', ' ').slice(0, 19)
}

function parentLabel(parentId) {
  if (parentId == null) {
    return ''
  }
  return nameById.value.get(parentId) ?? String(parentId)
}

function parentOptionLabel(item) {
  const parentName = parentLabel(item.parentId)
  return parentName ? `${parentName} / ${item.name}` : item.name
}

function collectDescendantIds(rootId, list) {
  const ids = new Set()
  const walk = (id) => {
    for (const item of list) {
      if (item.parentId === id && !ids.has(item.id)) {
        ids.add(item.id)
        walk(item.id)
      }
    }
  }
  walk(rootId)
  return ids
}

function filterMenusWithAncestors(list, keyword) {
  const text = String(keyword || '').trim().toLowerCase()
  if (!text) {
    return list
  }
  const byId = new Map(list.map((item) => [item.id, item]))
  const keep = new Set()
  for (const item of list) {
    if (!String(item.name || '').toLowerCase().includes(text)) {
      continue
    }
    let current = item
    while (current && !keep.has(current.id)) {
      keep.add(current.id)
      current = current.parentId != null ? byId.get(current.parentId) : undefined
    }
  }
  return list.filter((item) => keep.has(item.id))
}

function typeTag(type) {
  if (type === 'DIR') {
    return 'info'
  }
  if (type === 'BUTTON') {
    return 'warning'
  }
  return 'primary'
}

function methodTag(method) {
  return METHOD_TAG[method] ?? 'info'
}

function resetForm(source) {
  const next = source ?? emptyForm()
  form.id = next.id ?? null
  form.parentId = next.parentId ?? null
  form.name = next.name ?? ''
  form.type = next.type ?? 'DIR'
  form.routeName = next.type === 'PAGE' ? (next.routeName ?? '') : ''
  form.sortOrder = next.sortOrder ?? 0
  form.status = next.status ?? 'ENABLED'
  form.remark = next.remark ?? ''
}

function nextSortOrder(parentId) {
  const siblings = menuList.value.filter((item) => (item.parentId ?? null) === (parentId ?? null))
  if (!siblings.length) {
    return 0
  }
  return siblings.reduce((max, item) => Math.max(max, item.sortOrder ?? 0), 0) + 1
}

function onParentChange(parentId) {
  if (form.id) {
    return
  }
  form.sortOrder = nextSortOrder(parentId ?? null)
}

function onTypeChange(type) {
  if (type !== 'PAGE') {
    form.routeName = ''
  }
}

function toPayload() {
  return {
    parentId: form.parentId ?? null,
    name: form.name.trim(),
    type: form.type,
    routeName: form.type === 'PAGE' ? form.routeName.trim() : null,
    sortOrder: form.sortOrder ?? 0,
    status: form.status,
    remark: form.remark.trim() || null,
  }
}

async function loadDirectories() {
  const data = await listMenus()
  menuList.value = Array.isArray(data) ? data : []
}

async function load() {
  loading.value = true
  try {
    const data = await listMenus()
    const list = Array.isArray(data) ? data : []
    menuList.value = list
    records.value = filterMenusWithAncestors(list, query.menuName)
    await expandDefault(buildMenuTree(records.value))
  } catch (err) {
    records.value = []
    ElMessage.error(err.message || '查询菜单失败')
  } finally {
    loading.value = false
  }
}

function search() {
  load()
}

function reset() {
  query.menuName = ''
  load()
}

function ensureParentOption(row) {
  if (!row?.id || menuList.value.some((item) => item.id === row.id)) {
    return
  }
  menuList.value = [row, ...menuList.value]
}

async function clearFormValidate() {
  await nextTick()
  formRef.value?.clearValidate()
}

async function openCreate(parent) {
  resetForm()
  if (parent?.id) {
    form.parentId = parent.id
  }
  dialogVisible.value = true
  await clearFormValidate()
  dialogLoading.value = true
  try {
    await loadDirectories()
    ensureParentOption(parent)
    if (parent?.id) {
      form.parentId = parent.id
    }
    onParentChange(form.parentId)
  } catch (err) {
    ElMessage.error(err.message || '查询父菜单失败')
  } finally {
    dialogLoading.value = false
  }
}

async function openEdit(row) {
  resetForm()
  dialogVisible.value = true
  await clearFormValidate()
  dialogLoading.value = true
  try {
    const [data] = await Promise.all([getMenu(row.id), loadDirectories()])
    resetForm(data)
    await clearFormValidate()
  } catch (err) {
    dialogVisible.value = false
    ElMessage.error(err.message || '获取菜单失败')
  } finally {
    dialogLoading.value = false
  }
}

async function submit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) {
    return
  }
  saving.value = true
  try {
    const payload = toPayload()
    if (form.id) {
      await updateMenu({ id: form.id, ...payload })
      ElMessage.success('更新菜单成功')
    } else {
      await saveMenu(payload)
      ElMessage.success('添加菜单成功')
    }
    dialogVisible.value = false
    await load()
  } catch (err) {
    ElMessage.error(err.message || '保存菜单失败')
  } finally {
    saving.value = false
  }
}

function resetApiQuery() {
  apiQuery.method = ''
  apiQuery.path = ''
  apiQuery.module = ''
}

function queryApiModules(queryString, callback) {
  const keyword = String(queryString || '').trim().toLowerCase()
  const suggestions = apiModuleOptions.value
    .filter((name) => !keyword || name.toLowerCase().includes(keyword))
    .map((name) => ({ value: name }))
  callback(suggestions)
}

async function openApis(row) {
  apiMenuId.value = row.id
  apiMenuName.value = row.name ?? ''
  bindingApis.value = []
  notBindingApis.value = []
  resetApiQuery()
  apiVisible.value = true
  apiLoading.value = true
  try {
    await loadApis(row.id)
  } catch (err) {
    apiVisible.value = false
    ElMessage.error(err.message || '获取功能失败')
  } finally {
    apiLoading.value = false
  }
}

async function loadApis(menuId) {
  const data = await getMenuApis(menuId)
  apiMenuId.value = data?.menuId ?? menuId
  apiMenuName.value = data?.menuName || apiMenuName.value || ''
  bindingApis.value = data?.menuBindingApis ?? []
  notBindingApis.value = data?.menuNotBindingApis ?? []
}

async function bindApi(row) {
  bindingApiId.value = row.id
  try {
    await bindMenuApi({
      menuId: apiMenuId.value,
      menuName: apiMenuName.value,
      apiId: row.id,
      path: row.path,
      method: row.method,
    })
    ElMessage.success('绑定功能成功')
    await loadApis(apiMenuId.value)
  } catch (err) {
    ElMessage.error(err.message || '绑定功能失败')
  } finally {
    bindingApiId.value = null
  }
}

async function unbindApi(row) {
  unbindingApiId.value = row.id
  try {
    const message = await unbindMenuApi({
      menuId: apiMenuId.value,
      menuName: apiMenuName.value,
      apiId: row.id,
      path: row.path,
      method: row.method,
    })
    ElMessage.success(message || '解绑成功')
    await loadApis(apiMenuId.value)
  } catch (err) {
    ElMessage.error(err.message || '解绑功能失败')
  } finally {
    unbindingApiId.value = null
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除菜单「${row.name}」？`, '删除菜单', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      confirmButtonClass: 'el-button--danger',
    })
  } catch {
    return
  }
  try {
    await deleteMenu(row.id)
    ElMessage.success('删除菜单成功')
    await load()
  } catch (err) {
    ElMessage.error(err.message || '删除菜单失败')
  }
}

onMounted(load)
</script>

<template>
  <div class="menu-page">
    <el-card shadow="never">
      <el-form :inline="true" @submit.prevent="search">
        <el-form-item label="菜单名称">
          <el-input v-model="query.menuName" clearable placeholder="菜单名称" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">查询</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>

      <div class="toolbar">
        <el-button type="primary" @click="openCreate">新增</el-button>
      </div>

      <el-table
        ref="tableRef"
        v-loading="loading"
        class="menu-table"
        :data="treeData"
        row-key="id"
        border
        highlight-current-row
        :tree-props="{ children: 'children' }"
      >
        <el-table-column prop="name" label="名称" min-width="220" />
        <el-table-column label="类型" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="typeTag(row.type)" effect="plain">{{ menuTypeLabel(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="父菜单" width="140" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="parentLabel(row.parentId)">{{ parentLabel(row.parentId) }}</span>
            <span v-else class="cell-empty">—</span>
          </template>
        </el-table-column>
        <el-table-column label="路由名" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.routeName">{{ row.routeName }}</span>
            <span v-else class="cell-empty">—</span>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'DISABLED' ? 'info' : 'success'">
              {{ menuStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="更新时间" width="180">
          <template #default="{ row }">{{ formatTime(row.updatedDate) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="292" fixed="right">
          <template #default="{ row }">
            <div class="row-actions">
              <el-button class="table-link" link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button class="table-link" link type="primary" @click="openApis(row)">功能</el-button>
              <el-button class="table-link" link type="primary" @click="openCreate(row)">添加下级菜单</el-button>
              <el-button class="table-link table-link-danger" link type="danger" @click="remove(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="520px"
      @closed="clearFormValidate"
    >
      <div v-loading="dialogLoading">
        <el-form ref="formRef" :model="form" :rules="rules" label-width="88px">
          <el-form-item label="名称" prop="name">
            <el-input v-model="form.name" maxlength="50" placeholder="菜单名称" />
          </el-form-item>
          <el-form-item label="类型" prop="type">
            <el-select v-model="form.type" placeholder="类型" @change="onTypeChange">
              <el-option label="目录" value="DIR" />
              <el-option label="页面" value="PAGE" />
              <el-option label="按钮" value="BUTTON" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="form.status" placeholder="状态">
              <el-option label="启用" value="ENABLED" />
              <el-option label="停用" value="DISABLED" />
            </el-select>
          </el-form-item>
          <el-form-item label="父菜单">
            <el-select v-model="form.parentId" clearable placeholder="根节点" @change="onParentChange">
              <el-option
                v-for="item in parentChoices"
                :key="item.id"
                :label="parentOptionLabel(item)"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item v-show="form.type === 'PAGE'" label="路由名" prop="routeName">
            <el-input v-model="form.routeName" maxlength="64" placeholder="前端路由 name" />
          </el-form-item>
          <el-form-item label="排序">
            <el-input-number v-model="form.sortOrder" :min="0" :step="1" />
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="form.remark" type="textarea" maxlength="255" placeholder="备注" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="apiVisible" width="800px">
      <template #header>
        <div class="api-dialog-header">
          <div class="api-dialog-name">{{ apiMenuName || '菜单' }}</div>
        </div>
      </template>
      <div v-loading="apiLoading">
        <div class="api-section">
          <div class="api-section-title">已绑定（{{ bindingApis.length }}）</div>
          <el-table
            class="api-table"
            :data="bindingApis"
            max-height="240"
            empty-text="暂无已绑定功能"
            highlight-current-row
          >
            <el-table-column label="方法" width="96" align="center">
              <template #default="{ row }">
                <el-tag :type="methodTag(row.method)" size="small" effect="plain">
                  {{ row.method || 'ANY' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="path" label="路径" min-width="220" show-overflow-tooltip />
            <el-table-column prop="module" label="模块" width="120" show-overflow-tooltip />
            <el-table-column prop="summary" label="说明" min-width="140" show-overflow-tooltip />
            <el-table-column label="操作" width="88" align="center" fixed="right">
              <template #default="{ row }">
                <el-button
                  class="table-link table-link-danger"
                  link
                  type="danger"
                  :loading="unbindingApiId === row.id"
                  @click="unbindApi(row)"
                >
                  解绑
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
        <div class="api-section">
          <div class="api-section-title">未绑定（{{ filteredNotBindingApis.length }}）</div>
          <el-form class="api-query" @submit.prevent>
            <el-form-item class="api-query-item" label="方法">
              <el-select class="api-query-method" v-model="apiQuery.method" clearable placeholder="全部">
                <el-option label="GET" value="GET" />
                <el-option label="POST" value="POST" />
                <el-option label="PUT" value="PUT" />
                <el-option label="PATCH" value="PATCH" />
                <el-option label="DELETE" value="DELETE" />
              </el-select>
            </el-form-item>
            <el-form-item class="api-query-item api-query-grow" label="路径">
              <el-input class="api-query-field" v-model="apiQuery.path" clearable placeholder="路径" />
            </el-form-item>
            <el-form-item class="api-query-item api-query-grow" label="模块">
              <el-autocomplete
                class="api-query-field"
                v-model="apiQuery.module"
                :fetch-suggestions="queryApiModules"
                :debounce="0"
                clearable
                trigger-on-focus
                placeholder="模块"
              />
            </el-form-item>
            <el-button @click="resetApiQuery">重置</el-button>
          </el-form>
          <el-table
            class="api-table"
            :data="filteredNotBindingApis"
            max-height="280"
            empty-text="暂无未绑定功能"
            highlight-current-row
          >
            <el-table-column label="方法" width="96" align="center">
              <template #default="{ row }">
                <el-tag :type="methodTag(row.method)" size="small" effect="plain">
                  {{ row.method || 'ANY' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="path" label="路径" min-width="220" show-overflow-tooltip />
            <el-table-column prop="module" label="模块" width="120" show-overflow-tooltip />
            <el-table-column prop="summary" label="说明" min-width="140" show-overflow-tooltip />
            <el-table-column label="操作" width="88" align="center" fixed="right">
              <template #default="{ row }">
                <el-button
                  class="table-link"
                  link
                  type="primary"
                  :loading="bindingApiId === row.id"
                  @click="bindApi(row)"
                >
                  绑定
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<style scoped>
.toolbar {
  margin-bottom: 12px;
}

.menu-table,
.api-table {
  width: 100%;
  --el-table-row-hover-bg-color: var(--el-color-primary-light-8);
  --el-table-current-row-bg-color: var(--el-color-primary-light-7);
}

.menu-table {
  padding-bottom: 12px;
}

.table-link {
  --el-button-text-color: var(--el-color-primary);
  --el-button-hover-link-text-color: var(--el-color-primary-dark-2);
  color: var(--el-color-primary);
}

.table-link:hover,
.table-link:focus {
  color: var(--el-color-primary-dark-2);
}

.table-link-danger {
  --el-button-text-color: var(--el-color-danger);
  --el-button-hover-link-text-color: var(--el-color-danger-dark-2);
  color: var(--el-color-danger);
}

.table-link-danger:hover,
.table-link-danger:focus {
  color: var(--el-color-danger-dark-2);
}

.row-actions {
  display: inline-flex;
  align-items: center;
  white-space: nowrap;
}

.cell-empty {
  color: var(--el-text-color-placeholder);
}

.api-dialog-header {
  padding-right: 24px;
}

.api-dialog-name {
  font-size: 18px;
  font-weight: 600;
  line-height: 1.3;
  color: var(--el-text-color-primary);
  word-break: break-all;
}

.api-section + .api-section {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid var(--el-border-color-lighter);
}

.api-section-title {
  margin-bottom: 10px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.api-query {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 10px;
}

.api-query-item {
  margin: 0;
}

.api-query-method {
  width: 112px;
}

.api-query-grow {
  flex: 1;
  min-width: 0;
}

.api-query-field {
  width: 100%;
}
</style>
