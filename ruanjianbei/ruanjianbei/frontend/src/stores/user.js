import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import request from '../api/request'

export const useUserStore = defineStore('user', () => {
  const user = ref(null)
  const token = ref(localStorage.getItem('token') || '')
  const router = useRouter()
  
  const isLoggedIn = computed(() => !!token.value)
  
  async function login(username, password) {
    try {
      const res = await request.post('/api/v1/auth/login', { username, password })
      
      if (res.data.code === 200) {
        token.value = res.data.data.token
        user.value = res.data.data.user
        localStorage.setItem('token', token.value)
        localStorage.setItem('user', JSON.stringify(user.value))
        
        return { success: true }
      }
      
      return { success: false, message: res.data.message || '登录失败' }
    } catch (error) {
      return { success: false, message: error.response?.data?.message || '登录失败，请检查网络连接' }
    }
  }
  
  async function register(userData) {
    try {
      const res = await request.post('/api/v1/auth/register', userData)
      
      if (res.data.code === 200) {
        return { success: true, data: res.data.data }
      }
      
      return { success: false, message: res.data.message || '注册失败' }
    } catch (error) {
      return { success: false, message: error.response?.data?.message || '注册失败，请检查网络连接' }
    }
  }
  
  async function fetchUserInfo() {
    try {
      const res = await request.get('/api/v1/auth/me')
      
      if (res.data.code === 200) {
        user.value = res.data.data
        localStorage.setItem('user', JSON.stringify(user.value))
        return res.data.data
      }
    } catch (error) {
      console.error('获取用户信息失败:', error)
    }
    
    return null
  }
  
  function logout() {
    user.value = null
    token.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    router.push('/login')
  }
  
  function initFromStorage() {
    const storedUser = localStorage.getItem('user')
    if (storedUser) {
      try {
        user.value = JSON.parse(storedUser)
      } catch (e) {
        user.value = null
      }
    }
  }
  
  initFromStorage()
  
  return {
    user,
    token,
    isLoggedIn,
    login,
    register,
    fetchUserInfo,
    logout
  }
})
