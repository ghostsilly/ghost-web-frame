<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { isAccessTokenExpired, readAccessExp, TOKEN_KEY } from '../api/request'
import { roleLabel } from '../constants/userRole'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)

const roleText = computed(() => roleLabel(userStore.userInfo?.role))
const permissionRoleText = computed(() => {
  const roleList = userStore.userInfo?.roleList ?? []
  if (!roleList.length) {
    return '无'
  }
  return roleList.map((item) => item.roleName || item.roleCode).join('、')
})

async function loadMe() {
  loading.value = true
  try {
    await userStore.fetchMe()
  } catch {
    await userStore.logout()
    router.push('/login')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  if (!userStore.isLoggedIn) {
    return
  }
  const needMe = !userStore.userInfo
    || !Array.isArray(userStore.userInfo.menuList)
    || isAccessTokenExpired()
  if (needMe) {
    loadMe()
  }
  const exp = readAccessExp(localStorage.getItem(TOKEN_KEY))
  if (exp == null) {
    return
  }
  const delay = exp * 1000 - Date.now() + 500
  window.setTimeout(() => {
    if (userStore.isLoggedIn) {
      loadMe()
    }
  }, Math.max(delay, 0))
})

async function handleLogout() {
  await userStore.logout()
  router.push('/login')
}
</script>

<template>
  <main class="home">
    <h1>Ghost Frame</h1>

    <section v-if="userStore.userInfo" class="card">
      <p><span class="k">昵称</span>{{ userStore.userInfo.nickname }}</p>
      <p><span class="k">用户名</span>{{ userStore.userInfo.username }}</p>
      <p><span class="k">角色</span>{{ roleText }}</p>
      <p><span class="k">权限角色</span>{{ permissionRoleText }}</p>
    </section>

    <p v-else-if="loading" class="tip">正在加载用户信息</p>

    <div class="actions">
      <button
        v-if="userStore.hasAdminAccess"
        type="button"
        class="btn-ghost"
        @click="router.push('/admin')"
      >
        进入管理后台
      </button>
      <button type="button" class="btn-ghost" @click="handleLogout">登出</button>
    </div>
  </main>
</template>

<style scoped>
.home {
  max-width: 640px;
  margin: 0 auto;
  padding: 64px 24px;
}

.card {
  margin-top: 24px;
  padding: 20px 24px;
  border: 1px solid var(--border);
  border-radius: 10px;
}

.card p {
  display: flex;
  gap: 12px;
  padding: 4px 0;
}

.k {
  flex: 0 0 72px;
  color: var(--text);
}

.tip {
  margin-top: 24px;
  color: var(--text);
}

.actions {
  display: flex;
  gap: 12px;
  margin-top: 32px;
}

.btn-ghost {
  padding: 8px 20px;
  font: inherit;
  color: var(--text-h);
  background: transparent;
  border: 1px solid var(--border);
  border-radius: 6px;
  cursor: pointer;
}

.btn-ghost:hover {
  border-color: var(--accent);
  color: var(--accent);
}
</style>