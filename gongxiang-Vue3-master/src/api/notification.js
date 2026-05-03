import request from '@/utils/request'

/**
 * 获取用户的所有通知
 * @param {number} userId - 用户ID
 * @returns {Promise} - 返回通知列表
 */
export function getNotifications(userId) {
  const numericUserId = parseInt(userId)
  if (isNaN(numericUserId)) {
    return Promise.reject(new Error('无效的用户ID'))
  }
  return request({
    url: '/notification/user/' + numericUserId,
    method: 'get'
  })
}

/**
 * 获取用户的未读通知
 * @param {number} userId - 用户ID
 * @returns {Promise} - 返回未读通知列表
 */
export function getUnreadNotifications(userId) {
  const numericUserId = parseInt(userId)
  if (isNaN(numericUserId)) {
    return Promise.reject(new Error('无效的用户ID'))
  }
  return request({
    url: '/notification/user/' + numericUserId + '/unread',
    method: 'get'
  })
}

/**
 * 标记通知为已读
 * @param {number} notificationId - 通知ID
 * @returns {Promise} - 返回标记结果
 */
export function markNotificationAsRead(notificationId) {
  return request({
    url: '/notification/read/' + notificationId,
    method: 'put'
  })
}

/**
 * 获取未读通知数量
 * @param {number} userId - 用户ID
 * @returns {Promise} - 返回未读数量
 */
export function getUnreadCount(userId) {
  const numericUserId = parseInt(userId)
  if (isNaN(numericUserId)) {
    return Promise.reject(new Error('无效的用户ID'))
  }
  return request({
    url: '/notification/user/' + numericUserId + '/unread/count',
    method: 'get'
  })
}

/**
 * 删除通知
 * @param {number} notificationId - 通知ID
 * @returns {Promise} - 返回删除结果
 */
export function deleteNotification(notificationId) {
  return request({
    url: '/notification/' + notificationId,
    method: 'delete'
  })
}

/**
 * 发送系统通知给所有用户
 * @param {object} data - 通知数据 {title, content}
 * @returns {Promise} - 返回发送结果
 */
export function sendNotificationToAll(data) {
  return request({
    url: '/notification/send/all',
    method: 'post',
    data: data
  })
}

/**
 * 发送系统通知给指定用户
 * @param {object} data - 通知数据 {title, content, userIds}
 * @returns {Promise} - 返回发送结果
 */
export function sendNotificationToUsers(data) {
  return request({
    url: '/notification/send/users',
    method: 'post',
    data: data
  })
}