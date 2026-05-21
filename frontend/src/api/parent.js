import request from './request'

export const getParentPage = (params) => {
  return request({
    url: '/parents/page',
    method: 'get',
    params
  })
}

export const getParentById = (id) => {
  return request({
    url: `/parents/${id}`,
    method: 'get'
  })
}

export const getParentsByStudentId = (studentId) => {
  return request({
    url: `/parents/student/${studentId}`,
    method: 'get'
  })
}

export const addParent = (data) => {
  return request({
    url: '/parents',
    method: 'post',
    data
  })
}

export const updateParent = (data) => {
  return request({
    url: '/parents',
    method: 'put',
    data
  })
}

export const deleteParent = (id) => {
  return request({
    url: `/parents/${id}`,
    method: 'delete'
  })
}

export const getMyStudent = () => {
  return request({
    url: '/students/my-student',
    method: 'get'
  })
}

