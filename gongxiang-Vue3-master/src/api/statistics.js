import request from '@/utils/request'

/**
 * 统计相关API接口
 */

/**
 * 获取整体统计数据
 * @returns {Promise} - 返回整体统计数据
 */
export function getOverallStatistics() {
  return request({
    url: '/statistics/overall',
    method: 'get'
  })
}

/**
 * 获取按日期的预约统计数据
 * @param {number} days - 统计天数
 * @returns {Promise} - 返回预约统计数据
 */
export function getReservationStatisticsByDate(days) {
  return request({
    url: '/statistics/reservations/by-date',
    method: 'get',
    params: { days }
  })
}

/**
 * 获取自习室使用统计数据
 * @returns {Promise} - 返回自习室使用统计数据
 */
export function getRoomUsageStatistics() {
  return request({
    url: '/statistics/room/usage',
    method: 'get'
  })
}

/**
 * 获取用户统计数据
 * @param {number} userId - 用户ID
 * @returns {Promise} - 返回用户统计数据
 */
export function getUserStatistics(userId) {
  return request({
    url: '/statistics/user/' + userId,
    method: 'get'
  })
}