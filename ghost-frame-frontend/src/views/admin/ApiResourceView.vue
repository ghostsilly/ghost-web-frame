<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { applyDiff, listResources, scanDiff } from '../../api/apiResource'
import { apiStatusLabel, fieldLabel } from '../../constants/apiResource'

const listLoading = ref(false)
const scanLoading = ref(false)
const applyLoading = ref(false)
const scanVisible = ref(false)
const resources = ref([])
const diff = ref(null)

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

async function loadList() {
  listLoading.value = true
  try {
    resources.value = (await listResources()) ?? []
  } finally {
    listLoading.value = false
  }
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
      await loadList()
    }
  } finally {
    applyLoading.value = false
  }
}

onMounted(loadList)
</script>

<template>
  <div class="api-page">
    <header class="page-head">
      <h1>功能管理</h1>
      <div class="actions">
        <el-button :loading="scanLoading" @click="scan">扫描接口</el-button>
      </div>
    </header>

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

    <el-card shadow="never">
      <template #header>
        <span>已入库接口</span>
      </template>
      <el-table v-loading="listLoading" :data="resources" border>
        <el-table-column prop="method" label="方法" width="90" />
        <el-table-column prop="path" label="路径" min-width="220" />
        <el-table-column prop="module" label="模块" width="140" />
        <el-table-column prop="summary" label="说明" min-width="160" />
        <el-table-column label="状态" width="140">
          <template #default="{ row }">
            <el-tag :type="row.status === 'REMOVED' ? 'info' : 'success'">
              {{ apiStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="120" />
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.page-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.page-head h1 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.actions {
  display: flex;
  gap: 8px;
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

<style>
.scan-collapse {
  border: none;
}

.scan-collapse .el-collapse-item {
  margin-bottom: 10px;
  overflow: hidden;
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 6px;
}

.scan-collapse .el-collapse-item:last-child {
  margin-bottom: 0;
}

.scan-collapse .el-collapse-item__header {
  height: 44px;
  line-height: 44px;
  border-bottom: none;
  padding-left: 16px;
}

.scan-collapse .el-collapse-item__content {
  padding: 4px 12px 12px 16px;
}

.scan-collapse .el-collapse-item.is-active > .el-collapse-item__header {
  border-bottom: 1px solid var(--el-border-color-extra-light);
}

.scan-collapse .zone-added {
  border-color: var(--el-color-success-light-7);
}

.scan-collapse .zone-added > .el-collapse-item__header,
.scan-collapse .zone-added > .el-collapse-item__wrap {
  background: var(--el-color-success-light-9);
  box-shadow: inset 3px 0 0 var(--el-color-success);
}

.scan-collapse .zone-modified {
  border-color: var(--el-color-warning-light-7);
}

.scan-collapse .zone-modified > .el-collapse-item__header,
.scan-collapse .zone-modified > .el-collapse-item__wrap {
  background: var(--el-color-warning-light-9);
  box-shadow: inset 3px 0 0 var(--el-color-warning);
}

.scan-collapse .zone-removed {
  border-color: var(--el-color-danger-light-7);
}

.scan-collapse .zone-removed > .el-collapse-item__header,
.scan-collapse .zone-removed > .el-collapse-item__wrap {
  background: var(--el-color-danger-light-9);
  box-shadow: inset 3px 0 0 var(--el-color-danger);
}

.scan-collapse .el-collapse-item__wrap {
  border-bottom: none;
}

.scan-dialog {
  display: flex;
  flex-direction: column;
  height: 70vh;
  margin-top: 8vh;
  overflow: hidden;
}

.scan-dialog .el-dialog__body {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
}
</style>
