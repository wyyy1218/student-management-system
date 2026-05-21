import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const username = ref(localStorage.getItem('username') || '')
  const role = ref(localStorage.getItem('role') || '')
  const userId = ref(localStorage.getItem('userId') || '')

  function setUser(userData) {
    token.value = userData.token
    username.value = userData.username
    role.value = userData.role
    userId.value = userData.userId
    
    localStorage.setItem('token', userData.token)
    localStorage.setItem('username', userData.username)
    localStorage.setItem('role', userData.role)
    localStorage.setItem('userId', userData.userId)
  }

  function clearUser() {
    token.value = ''
    username.value = ''
    role.value = ''
    userId.value = ''
    
    localStorage.removeItem('token')
    localStorage.removeItem('username')
    localStorage.removeItem('role')
    localStorage.removeItem('userId')
  }

  return {
    token,
    username,
    role,
    userId,
    setUser,
    clearUser
  }
})

