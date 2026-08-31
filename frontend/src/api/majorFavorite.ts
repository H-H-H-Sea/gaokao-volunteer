import request from './request'
import type { PageResult, MajorFavorite } from '@/types'

export function addMajorFavorite(universityId: number, majorId: number): Promise<void> {
  return request.post(`/api/favorites/majors/${universityId}/${majorId}`)
}

export function removeMajorFavorite(universityId: number, majorId: number): Promise<void> {
  return request.delete(`/api/favorites/majors/${universityId}/${majorId}`)
}

export function listMajorFavorites(page = 1, size = 100): Promise<PageResult<MajorFavorite>> {
  return request.get('/api/favorites/majors', { params: { page, size } })
}
