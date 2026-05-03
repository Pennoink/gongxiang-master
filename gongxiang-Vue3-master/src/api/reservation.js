import request from '@/utils/request'

/**
 * 预约相关API接口
 */

/**
 * 获取预约列表
 * @param {Object} query - 查询参数
 * @returns {Promise} - 返回预约列表数据
 */
export function listReservation(query) {
  return request({
    url: '/reservation/list',
    method: 'get',
    params: query
  })
}

/**
 * 获取预约列表（备用方法）
 * @param {Object} query - 查询参数
 * @returns {Promise} - 返回预约列表数据
 */
export function listReservations(query) {
  return request({
    url: '/reservation/list',
    method: 'get',
    params: query
  })
}

/**
 * 搜索预约
 * @param {Object} params - 搜索参数
 * @returns {Promise} - 返回搜索结果
 */
export function searchReservations(params) {
  return request({
    url: '/reservation/search',
    method: 'get',
    params: params
  })
}

/**
 * 获取预约详情
 * @param {number} reservationId - 预约ID
 * @returns {Promise} - 返回预约详情数据
 */
export function getReservation(reservationId) {
  return request({
    url: '/reservation/' + reservationId,
    method: 'get'
  })
}

/**
 * 创建预约
 * @param {Object} data - 预约数据
 * @returns {Promise} - 返回创建结果
 */
export function addReservation(data) {
  return request({
    url: '/reservation',
    method: 'post',
    data: data
  })
}

/**
 * 更新预约
 * @param {Object} data - 预约数据
 * @returns {Promise} - 返回更新结果
 */
export function updateReservation(data) {
  return request({
    url: '/reservation',
    method: 'put',
    data: data
  })
}

/**
 * 取消预约
 * @param {number} reservationId - 预约ID
 * @returns {Promise} - 返回取消结果
 */
export function cancelReservation(reservationId) {
  return request({
    url: '/reservation/' + reservationId,
    method: 'delete'
  })
}

/**
 * 删除预约
 * @param {number} reservationId - 预约ID
 * @returns {Promise} - 返回删除结果
 */
export function deleteReservation(reservationId) {
  return request({
    url: '/reservation/' + reservationId,
    method: 'delete'
  })
}

/**
 * 删除预约（备用方法）
 * @param {number} reservationId - 预约ID
 * @returns {Promise} - 返回删除结果
 */
export function delReservation(reservationId) {
  return request({
    url: '/reservation/' + reservationId,
    method: 'delete'
  })
}

/**
 * 获取用户的预约列表
 * @param {number} userId - 用户ID
 * @returns {Promise} - 返回用户预约列表
 */
export function getMyReservations(userId) {
  // 确保userId是数字类型
  const numericUserId = parseInt(userId)
  if (isNaN(numericUserId)) {
    return Promise.reject(new Error('无效的用户ID'))
  }
  return request({
    url: '/reservation/user/' + numericUserId,
    method: 'get'
  })
}

/**
 * 续约预约
 * @param {number} reservationId - 预约ID
 * @param {string} newEndTime - 新的结束时间
 * @returns {Promise} - 返回续约结果
 */
export function renewReservation(reservationId, newEndTime) {
  // 格式化时间为后端需要的格式
  const formattedEndTime = new Date(newEndTime).toISOString().slice(0, 19).replace('T', ' ')
  return request({
    url: '/reservation/renew/' + reservationId,
    method: 'put',
    data: {
      newEndTime: formattedEndTime
    }
  })
}

/**
 * 修改预约（支持修改时间和座位）
 * @param {number} reservationId - 预约ID
 * @param {Object} data - 修改数据（包含seatId, reservationDate, startTime, endTime）
 * @returns {Promise} - 返回修改结果
 */
export function modifyReservation(reservationId, data) {
  return request({
    url: '/reservation/update/' + reservationId,
    method: 'put',
    data: data
  })
}

/**
 * 获取用户预约统计数据
 * @param {number} userId - 用户ID
 * @returns {Promise} - 返回统计数据
 */
export function getUserStatistics(userId) {
  const numericUserId = parseInt(userId)
  if (isNaN(numericUserId)) {
    return Promise.reject(new Error('无效的用户ID'))
  }
  return request({
    url: '/reservation/statistics/' + numericUserId,
    method: 'get'
  })
}
