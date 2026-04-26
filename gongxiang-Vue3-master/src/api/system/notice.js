export function listNoticeTop(query) {
  return Promise.resolve({
    code: 200,
    msg: 'success',
    data: []
  })
}

export function markNoticeRead(query) {
  return Promise.resolve({
    code: 200,
    msg: 'success'
  })
}

export function markNoticeReadAll() {
  return Promise.resolve({
    code: 200,
    msg: 'success'
  })
}

export function getNotice(id) {
  return Promise.resolve({
    code: 200,
    msg: 'success',
    data: {}
  })
}
