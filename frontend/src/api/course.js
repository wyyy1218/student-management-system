import request from './request'

export const getCoursePage = (params) => {
  return request({
    url: '/courses/page',
    method: 'get',
    params
  })
}

export const getStudentCoursePage = (params) => {
  return request({
    url: '/courses/student/page',
    method: 'get',
    params
  })
}

export const getAllCourses = () => {
  return request({
    url: '/courses',
    method: 'get'
  })
}

export const getCourseById = (id) => {
  return request({
    url: `/courses/${id}`,
    method: 'get'
  })
}

export const addCourse = (data) => {
  return request({
    url: '/courses',
    method: 'post',
    data
  })
}

export const updateCourse = (data) => {
  return request({
    url: '/courses',
    method: 'put',
    data
  })
}

export const deleteCourse = (id) => {
  return request({
    url: `/courses/${id}`,
    method: 'delete'
  })
}
