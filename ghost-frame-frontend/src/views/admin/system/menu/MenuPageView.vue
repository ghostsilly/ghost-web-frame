<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteMenu, getMenu, pageMenus, saveMenu, updateMenu } from '../../../../api/admin/system/menu'
import { menuStatusLabel, menuTypeLabel } from '../../../../constants/admin/system/menu'

const loading = ref(false)
const saving = ref(false)
const records = ref([])
const total = ref(0)
const directories = ref([])
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref()

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  menuName: '',
})

const form = reactive(emptyForm())

const dialogTitle = computed(() => (form.id ? '编辑菜单' : '新增菜单'))

const parentChoices = computed(() =>
  directories.value.filter((item) => item.id !== form.id),
)

const nameById = computed(() => {
  const map = new Map()
  for (const item of directories.value) {
    map.set(item.id, item.name)
  }
  for (const item of records.value) {
    map.set(item.id, item.name)
  }
  return map
})

const rules = {
  name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
  routeName: [{
    validator: (_rule, value, callback) => {
      if (form.type === 'PAGE' && !String(value || '').trim()) {
        callback(new Error('请输入路由名'))
        return
      }
      callback()
    },
    trigger: 'blur',
  }],
}

function emptyForm() {
  return {
    id: null,
    parentId: null,
    name: '',
    type: 'PAGE',
    routeName: '',
    icon: '',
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

function resetForm(source) {
  const next = source ?? emptyForm()
  form.id = next.id ?? null
  form.parentId = next.parentId ?? null
  form.name = next.name ?? ''
  form.type = next.type ?? 'PAGE'
  form.routeName = next.type === 'PAGE' ? (next.routeName ?? '') : ''
  form.icon = next.icon ?? ''
  form.sortOrder = next.sortOrder ?? 0
  form.status = next.status ?? 'ENABLED'
  form.remark = next.remark ?? ''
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
    icon: form.icon.trim() || null,
    sortOrder: form.sortOrder ?? 0,
    status: form.status,
    remark: form.remark.trim() || null,
  }
}

async function loadDirectories() {
  const data = await pageMenus({ pageNum: 1, pageSize: 200 })
  directories.value = (data?.records ?? []).filter((item) => item.type === 'DIR')
}

async function load() {
  loading.value = true
  try {
    const data = await pageMenus({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      menuName: query.menuName || undefined,
    })
    records.value = data?.records ?? []
    total.value = Number(data?.total ?? 0)
  } catch (err) {
    records.value = []
    total.value = 0
    ElMessage.error(err.message || '查询菜单失败')
  } finally {
    loading.value = false
  }
}

function search() {
  query.pageNum = 1
  load()
}

function reset() {
  query.menuName = ''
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

function ensureParentOption(row) {
  if (!row?.id || directories.value.some((item) => item.id === row.id)) {
    return
  }
  directories.value = [row, ...directories.value]
}

async function openCreate(parent) {
  resetForm()
  if (parent?.id) {
    form.parentId = parent.id
  }
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    await loadDirectories()
    ensureParentOption(parent)
    if (parent?.id) {
      form.parentId = parent.id
    }
  } catch (err) {
    ElMessage.error(err.message || '查询父菜单失败')
  } finally {
    dialogLoading.value = false
  }
}

async function openEdit(row) {
  resetForm()
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    const [data] = await Promise.all([getMenu(row.id), loadDirectories()])
    resetForm(data)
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

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除菜单「${row.name}」？`, '删除菜单', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消',
    })
  } catch {
    return
  }
  try {
    await deleteMenu(row.id)
    ElMessage.success('删除菜单成功')
    if (records.value.length === 1 && query.pageNum > 1) {
      query.pageNum -= 1
    }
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

      <el-table v-loading="loading" :data="records" border>
        <el-table-column prop="name" label="名称" min-width="140" />
        <el-table-column label="类型" width="90">
          <template #default="{ row }">{{ menuTypeLabel(row.type) }}</template>
        </el-table-column>
        <el-table-column label="父菜单" min-width="120">
          <template #default="{ row }">{{ parentLabel(row.parentId) }}</template>
        </el-table-column>
        <el-table-column prop="routeName" label="路由名" min-width="140" />
        <el-table-column prop="icon" label="图标" min-width="120" />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 'DISABLED' ? 'info' : 'success'">
              {{ menuStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="更新时间" min-width="170">
          <template #default="{ row }">{{ formatTime(row.updatedDate) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="248" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="primary" @click="openCreate(row)">添加下级菜单</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next"
          :current-page="query.pageNum"
          :page-size="query.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          @current-change="onPageChange"
          @size-change="onSizeChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px">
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
            <el-select v-model="form.parentId" clearable placeholder="根节点">
              <el-option
                v-for="item in parentChoices"
                :key="item.id"
                :label="item.name"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item v-if="form.type === 'PAGE'" label="路由名" prop="routeName">
            <el-input v-model="form.routeName" maxlength="64" placeholder="前端路由 name" />
          </el-form-item>
          <el-form-item label="图标">
            <el-input v-model="form.icon" maxlength="64" placeholder="Element Plus 图标名" />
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
  </div>
</template>

<style scoped>
.toolbar {
  margin-bottom: 12px;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
