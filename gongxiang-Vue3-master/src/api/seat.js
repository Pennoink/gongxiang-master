import request from '@/utils/request'

/**
 * 座位相关API接口
 */

/**
 * 获取座位列表
 * @param {Object} query - 查询参数
 * @returns {Promise} - 返回座位列表数据
 */
export function listSeat(query) {
  return request({
    url: '/seat/list',
    method: 'get',
    params: query
  })
}

/**
 * 获取座位详情
 * @param {number} seatId - 座位ID
 * @returns {Promise} - 返回座位详情数据
 */
export function getSeat(seatId) {
  return request({
    url: '/seat/' + seatId,
    method: 'get'
  })
}

/**
 * 添加座位
 * @param {Object} data - 座位数据
 * @returns {Promise} - 返回添加结果
 */
export function addSeat(data) {
  return request({
    url: '/seat',
    method: 'post',
    data: data
  })
}

/**
 * 更新座位
 * @param {Object} data - 座位数据
 * @returns {Promise} - 返回更新结果
 */
export function updateSeat(data) {
  return request({
    url: '/seat',
    method: 'put',
    data: data
  })
}

/**
 * 删除座位
 * @param {number} id - 座位ID
 * @returns {Promise} - 返回删除结果
 */
export function delSeat(id) {
  return request({
    url: '/seat/' + id,
    method: 'delete'
  })
}

/**
 * 批量添加座位
 * @param {object} data - 包含roomId和count
 * @returns {Promise} - 返回添加结果
 */
export function batchAddSeats(data) {
  return request({
    url: '/seat/batchAdd',
    method: 'post',
    data: data
  })
}

/**
 * 批量删除座位
 * @param {object} data - 包含seatIds列表
 * @returns {Promise} - 返回删除结果
 */
export function batchDeleteSeats(data) {
  return request({
    url: '/seat/batchDelete',
    method: 'post',
    data: data
  })
}

/**
 * 批量更新座位状态
 * @param {object} data - 包含seatIds列表和status
 * @returns {Promise} - 返回更新结果
 */
export function batchUpdateStatus(data) {
  return request({
    url: '/seat/batchUpdateStatus',
    method: 'post',
    data: data
  })
}

/**
 * 根据自习室ID获取座位列表
 * @param {number} roomId - 自习室ID
 * @returns {Promise} - 返回座位列表数据
 */
export function getSeatsByRoom(roomId) {
  return request({
    url: '/seat/room/' + roomId,
    method: 'get'
  })
}

/**
 * 根据自习室ID和时间段获取座位可用性
 * @param {number} roomId - 自习室ID
 * @param {string} date - 日期（yyyy-MM-dd）
 * @param {string} startTime - 开始时间（HH:mm）
 * @param {string} endTime - 结束时间（HH:mm）
 * @returns {Promise} - 返回座位列表数据
 */
export function getSeatsAvailability(roomId, date, startTime, endTime) {
  return request({
    url: '/seat/room/' + roomId + '/availability',
    method: 'get',
    params: {
      date: date,
      startTime: startTime,
      endTime: endTime
    }
  })
}
