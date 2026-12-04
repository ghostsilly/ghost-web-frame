import request from '../../request'

/** 菜单列表：GET /ghost/menu/list，Query 只有 menuName */
export function listMenus(params) {
  return request.get('/menu/list', { params })
}

/** 菜单详情：GET /ghost/menu/getById/{id} */
export function getMenu(id) {
  return request.get(`/menu/getById/${id}`)
}

/** 新增菜单：POST /ghost/menu/save */
export function saveMenu(data) {
  return request.post('/menu/save', data)
}

/** 更新菜单：PUT /ghost/menu/update */
export function updateMenu(data) {
  return request.put('/menu/update', data)
}

/** 删除菜单：DELETE /ghost/menu/delete/{id} */
export function deleteMenu(id) {
  return request.delete(`/menu/delete/${id}`)
}
