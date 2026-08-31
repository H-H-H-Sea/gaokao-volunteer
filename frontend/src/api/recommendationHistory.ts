import request from './request'
import type { RecommendationHistory } from '@/types'

export function saveHistory(payload: {
  recommendationType: string
  province?: string
  year?: number
  subjectType?: string
  candidateScore?: number
  candidateRank?: number
  requestSnapshot: string
  resultSnapshot: string
}): Promise<RecommendationHistory> {
  return request.post('/api/recommendation-history', payload)
}

export function listHistory(): Promise<RecommendationHistory[]> {
  return request.get('/api/recommendation-history')
}

export function deleteHistory(id: number): Promise<void> {
  return request.delete(`/api/recommendation-history/${id}`)
}
