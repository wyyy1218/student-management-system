import request from './request'

export const recordGrade = (data) => {
  return request({
    url: '/grades',
    method: 'post',
    data
  })
}

export const batchRecordGrades = (data) => {
  return request({
    url: '/grades/batch',
    method: 'post',
    data
  })
}

export const getGradePage = (params) => {
  return request({
    url: '/grades/page',
    method: 'get',
    params
  })
}

export const getGradesByStudentId = (studentId) => {
  return request({
    url: `/grades/student/${studentId}`,
    method: 'get'
  })
}

export const getGradesByCourseId = (courseId) => {
  return request({
    url: `/grades/course/${courseId}`,
    method: 'get'
  })
}

export const downloadGradeTemplate = () => {
  return request({
    url: '/grades/template',
    method: 'get',
    responseType: 'blob'
  })
}

export const importGradesFromExcel = (courseId, file) => {
  const formData = new FormData()
  formData.append('courseId', courseId)
  formData.append('file', file)
  return request({
    url: '/grades/import',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export const getGradeStatistics = (params) => {
  return request({
    url: '/grades/statistics',
    method: 'get',
    params
  })
}

