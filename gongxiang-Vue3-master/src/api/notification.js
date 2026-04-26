import request from '@/utils/request'

export function getNotifications(userId) {
  return request({
    url: '/notification/user/' + userId,
    method: 'get'
  })
}

export function getUnreadNotifications(userId) {
  return request({
    url: '/notification/user/' + userId + '/unread',
    method: 'get'
  })
}

export function markAsRead(notificationId) {
  return request({
    url: '/notification/read/' + notificationId,
    method: 'put'
  })
}

export function countUnreadNotifications(userId) {
  return request({
    url: '/notification/user/' + userId + '/unread/count',
    method: 'get'
  })
}

export function deleteNotification(notificationId) {
  return request({
    url: '/notification/' + notificationId,
    method: 'delete'
  })
}