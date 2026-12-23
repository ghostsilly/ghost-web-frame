import request from '../../request'

/** 用户分页：GET /ghost/user/page，Query 参数 */
export function pageUsers(params) {
  return request.get('/user/page', { params })
}

/** 用户详情：GET /ghost/user/get/{userId}。含 remark、userBindRoleDTOList */
export function getUser(userId) {
  return request.get(`/user/get/${userId}`)
}

/** 新增用户：POST /ghost/user/add。密码由后端写入，请求体为 NewUserDTO */
export function addUser(data) {
  return request.post('/user/add', data)
}

/** 更新用户：PUT /ghost/user/update。请求体为 NewUserDTO，需带 id */
export function updateUser(data) {
  return request.put('/user/update', data)
}

/** 删除用户：DELETE /ghost/user/delete/{id}。不能删除当前登录用户 */
export function deleteUser(id) {
  return request.delete(`/user/delete/${id}`)
}
