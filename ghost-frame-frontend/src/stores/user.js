import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, register as registerApi, getMe, logout as logoutApi } from '../api/auth'
import { REFRESH_TOKEN_KEY, TOKEN_KEY } from '../api/request'

const PATH_ROUTE_NAME = {
  '/admin': 'admin-dashboard',
  '/admin/users': 'admin-users',
  '/admin/roles': 'admin-roles',
  '/admin/menus': 'admin-menus',
  '/admin/api-resources': 'admin-api-resources',
}

function collectPageNames(nodes, names = []) {
  for (const item of nodes ?? []) {
    if (item.type === 'PAGE') {
      const routeName = normalizeMenuRouteName(item.routeName)
      if (routeName) {
        names.push(routeName)
      }
    }
    collectPageNames(item.children, names)
  }
  return names
}

/** 菜单 routeName 可能是路由 name，也可能是旧数据里的路径 */
export function normalizeMenuRouteName(routeName) {
  if (!routeName) {
    return ''
  }
  return PATH_ROUTE_NAME[routeName] || routeName
}

export const useUserStore = defineStore('user', () => {
  // 初始化时从 localStorage 读回，这样刷新页面不会掉登录态
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')
  const refreshToken = ref(localStorage.getItem(REFRESH_TOKEN_KEY) || '')
  const userInfo = ref(null)

  const isLoggedIn = computed(() => !!token.value)
  const nickname = computed(() => userInfo.value?.nickname ?? '')
  const menuList = computed(() => userInfo.value?.menuList ?? [])
  const allowedPageNames = computed(() => collectPageNames(menuList.value))
  const hasAdminAccess = computed(() => allowedPageNames.value.length > 0)

  function setToken(newToken) {
    token.value = newToken
    localStorage.setItem(TOKEN_KEY, newToken)
  }

  function setRefreshToken(newToken) {
    refreshToken.value = newToken || ''
    if (newToken) {
      localStorage.setItem(REFRESH_TOKEN_KEY, newToken)
    } else {
      localStorage.removeItem(REFRESH_TOKEN_KEY)
    }
  }

  function clear() {
    token.value = ''
    refreshToken.value = ''
    userInfo.value = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(REFRESH_TOKEN_KEY)
  }

  function canAccessAdminRoute(routeName) {
    if (!routeName) {
      return hasAdminAccess.value
    }
    return allowedPageNames.value.includes(routeName)
  }

  function firstAdminRouteName() {
    return allowedPageNames.value[0] || ''
  }

  async function login(payload) {
    const data = await loginApi(payload)
    setToken(data.token)
    setRefreshToken(data.refreshToken)
    userInfo.value = data
    await fetchMe()
    return userInfo.value
  }

  async function register(payload) {
    const data = await registerApi(payload)
    setToken(data.token)
    setRefreshToken(data.refreshToken)
    userInfo.value = data
    await fetchMe()
    return userInfo.value
  }

  async function fetchMe() {
    // skipAuthRedirect 只禁止跳登录页，access token 过期时仍会先走 /refresh
    const data = await getMe({ skipAuthRedirect: true })
    // /me 不返回 token，只能合并、不能整体覆盖
    userInfo.value = { ...userInfo.value, ...data }
    return userInfo.value
  }

  async function ensureProfile() {
    if (!isLoggedIn.value) {
      return null
    }
    if (!userInfo.value || !Array.isArray(userInfo.value.menuList)) {
      return fetchMe()
    }
    return userInfo.value
  }

  async function logout() {
    try {
      await logoutApi({ skipAuthRedirect: true, skipRefresh: true })
    } catch {
      // 登出接口失败时仍然清掉本地登录态
    }
    clear()
  }

  return {
    token,
    refreshToken,
    userInfo,
    isLoggedIn,
    nickname,
    menuList,
    hasAdminAccess,
    canAccessAdminRoute,
    firstAdminRouteName,
    login,
    register,
    fetchMe,
    ensureProfile,
    logout,
  }
})
