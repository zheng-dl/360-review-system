import axios from './axios'
import type { LoginRequest, AuthResponse } from '../types'

export const authApi = {
  login(data: LoginRequest) {
    return axios.post<any, AuthResponse>('/auth/login', data)
  },
  
  logout() {
    return axios.post('/auth/logout')
  }
}
