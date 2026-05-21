import request from './request'

export const recordAttendance = (data) => {
  return request({
    url: '/attendance',
    method: 'post',
    data
  })
}

export const batchRecordAttendance = (data) => {
  return request({
    url: '/attendance/batch',
    method: 'post',
    data
  })
}

export const getAttendancePage = (params) => {
  return request({
    url: '/attendance/page',
    method: 'get',
    params
  })
}

export const getAttendanceSheet = (courseId, date) => {
  return request({
    url: '/attendance/sheet',
    method: 'get',
    params: { courseId, date }
  })
}

