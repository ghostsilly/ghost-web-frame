import request from '../../request'

/** 权限角色分页：GET /ghost/permission-role/page，Query 参数 roleName、pageNum、pageSize */
export function pagePermissionRoles(params) {
  return request.get('/permission-role/page', { params })
}

/** 权限角色详情：GET /ghost/permission-role/getById/{id}，含 bindMenuVOList */
export function getPermissionRole(id) {
  return request.get(`/permission-role/getById/${id}`)
}

/** 新增或更新：POST /ghost/permission-role/save。无 roleId 为新增，有 roleId 为更新。含 remark、roleBindMenuDTOList */
export function savePermissionRole(data) {
  return request.post('/permission-role/save', data)
}

/** 删除权限角色：DELETE /ghost/permission-role/delete/{id} */
export function deletePermissionRole(id) {
  return request.delete(`/permission-role/delete/${id}`)
}
