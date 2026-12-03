export const MENU_TYPE_LABEL = {
  DIR: '目录',
  PAGE: '页面',
  BUTTON: '按钮',
}

export const MENU_STATUS_LABEL = {
  ENABLED: '启用',
  DISABLED: '停用',
}

export function menuTypeLabel(type) {
  return MENU_TYPE_LABEL[type] ?? '未知类型'
}

export function menuStatusLabel(status) {
  return MENU_STATUS_LABEL[status] ?? '未知状态'
}
