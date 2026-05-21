import request from './request'

export const submitLeaveApplication = (data) => {
  return request({
    url: '/leave-applications',
    method: 'post',
    data
  })
}

export const approveLeaveApplication = (id, status) => {
  return request({
    url: `/leave-applications/${id}/approve`,
    method: 'post',
    params: { status }
  })
}

export const getLeaveApplicationPage = (params) => {
  return request({
    url: '/leave-applications/page',
    method: 'get',
    params
  })
}

export const getLeaveApplicationById = (id) => {
  return request({
    url: `/leave-applications/${id}`,
    method: 'get'
  })
}

