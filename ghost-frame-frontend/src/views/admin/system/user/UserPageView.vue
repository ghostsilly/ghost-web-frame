<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'
import { pagePermissionRoles } from '../../../../api/admin/system/role'
import { addUser, deleteUser, getUser, pageUsers, updateUser } from '../../../../api/admin/system/user'
import { roleLabel } from '../../../../constants/userRole'
import { statusLabel } from '../../../../constants/admin/system/user'
import { useUserStore } from '../../../../stores/user'

const ACCOUNT_OPTIONS = [
  { value: 'USER', label: '普通用户' },
  { value: 'ADMIN', label: '管理员' },
]

const userStore = useUserStore()

const loading = ref(false)
const records = ref([])
const total = ref(0)
const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const saving = ref(false)
const formRef = ref()
const permissionRoles = ref([])

const form = reactive(emptyForm())
const dialogTitle = computed(() => (form.id ? '编辑用户' : '新增用户'))
const accountOptions = computed(() => {
  if (form.role === 'SUPER_ADMIN') {
    return [...ACCOUNT_OPTIONS, { value: 'SUPER_ADMIN', label: '超级管理员' }]
  }
  return ACCOUNT_OPTIONS
})
const detailRoles = computed(() => detail.value?.userBindRoleDTOList ?? detail.value?.bindRoleVOList ?? [])

const rules = {
  nickName: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 5, max: 20, message: '用户名长度在5到20个字符之间', trigger: 'blur' },
  ],
  role: [{ required: true, message: '请选择账户', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
}

const query = reactive({
  pageNum: 1,
  pageSize: 20,
  username: '',
  nickname: '',
  status: '',
})

function emptyForm() {
  return {
    id: null,
    nickName: '',
    username: '',
    role: 'USER',
    status: 'NORMAL',
    remark: '',
    roleIds: [],
  }
}

function resetForm(source) {
  const next = source ?? emptyForm()
  form.id = next.id ?? null
  form.nickName = next.nickName ?? next.nickname ?? ''
  form.username = next.username ?? ''
  form.role = next.role ?? 'USER'
  form.status = next.status ?? 'NORMAL'
  form.remark = next.remark ?? ''
  form.roleIds = next.roleIds ?? []
}

function boundRoleIds(detail) {
  const list = detail?.userBindRoleDTOList ?? detail?.bindRoleVOList ?? []
  return list
    .map((item) => item.roleId ?? item.permissionRoleId ?? item.id)
    .filter((id) => id != null)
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
    const data = await pageUsers({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      username: query.username || undefined,
      nickname: query.nickname || undefined,
      status: query.status || undefined,
    })
    records.value = data?.records ?? []
    total.value = Number(data?.total ?? 0)
  } catch (err) {
    records.value = []
    total.value = 0
    ElMessage.error(err.message || '查询用户失败')
  } finally {
    loading.value = false
  }
}

function search() {
  query.pageNum = 1
  load()
}

function reset() {
  query.username = ''
  query.nickname = ''
  query.status = ''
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

async function loadPermissionRoles(keepIds = []) {
  const data = await pagePermissionRoles({ pageNum: 1, pageSize: 200 })
  const keep = new Set(keepIds)
  permissionRoles.value = (data?.records ?? []).filter(
    (item) => item.status === 'ENABLED' || keep.has(item.id),
  )
}

async function openCreate() {
  resetForm()
  formRef.value?.clearValidate()
  permissionRoles.value = []
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    await loadPermissionRoles()
  } catch (err) {
    ElMessage.error(err.message || '查询权限角色失败')
  } finally {
    dialogLoading.value = false
  }
}

async function openEdit(row) {
  resetForm()
  formRef.value?.clearValidate()
  permissionRoles.value = []
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    const detail = await getUser(row.id)
    if (!detail?.id) {
      dialogVisible.value = false
      ElMessage.error('用户不存在')
      return
    }
    const roleIds = boundRoleIds(detail)
    await loadPermissionRoles(roleIds)
    resetForm({
      id: detail.id,
      nickName: detail.nickName,
      username: detail.username,
      role: detail.role,
      status: detail.status,
      remark: detail.remark ?? '',
      roleIds,
    })
  } catch (err) {
    dialogVisible.value = false
    ElMessage.error(err.message || '获取用户失败')
  } finally {
    dialogLoading.value = false
  }
}

function toPayload() {
  const selected = new Set(form.roleIds)
  return {
    id: form.id ?? undefined,
    nickName: form.nickName.trim(),
    username: form.username.trim(),
    role: form.role,
    status: form.status,
    remark: form.remark.trim(),
    userBindRoleDTOList: permissionRoles.value
      .filter((item) => selected.has(item.id))
      .map((item) => ({
        roleId: item.id,
        roleCode: item.code,
        roleName: item.name,
      })),
  }
}

async function submit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) {
    return
  }
  saving.value = true
  try {
    const editing = Boolean(form.id)
    const message = editing ? await updateUser(toPayload()) : await addUser(toPayload())
    ElMessage.success(message || (editing ? '更新成功' : '新增成功'))
    dialogVisible.value = false
    if (!editing) {
      query.pageNum = 1
    }
    await load()
  } catch (err) {
    ElMessage.error(err.message || (form.id ? '更新用户失败' : '新增用户失败'))
  } finally {
    saving.value = false
  }
}

async function openDetail(row) {
  detail.value = null
  detailVisible.value = true
  detailLoading.value = true
  try {
    detail.value = await getUser(row.id)
  } catch (err) {
    detailVisible.value = false
    ElMessage.error(err.message || '获取用户详情失败')
  } finally {
    detailLoading.value = false
  }
}

async function editFromDetail() {
  const current = detail.value
  if (!current?.id) {
    return
  }
  detailVisible.value = false
  await openEdit(current)
}

async function remove(row) {
  if (!userStore.userInfo?.id) {
    try {
      await userStore.fetchMe()
    } catch (err) {
      ElMessage.error(err.message || '获取当前用户失败')
      return
    }
  }
  if (row.id === userStore.userInfo?.id) {
    ElMessage.warning('不能删除当前登录用户')
    return
  }
  try {
    await ElMessageBox.confirm(`确定删除用户「${row.username}」？`, '删除用户', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      confirmButtonClass: 'el-button--danger',
    })
  } catch {
    return
  }
  try {
    const message = await deleteUser(row.id)
    ElMessage.success(message || '删除成功')
    if (records.value.length === 1 && query.pageNum > 1) {
      query.pageNum -= 1
    }
    await load()
  } catch (err) {
    ElMessage.error(err.message || '删除用户失败')
  }
}

onMounted(load)
</script>

<template>
  <div class="user-page">
    <el-card shadow="never">
      <el-form :inline="true" @submit.prevent="search">
        <el-form-item label="昵称">
          <el-input v-model="query.nickname" clearable placeholder="昵称" />
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="query.username" clearable placeholder="用户名" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 140px">
            <el-option label="正常" value="NORMAL" />
            <el-option label="禁用" value="LOCKED" />
          </el-select>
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
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="nickname" label="昵称" min-width="120" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column label="账户" width="120">
          <template #default="{ row }">{{ roleLabel(row.role) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'LOCKED' ? 'danger' : 'success'">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" min-width="170">
          <template #default="{ row }">{{ formatTime(row.createdTime) }}</template>
        </el-table-column>
        <el-table-column label="更新时间" min-width="170">
          <template #default="{ row }">{{ formatTime(row.updatedTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <div class="row-actions">
              <el-button link type="primary" @click="openDetail(row)">查看</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="820px" align-center>
      <div v-loading="dialogLoading" class="user-dialog-body">
        <el-form ref="formRef" class="user-form" :model="form" :rules="rules" label-width="88px">
          <el-form-item label="昵称" prop="nickName">
            <el-input v-model="form.nickName" maxlength="50" placeholder="昵称" />
          </el-form-item>
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" maxlength="20" placeholder="用户名" />
          </el-form-item>
          <el-form-item label="账户" prop="role">
            <el-select v-model="form.role" placeholder="账户">
              <el-option
                v-for="item in accountOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="form.status" placeholder="状态">
              <el-option label="正常" value="NORMAL" />
              <el-option label="禁用" value="LOCKED" />
            </el-select>
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="form.remark" type="textarea" :rows="4" maxlength="255" placeholder="备注" />
          </el-form-item>
          <p v-if="!form.id" class="password-hint">初始密码为 123456</p>
        </el-form>
        <section class="role-grant">
          <div class="role-grant-title">权限角色</div>
          <el-checkbox-group v-model="form.roleIds" class="role-grant-list">
            <el-checkbox v-for="item in permissionRoles" :key="item.id" :value="item.id">
              <span>{{ item.name }}</span>
              <span class="role-code">{{ item.code }}</span>
            </el-checkbox>
            <p v-if="!permissionRoles.length" class="role-empty">暂无启用的权限角色</p>
          </el-checkbox-group>
        </section>
      </div>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" :disabled="dialogLoading" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="用户详情" width="640px" align-center>
      <div v-loading="detailLoading" class="detail-body">
        <el-descriptions v-if="detail" :column="2" border>
          <el-descriptions-item label="昵称">{{ detail.nickName }}</el-descriptions-item>
          <el-descriptions-item label="用户名">{{ detail.username }}</el-descriptions-item>
          <el-descriptions-item label="账户">
            <el-tag>{{ roleLabel(detail.role) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="detail.status === 'LOCKED' ? 'danger' : 'success'">
              {{ statusLabel(detail.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="用户ID">{{ detail.id }}</el-descriptions-item>
          <el-descriptions-item label="更新人">
            <span v-if="detail.updateBy != null">{{ detail.updateBy }}</span>
            <span v-else class="cell-empty">—</span>
          </el-descriptions-item>
          <el-descriptions-item label="权限角色" :span="2">
            <div v-if="detailRoles.length" class="detail-roles">
              <el-tag
                v-for="item in detailRoles"
                :key="item.roleId ?? item.permissionRoleId ?? item.id"
                type="info"
              >
                {{ item.roleName || item.name }}
                <span v-if="item.roleCode" class="role-code">{{ item.roleCode }}</span>
              </el-tag>
            </div>
            <span v-else class="cell-empty">—</span>
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">
            <span v-if="detail.remark">{{ detail.remark }}</span>
            <span v-else class="cell-empty">—</span>
          </el-descriptions-item>
          <el-descriptions-item label="更新时间" :span="2">
            {{ formatTime(detail.updateTime) || '—' }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" :disabled="detailLoading || !detail?.id" @click="editFromDetail">
          编辑
        </el-button>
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

.detail-body {
  min-height: 160px;
}

.detail-body :deep(.el-descriptions__label) {
  width: 88px;
}

.detail-roles {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.detail-roles .role-code {
  margin-left: 6px;
}

.cell-empty {
  color: var(--el-text-color-placeholder);
}

.user-dialog-body {
  display: flex;
  align-items: stretch;
  gap: 20px;
  min-height: 120px;
}

.user-form {
  flex: 1;
  min-width: 0;
}

.user-form :deep(.el-select) {
  width: 100%;
}

.password-hint {
  margin: 0;
  color: var(--el-text-color-secondary);
  font-size: 13px;
}

.role-grant {
  display: flex;
  flex-direction: column;
  width: 320px;
  flex-shrink: 0;
  border: 1px solid var(--el-border-color-lighter);
  border-radius: var(--el-border-radius-base);
  background: var(--el-fill-color-blank);
}

.role-grant-title {
  padding: 10px 12px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.role-grant-list {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 8px;
  min-height: 240px;
  max-height: 360px;
  overflow: auto;
  padding: 12px;
}

.role-grant-list :deep(.el-checkbox) {
  height: auto;
  margin-right: 0;
}

.role-code {
  margin-left: 8px;
  color: var(--el-text-color-secondary);
}

.role-empty {
  margin: 0;
  color: var(--el-text-color-placeholder);
}
</style>
