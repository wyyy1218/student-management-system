import request from './request'

export const getStudentPage = (params) => {
  return request({
    url: '/students/page',
    method: 'get',
    params
  })
}

export const getStudentById = (id) => {
  return request({
    url: `/students/${id}`,
    method: 'get'
  })
}

export const getStudentDetail = (id) => {
  return request({
    url: `/students/${id}/detail`,
    method: 'get'
  })
}

export const addStudent = (data) => {
  return request({
    url: '/students',
    method: 'post',
    data
  })
}

export const updateStudent = (data) => {
  return request({
    url: '/students',
    method: 'put',
    data
  })
}

export const deleteStudent = (id) => {
  return request({
    url: `/students/${id}`,
    method: 'delete'
  })
}

export const getStudentsByClassId = (classId) => {
  return request({
    url: `/students/class/${classId}`,
    method: 'get'
  })
}

export const exportStudents = (params) => {
  return request({
    url: '/students/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

export const getStudentOptions = () => {
  return request({
    url: '/students/options',
    method: 'get'
  })
}

