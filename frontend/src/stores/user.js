import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import axios from 'axios'

const API_BASE = '/api'

export const useUserStore = defineStore('user', () => {
  // 状态
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
  const token = ref(localStorage.getItem('token') || null)

  // 计算属性
  const isLoggedIn = computed(() => !!token.value)

  // 方法
  function setUser(userData, tokenData) {
    user.value = userData
    token.value = tokenData
    localStorage.setItem('user', JSON.stringify(userData))
    localStorage.setItem('token', tokenData)
    
    // 设置默认请求头
    axios.defaults.headers.common['Authorization'] = `Bearer ${tokenData}`
  }

  function logout() {
    user.value = null
    token.value = null
    localStorage.removeItem('user')
    localStorage.removeItem('token')
    delete axios.defaults.headers.common['Authorization']
  }

  async function login(username, password) {
    const response = await axios.post(`${API_BASE}/auth/login`, {
      username,
      password
    })
    
    const { user: userData, token: tokenData } = response.data
    setUser(userData, tokenData)
    
    return userData
  }

  async function register(username, email, password) {
    const response = await axios.post(`${API_BASE}/auth/register`, {
      username,
      email,
      password
    })
    
    const { user: userData, token: tokenData } = response.data
    setUser(userData, tokenData)
    
    return userData
  }

  return {
    user,
    token,
    isLoggedIn,
    setUser,
    logout,
    login,
    register
  }
})
