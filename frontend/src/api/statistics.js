import request from './request'

export const getOverallStatistics = () => {
  return request({
    url: '/statistics/overall',
    method: 'get'
  })
}

export const getAttendanceStatisticsByStudent = (params) => {
  return request({
    url: '/statistics/attendance/student',
    method: 'get',
    params
  })
}

export const getAttendanceStatisticsByCourse = (params) => {
  return request({
    url: '/statistics/attendance/course',
    method: 'get',
    params
  })
}

export const getAttendanceStatisticsByDate = (params) => {
  return request({
    url: '/statistics/attendance/date',
    method: 'get',
    params
  })
}

export const exportAttendanceStatistics = (params) => {
  return request({
    url: '/statistics/attendance/export',
    method: 'get',
    params,
    responseType: 'blob'
  }).then(response => {
    // 创建下载链接
    const blob = new Blob([response.data], { 
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' 
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    
    // 从响应头获取文件名，如果没有则使用默认名称
    const contentDisposition = response.headers['content-disposition']
    let fileName = '考勤统计.xlsx'
    if (contentDisposition) {
      const fileNameMatch = contentDisposition.match(/filename[^;=\n]*=((['"]).*?\2|[^;\n]*)/)
      if (fileNameMatch && fileNameMatch[1]) {
        fileName = decodeURIComponent(fileNameMatch[1].replace(/['"]/g, ''))
      }
    }
    
    link.setAttribute('download', fileName)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
  })
}

