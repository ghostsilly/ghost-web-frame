<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import './api-resource.css'
import { applyDiff, listResources, scanDiff } from '../../../../api/admin/system/api-resource'
import { apiStatusLabel, fieldLabel } from '../../../../constants/admin/system/api-resource'

const listLoading = ref(false)
const scanLoading = ref(false)
const applyLoading = ref(false)
const scanVisible = ref(false)
const resources = ref([])
const total = ref(0)
const diff = ref(null)
const moduleOptions = ref([])

const query = reactive({
  pageNum: 1,
  pageSize: 20,
  path: '',
  method: '',
  module: '',
})

const addedKeys = ref([])
const modifiedKeys = ref([])
const removedKeys = ref([])

const added = computed(() => diff.value?.added ?? [])
const modified = computed(() => diff.value?.modified ?? [])
const removed = computed(() => diff.value?.removed ?? [])

function rowKey(item, index) {
  return item.id != null ? `id-${item.id}` : `new-${item.method}-${item.path}-${index}`
}

function formatTime(value) {
  if (!value) {
    return ''
  }
  return String(value).replace('T', ' ').slice(0, 19)
}

function displayValue(field, value) {
  if (field === 'status') {
    return apiStatusLabel(value)
  }
  return value ?? ''
}

const METHOD_TAG = {
  GET: 'success',
  POST: 'primary',
  PUT: 'warning',
  PATCH: 'warning',
  DELETE: 'danger',
}

function methodTag(method) {
  return METHOD_TAG[method] ?? 'info'
}

async function loadList() {
  listLoading.value = true
  try {
    const data = await listResources({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      path: query.path || undefined,
      method: query.method || undefined,
      module: query.module || undefined,
    })
    resources.value = data?.records ?? []
    total.value = Number(data?.total ?? 0)
  } catch (err) {
    resources.value = []
    total.value = 0
    ElMessage.error(err.message || '查询接口失败')
  } finally {
    listLoading.value = false
  }
}

function search() {
  query.pageNum = 1
  loadList()
}

function reset() {
  query.path = ''
  query.method = ''
  query.module = ''
  query.pageNum = 1
  loadList()
}

function onPageChange(page) {
  query.pageNum = page
  loadList()
}

function onSizeChange(size) {
  query.pageSize = size
  query.pageNum = 1
  loadList()
}

async function loadModuleOptions() {
  const names = new Set()
  let pageNum = 1
  const pageSize = 100
  try {
    while (true) {
      const data = await listResources({ pageNum, pageSize })
      const records = data?.records ?? []
      for (const item of records) {
        const name = String(item.module || '').trim()
        if (name) {
          names.add(name)
        }
      }
      const totalCount = Number(data?.total ?? 0)
      if (!records.length || pageNum * pageSize >= totalCount) {
        break
      }
      pageNum += 1
    }
    moduleOptions.value = [...names].sort((a, b) => a.localeCompare(b, 'zh-CN'))
  } catch {
    moduleOptions.value = []
  }
}

function queryApiModules(queryString, callback) {
  const keyword = String(queryString || '').trim().toLowerCase()
  const suggestions = moduleOptions.value
    .filter((name) => !keyword || name.toLowerCase().includes(keyword))
    .map((name) => ({ value: name }))
  callback(suggestions)
}

async function scan() {
  scanLoading.value = true
  try {
    const data = await scanDiff()
    diff.value = data
    addedKeys.value = (data?.added ?? []).map((item, index) => rowKey(item, index))
    modifiedKeys.value = (data?.modified ?? []).map((item, index) => rowKey(item, index))
    removedKeys.value = []
    scanVisible.value = true
  } finally {
    scanLoading.value = false
  }
}

function toInsert(item) {
  return {
    path: item.path,
    method: item.method ?? '',
    module: item.module,
    summary: item.summary,
    handler: item.handler,
  }
}

function toUpdate(item) {
  return {
    id: item.id,
    module: item.module,
    summary: item.summary,
    handler: item.handler,
  }
}

function picked(list, keys) {
  return list.filter((item, index) => keys.includes(rowKey(item, index)))
}

function toggleAll(zone, checked) {
  const source = zone === 'added' ? added.value : zone === 'modified' ? modified.value : removed.value
  const next = checked ? source.map((item, index) => rowKey(item, index)) : []
  if (zone === 'added') {
    addedKeys.value = next
  } else if (zone === 'modified') {
    modifiedKeys.value = next
  } else {
    removedKeys.value = next
  }
}

async function apply() {
  const inserts = picked(added.value, addedKeys.value).map(toInsert)
  const updates = picked(modified.value, modifiedKeys.value).map(toUpdate)
  const removeIds = picked(removed.value, removedKeys.value)
    .map((item) => item.id)
    .filter((id) => id != null)
  if (!inserts.length && !updates.length && !removeIds.length) {
    ElMessage.warning('请先勾选要保存的接口')
    return
  }
  applyLoading.value = true
  try {
    const result = await applyDiff({ inserts, updates, removeIds })
    const skipped = result?.skipped ?? 0
    if (skipped > 0) {
      ElMessage.warning(`有 ${skipped} 条已过期被跳过，请重新扫描后再提交`)
      await scan()
    } else {
      ElMessage.success(
        `新增 ${result?.inserted ?? 0}，更新 ${result?.updated ?? 0}，移除 ${result?.removed ?? 0}`,
      )
      scanVisible.value = false
      await Promise.all([loadList(), loadModuleOptions()])
    }
  } finally {
    applyLoading.value = false
  }
}

onMounted(() => {
  loadList()
  loadModuleOptions()
})
</script>

<template>
  <div class="api-page">
    <el-dialog v-model="scanVisible" class="scan-dialog" title="扫描接口" width="720px">
      <div v-if="diff" class="scan-summary">
        <span class="scan-time">扫描于 {{ formatTime(diff.scanTime) }}</span>
        <span class="scan-stats">
          <span><em>{{ diff.scannedCount }}</em>容器</span>
          <span><em>{{ diff.dbCount }}</em>库中</span>
          <span><em>{{ diff.unchangedCount }}</em>一致</span>
        </span>
      </div>

      <el-collapse v-if="diff" class="scan-collapse">
        <el-collapse-item name="added" class="zone-added">
          <template #title>
            <span class="zone-title">
              新增
              <el-tag size="small" type="success" effect="plain" round>{{ added.length }}</el-tag>
            </span>
          </template>
          <el-checkbox
            v-if="added.length"
            :model-value="addedKeys.length === added.length"
            :indeterminate="addedKeys.length > 0 && addedKeys.length < added.length"
            @change="(checked) => toggleAll('added', checked)"
          >
            全选
          </el-checkbox>
          <el-checkbox-group v-model="addedKeys">
            <div v-for="(item, index) in added" :key="rowKey(item, index)" class="diff-row">
              <el-checkbox :value="rowKey(item, index)">
                {{ item.method || 'ANY' }} {{ item.path }}
              </el-checkbox>
              <span class="meta">{{ item.module }} · {{ item.summary }}</span>
            </div>
          </el-checkbox-group>
          <el-empty v-if="!added.length" description="无新增" />
        </el-collapse-item>

        <el-collapse-item name="modified" class="zone-modified">
          <template #title>
            <span class="zone-title">
              修改
              <el-tag size="small" type="warning" effect="plain" round>{{ modified.length }}</el-tag>
            </span>
          </template>
          <el-checkbox
            v-if="modified.length"
            :model-value="modifiedKeys.length === modified.length"
            :indeterminate="modifiedKeys.length > 0 && modifiedKeys.length < modified.length"
            @change="(checked) => toggleAll('modified', checked)"
          >
            全选
          </el-checkbox>
          <el-checkbox-group v-model="modifiedKeys">
            <div v-for="(item, index) in modified" :key="rowKey(item, index)" class="diff-row">
              <el-checkbox :value="rowKey(item, index)">
                {{ item.method || 'ANY' }} {{ item.path }}
              </el-checkbox>
              <ul class="changes">
                <li v-for="change in item.changes || []" :key="change.field">
                  {{ fieldLabel(change.field) }}：{{ displayValue(change.field, change.oldValue) }}
                  → {{ displayValue(change.field, change.newValue) }}
                </li>
              </ul>
            </div>
          </el-checkbox-group>
          <el-empty v-if="!modified.length" description="无修改" />
        </el-collapse-item>

        <el-collapse-item name="removed" class="zone-removed">
          <template #title>
            <span class="zone-title">
              删除
              <el-tag size="small" type="danger" effect="plain" round>{{ removed.length }}</el-tag>
              <span class="zone-hint">默认不勾选</span>
            </span>
          </template>
          <el-checkbox
            v-if="removed.length"
            :model-value="removedKeys.length === removed.length"
            :indeterminate="removedKeys.length > 0 && removedKeys.length < removed.length"
            @change="(checked) => toggleAll('removed', checked)"
          >
            全选
          </el-checkbox>
          <el-checkbox-group v-model="removedKeys">
            <div v-for="(item, index) in removed" :key="rowKey(item, index)" class="diff-row">
              <el-checkbox :value="rowKey(item, index)">
                {{ item.method || 'ANY' }} {{ item.path }}
              </el-checkbox>
              <span class="meta">{{ item.module }} · {{ item.summary }}</span>
            </div>
          </el-checkbox-group>
          <el-empty v-if="!removed.length" description="无删除" />
        </el-collapse-item>
      </el-collapse>
      <template #footer>
        <el-button @click="scanVisible = false">取消</el-button>
        <el-button type="primary" :loading="applyLoading" @click="apply">保存接口</el-button>
      </template>
    </el-dialog>

    <el-card class="api-card" shadow="never">
      <div class="api-card-body">
        <el-form :inline="true" class="query-form" @submit.prevent="search">
          <el-form-item label="方法">
            <el-select v-model="query.method" clearable placeholder="全部" style="width: 120px">
              <el-option label="GET" value="GET" />
              <el-option label="POST" value="POST" />
              <el-option label="PUT" value="PUT" />
              <el-option label="PATCH" value="PATCH" />
              <el-option label="DELETE" value="DELETE" />
            </el-select>
          </el-form-item>
          <el-form-item label="路径">
            <el-input v-model="query.path" clearable placeholder="路径" />
          </el-form-item>
          <el-form-item label="模块">
            <el-autocomplete
              v-model="query.module"
              :fetch-suggestions="queryApiModules"
              clearable
              trigger-on-focus
              placeholder="模块"
              style="width: 220px"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="search">查询</el-button>
            <el-button @click="reset">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="scan-bar">
          <el-button :loading="scanLoading" @click="scan">扫描接口</el-button>
        </div>
        <div class="table-wrap">
          <el-table
            v-loading="listLoading"
            class="resource-table"
            :data="resources"
            height="100%"
            stripe
            :empty-text="listLoading ? ' ' : '暂无已入库接口'"
          >
            <el-table-column label="方法" width="96" align="center">
              <template #default="{ row }">
                <el-tag :type="methodTag(row.method)" size="small" effect="plain">
                  {{ row.method || 'ANY' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column
              prop="path"
              label="路径"
              min-width="160"
              show-overflow-tooltip
            >
              <template #default="{ row }">
                <span class="path-text">{{ row.path }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="module" label="模块" width="128" show-overflow-tooltip />
            <el-table-column prop="summary" label="说明" min-width="120" show-overflow-tooltip />
            <el-table-column label="状态" width="118">
              <template #default="{ row }">
                <el-tag :type="row.status === 'REMOVED' ? 'info' : 'success'" effect="light" round>
                  {{ apiStatusLabel(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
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
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.api-page {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
}

.api-card {
  flex: 1;
  min-height: 0;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.api-card-body {
  flex: 1;
  min-height: 0;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.table-wrap {
  flex: 1;
  min-height: 0;
}

.query-form {
  margin-bottom: 0;
}

.scan-bar {
  margin-bottom: 12px;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.path-text {
  font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
  font-size: 13px;
}

.scan-summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin: 0 0 12px;
  padding: 10px 14px;
  border-radius: 6px;
  background: var(--el-fill-color-light);
  color: var(--el-text-color-secondary);
  font-size: 13px;
}

.scan-stats {
  display: flex;
  gap: 16px;
  color: var(--el-text-color-regular);
}

.scan-stats em {
  margin-right: 4px;
  font-style: normal;
  font-weight: 600;
  color: var(--el-color-primary);
}

.zone-title {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.zone-hint {
  font-size: 12px;
  font-weight: 400;
  color: var(--el-text-color-secondary);
}

.diff-row {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 8px 0;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.meta {
  margin-left: 24px;
  color: var(--el-text-color-secondary);
  font-size: 13px;
}

.changes {
  margin: 0 0 0 24px;
  padding: 0;
  list-style: none;
  color: var(--el-text-color-regular);
  font-size: 13px;
}
</style>
