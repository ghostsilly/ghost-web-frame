import request from '../../request'

/** 权限角色分页：GET /ghost/permission-role/page，Query 参数 roleName、pageNum、pageSize */
export function pagePermissionRoles(params) {
  return request.get('/permission-role/page', { params })
}
