import request from './request'

export const sendNotification = (data) => {
  return request({
    url: '/notifications',
    method: 'post',
    data
  })
}

export const getNotificationPage = (params) => {
  return request({
    url: '/notifications/page',
    method: 'get',
    params
  })
}

export const getNotificationById = (id) => {
  return request({
    url: `/notifications/${id}`,
    method: 'get'
  })
}

export const deleteNotification = (id) => {
  return request({
    url: `/notifications/${id}`,
    method: 'delete'
  })
}

export const getMyNotifications = (params) => {
  return request({
    url: '/notifications/my',
    method: 'get',
    params
  })
}

