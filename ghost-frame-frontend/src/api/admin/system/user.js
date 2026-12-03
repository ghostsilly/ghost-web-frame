import request from '../../request'

/** 用户分页：GET /ghost/user/page，Query 参数 */
export function pageUsers(params) {
  return request.get('/user/page', { params })
}

/** 用户详情：GET /ghost/user/get/{userId} */
export function getUser(userId) {
  return request.get(`/user/get/${userId}`)
}
