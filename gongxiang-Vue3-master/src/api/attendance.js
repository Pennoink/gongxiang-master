import request from '@/utils/request'

export function checkIn(reservationId) {
  return request({
    url: '/attendance/checkin/' + reservationId,
    method: 'post'
  })
}

export function checkOut(reservationId) {
  return request({
    url: '/attendance/checkout/' + reservationId,
    method: 'post'
  })
}

export function getAttendanceByReservationId(reservationId) {
  return request({
    url: '/attendance/reservation/' + reservationId,
    method: 'get'
  })
}
