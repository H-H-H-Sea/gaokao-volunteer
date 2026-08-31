import request from './request'
import type { PageResult, University } from '@/types'

export function addFavorite(universityId: number): Promise<void> {
  return request.post(`/api/favorites/universities/${universityId}`)
}

export function removeFavorite(universityId: number): Promise<void> {
  return request.delete(`/api/favorites/universities/${universityId}`)
}

export function listFavorites(page = 1, size = 100): Promise<PageResult<University>> {
  return request.get('/api/favorites/universities', { params: { page, size } })
}
