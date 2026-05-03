import request from '@/utils/request'

/**
 * 用户相关API接口
 */

/**
 * 获取用户列表
 * @param {Object} query - 查询参数
 * @returns {Promise} - 返回用户列表数据
 */
export function listUser(query) {
  return request({
    url: '/user/list',
    method: 'get',
    params: query
  })
}

/**
 * 获取所有用户列表（不带分页）
 * @returns {Promise} - 返回所有用户列表
 */
export function getUsers() {
  return request({
    url: '/user/all',
    method: 'get'
  })
}

/**
 * 获取用户详情
 * @param {number} userId - 用户ID
 * @returns {Promise} - 返回用户详情数据
 */
export function getUser(userId) {
  return request({
    url: '/user/' + userId,
    method: 'get'
  })
}

/**
 * 添加用户
 * @param {Object} data - 用户数据
 * @returns {Promise} - 返回添加结果
 */
export function addUser(data) {
  return request({
    url: '/user',
    method: 'post',
    data: data
  })
}

/**
 * 更新用户
 * @param {Object} data - 用户数据
 * @returns {Promise} - 返回更新结果
 */
export function updateUser(data) {
  return request({
    url: '/user',
    method: 'put',
    data: data
  })
}

/**
 * 删除用户
 * @param {number} userId - 用户ID
 * @returns {Promise} - 返回删除结果
 */
export function delUser(userId) {
  return request({
    url: '/user/' + userId,
    method: 'delete'
  })
}

/**
 * 通过邮箱找回密码（发送验证码）
 * @param {Object} data - 包含邮箱的对象
 * @returns {Promise} - 返回结果
 */
export function forgetPasswordByEmail(data) {
  return request({
    url: '/user/forgetPassword/email',
    method: 'post',
    data: data
  })
}

/**
 * 通过手机号找回密码（发送验证码）
 * @param {Object} data - 包含手机号的对象
 * @returns {Promise} - 返回结果
 */
export function forgetPasswordByPhone(data) {
  return request({
    url: '/user/forgetPassword/phone',
    method: 'post',
    data: data
  })
}

/**
 * 重置密码（学生端通过验证码）
 * @param {Object} data - 包含邮箱/手机号和新密码的对象
 * @returns {Promise} - 返回结果
 */
export function resetPassword(data) {
  return request({
    url: '/user/resetPassword',
    method: 'post',
    data: data
  })
}

/**
 * 管理员重置用户密码
 * @param {number} userId - 用户ID
 * @returns {Promise} - 返回结果
 */
export function adminResetPassword(userId) {
  return request({
    url: '/user/resetPassword/' + userId,
    method: 'put'
  })
}
