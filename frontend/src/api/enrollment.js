import request from './request'

// For Students
export const enrollCourse = (courseId) => {
  return request({
    url: `/enrollments/student/enroll/${courseId}`,
    method: 'post'
  })
}

export const withdrawCourse = (courseId) => {
  return request({
    url: `/enrollments/student/withdraw/${courseId}`,
    method: 'post'
  })
}

// For Admins/Teachers
export const adminEnrollCourse = (studentId, courseId) => {
  return request({
    url: '/enrollments/admin/enroll',
    method: 'post',
    params: { studentId, courseId }
  })
}

export const adminWithdrawCourse = (studentId, courseId) => {
  return request({
    url: '/enrollments/admin/withdraw',
    method: 'post',
    params: { studentId, courseId }
  })
}

export const batchEnroll = (courseId, studentIds) => {
  return request({
    url: '/enrollments/batch',
    method: 'post',
    params: { courseId },
    data: studentIds
  })
}

export const getEnrollmentsByCourseId = (courseId) => {
  return request({
    url: `/enrollments/course/${courseId}`,
    method: 'get'
  })
}

export const getEnrollmentsByStudentId = (studentId) => {
  return request({
    url: `/enrollments/student/${studentId}`,
    method: 'get'
  })
}
