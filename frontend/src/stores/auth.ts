import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '../api/auth'
import type { LoginRequest, AuthResponse } from '../types'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(localStorage.getItem('token'))
  const username = ref<string | null>(localStorage.getItem('username'))
  const role = ref<string | null>(localStorage.getItem('role'))
  
  const isAuthenticated = computed(() => !!token.value)
  const isAdmin = computed(() => role.value === 'ADMIN')
  const isReviewee = computed(() => role.value === 'REVIEWEE')
  
  async function login(credentials: LoginRequest) {
    const response = await authApi.login(credentials)
    
    token.value = response.token
    username.value = response.username
    role.value = response.role
    
    localStorage.setItem('token', response.token)
    localStorage.setItem('username', response.username)
    localStorage.setItem('role', response.role)
    
    return response
  }
  
  async function logout() {
    try {
      await authApi.logout()
    } finally {
      token.value = null
      username.value = null
      role.value = null
      
      localStorage.removeItem('token')
      localStorage.removeItem('username')
      localStorage.removeItem('role')
    }
  }
  
  return {
    token,
    username,
    role,
    isAuthenticated,
    isAdmin,
    isReviewee,
    login,
    logout
  }
})
