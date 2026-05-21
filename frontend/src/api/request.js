import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers.Authorization = `Bearer ${userStore.token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    if (response.config?.responseType === 'blob') {
      return response
    }
    const res = response.data
    if (res.code === 200) {
      return res
    } else {
      // 不在这里显示错误，让调用方处理
      return Promise.reject(new Error(res.message || '请求失败'))
    }
  },
  error => {
    if (error.response) {
      if (error.response.status === 401) {
        // Token过期或无效，清除用户信息并跳转登录
        const userStore = useUserStore()
        const message = error.response.data?.message || '登录已过期，请重新登录'
        userStore.clearUser()
        // 避免重复跳转
        if (router.currentRoute.value.path !== '/login') {
          router.push('/login').then(() => {
            ElMessage.error(message)
          })
        }
      } else if (error.response.status === 403) {
        // 检查是否是token过期导致的403（后端可能返回403而不是401）
        const message = error.response.data?.message || ''
        if (message.includes('过期') || message.includes('expired') || message.includes('Token')) {
          const userStore = useUserStore()
          userStore.clearUser()
          if (router.currentRoute.value.path !== '/login') {
            router.push('/login').then(() => {
              ElMessage.error('登录已过期，请重新登录')
            })
          }
        } else {
          ElMessage.error('权限不足，无法访问该资源')
        }
      } else if (error.response.status === 404) {
        ElMessage.error('请求的资源不存在，请检查后端服务是否启动')
      } else if (error.response.status >= 500) {
        ElMessage.error('服务器错误，请稍后重试')
      } else {
        // 其他错误由调用方处理，这里不显示
        const message = error.response.data?.message || '请求失败'
        // 只在非静默模式下显示
        if (!error.config?.silent) {
          ElMessage.error(message)
        }
      }
    } else if (error.request) {
      // 请求已发出但没有收到响应
      ElMessage.error('无法连接到服务器，请检查后端服务是否启动（端口8080）')
    } else {
      ElMessage.error('网络错误，请稍后重试')
    }
    return Promise.reject(error)
  }
)

export default request

