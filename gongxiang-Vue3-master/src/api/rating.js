import request from '@/utils/request'

/**
 * 座位评分相关API接口
 */

/**
 * 创建座位评分
 * @param {object} data - 评分数据
 * @returns {Promise} - 返回评分结果
 */
export function createSeatRating(data) {
  return request({
    url: '/rating/seat',
    method: 'post',
    data: data
  })
}

/**
 * 获取座位评分列表
 * @param {number} seatId - 座位ID
 * @returns {Promise} - 返回评分列表
 */
export function getSeatRatings(seatId) {
  return request({
    url: '/rating/seat/' + seatId,
    method: 'get'
  })
}

/**
 * 获取座位评分摘要
 * @param {number} seatId - 座位ID
 * @returns {Promise} - 返回评分摘要
 */
export function getSeatRatingSummary(seatId) {
  return request({
    url: '/rating/seat/summary/' + seatId,
    method: 'get'
  })
}

/**
 * 创建自习室评分
 * @param {object} data - 评分数据
 * @returns {Promise} - 返回评分结果
 */
export function createRoomRating(data) {
  return request({
    url: '/rating/room',
    method: 'post',
    data: data
  })
}

/**
 * 获取自习室评分列表
 * @param {number} roomId - 自习室ID
 * @returns {Promise} - 返回评分列表
 */
export function getRoomRatings(roomId) {
  return request({
    url: '/rating/room/' + roomId,
    method: 'get'
  })
}

/**
 * 获取自习室评分摘要
 * @param {number} roomId - 自习室ID
 * @returns {Promise} - 返回评分摘要
 */
export function getRoomRatingSummary(roomId) {
  return request({
    url: '/rating/room/summary/' + roomId,
    method: 'get'
  })
}

/**
 * 删除座位评分
 * @param {number} ratingId - 评分ID
 * @returns {Promise} - 返回删除结果
 */
export function deleteSeatRating(ratingId) {
  return request({
    url: '/rating/seat/' + ratingId,
    method: 'delete'
  })
}

/**
 * 删除自习室评分
 * @param {number} ratingId - 评分ID
 * @returns {Promise} - 返回删除结果
 */
export function deleteRoomRating(ratingId) {
  return request({
    url: '/rating/room/' + ratingId,
    method: 'delete'
  })
}