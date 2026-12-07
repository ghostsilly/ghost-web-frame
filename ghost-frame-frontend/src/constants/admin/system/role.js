export const ROLE_STATUS_LABEL = {
  ENABLED: '启用',
  DISABLED: '停用',
}

export function roleStatusLabel(status) {
  return ROLE_STATUS_LABEL[status] ?? '未知状态'
}
