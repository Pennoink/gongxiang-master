import request from '@/utils/request'

export function getSystemSettings() {
  return request({
    url: '/system/setting',
    method: 'get'
  })
}

export function updateSystemSettings(data) {
  return request({
    url: '/system/setting',
    method: 'put',
    data: data
  })
}