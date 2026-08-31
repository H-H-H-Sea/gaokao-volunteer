import request from './request'
import type { LoginResponse, User } from '@/types'

export function register(
  username: string,
  password: string,
  confirmPassword: string,
  nickname?: string,
): Promise<User> {
  return request.post('/api/auth/register', { username, password, confirmPassword, nickname })
}

export function login(username: string, password: string): Promise<LoginResponse> {
  return request.post('/api/auth/login', { username, password })
}

export function me(): Promise<User> {
  return request.get('/api/auth/me')
}
