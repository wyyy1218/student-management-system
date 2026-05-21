import request from './request'

export const getUserPage = (params) => {
  return request({
    url: '/users/page',
    method: 'get',
    params
  })
}

export const getUserById = (id) => {
  return request({
    url: `/users/${id}`,
    method: 'get'
  })
}

export const addUser = (data) => {
  return request({
    url: '/users',
    method: 'post',
    data
  })
}

export const updateUser = (data) => {
  return request({
    url: '/users',
    method: 'put',
    data
  })
}

export const deleteUser = (id) => {
  return request({
    url: `/users/${id}`,
    method: 'delete'
  })
}

export const getTeacherOptions = () => {
  return request({
    url: '/users/teachers',
    method: 'get'
  })
}

