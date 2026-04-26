import request from '@/utils/request'

/**
 * 自习室相关API接口
 */

/**
 * 获取自习室列表
 * @param {Object} query - 查询参数
 * @returns {Promise} - 返回自习室列表数据
 */
export function listStudyRoom(query) {
  return request({
    url: '/studyRoom/list',
    method: 'get',
    params: query
  })
}

/**
 * 获取自习室详情
 * @param {number} id - 自习室ID
 * @returns {Promise} - 返回自习室详情数据
 */
export function getStudyRoom(id) {
  return request({
    url: '/studyRoom/' + id,
    method: 'get'
  })
}

/**
 * 添加自习室
 * @param {Object} data - 自习室数据
 * @returns {Promise} - 返回添加结果
 */
export function addStudyRoom(data) {
  return request({
    url: '/studyRoom',
    method: 'post',
    data: data
  })
}

/**
 * 更新自习室
 * @param {Object} data - 自习室数据
 * @returns {Promise} - 返回更新结果
 */
export function updateStudyRoom(data) {
  return request({
    url: '/studyRoom',
    method: 'put',
    data: data
  })
}

/**
 * 删除自习室
 * @param {number} id - 自习室ID
 * @returns {Promise} - 返回删除结果
 */
export function deleteStudyRoom(id) {
  return request({
    url: '/studyRoom/' + id,
    method: 'delete'
  })
}

/**
 * 获取自习室使用情况
 * @returns {Promise} - 返回自习室使用情况数据
 */
export function getRoomUsage() {
  return request({
    url: '/studyRoom/usage',
    method: 'get'
  })
}
