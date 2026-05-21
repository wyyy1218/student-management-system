import request from './request'

export const getAllClasses = () => {
  return request({
    url: '/classes',
    method: 'get'
  })
}

export const getClassById = (id) => {
  return request({
    url: `/classes/${id}`,
    method: 'get'
  })
}

export const addClass = (data) => {
  return request({
    url: '/classes',
    method: 'post',
    data
  })
}

export const updateClass = (data) => {
  return request({
    url: '/classes',
    method: 'put',
    data
  })
}

export const deleteClass = (id) => {
  return request({
    url: `/classes/${id}`,
    method: 'delete'
  })
}

