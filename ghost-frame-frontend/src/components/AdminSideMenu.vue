<script setup>
import { useRouter } from 'vue-router'
import {
  Avatar,
  Connection,
  HomeFilled,
  Menu,
  Setting,
  User,
} from '@element-plus/icons-vue'
import { normalizeMenuRouteName } from '../stores/user'

defineOptions({ name: 'AdminSideMenu' })

defineProps({
  menus: {
    type: Array,
    default: () => [],
  },
})

const router = useRouter()

const ICON_BY_ROUTE = {
  'admin-dashboard': HomeFilled,
  'admin-users': User,
  'admin-roles': Avatar,
  'admin-menus': Menu,
  'admin-api-resources': Connection,
}

function pagePath(item) {
  const routeName = normalizeMenuRouteName(item.routeName)
  if (routeName && router.hasRoute(routeName)) {
    return router.resolve({ name: routeName }).path
  }
  if (typeof item.routeName === 'string' && item.routeName.startsWith('/')) {
    return item.routeName
  }
  return ''
}

function visibleChildren(item) {
  return (item.children ?? []).filter((child) => child.type !== 'BUTTON')
}

function iconOf(item) {
  const routeName = normalizeMenuRouteName(item.routeName)
  if (ICON_BY_ROUTE[routeName]) {
    return ICON_BY_ROUTE[routeName]
  }
  return item.type === 'DIR' ? Setting : Menu
}
</script>

<template>
  <template v-for="item in menus" :key="item.id">
    <el-sub-menu
      v-if="item.type === 'DIR' && visibleChildren(item).length"
      :index="`dir-${item.id}`"
    >
      <template #title>
        <el-icon><component :is="iconOf(item)" /></el-icon>
        <span>{{ item.name }}</span>
      </template>
      <AdminSideMenu :menus="visibleChildren(item)" />
    </el-sub-menu>
    <el-menu-item
      v-else-if="item.type === 'PAGE' && pagePath(item)"
      :index="pagePath(item)"
    >
      <el-icon><component :is="iconOf(item)" /></el-icon>
      <span>{{ item.name }}</span>
    </el-menu-item>
  </template>
</template>
