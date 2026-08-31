import request from './request'
import type { MajorRecommendationResultVO, RiskLevel } from '@/types'

export interface MajorRecommendationPayload {
  province: string
  year: number
  subjectType: string
  score?: number
  rank: number
  preferredRegions?: string[]
  preferredMajors?: string[]
  preferredUniversityTypes?: string[]
  targetUniversityIds?: number[]
}

export function recommendMajors(payload: MajorRecommendationPayload): Promise<MajorRecommendationResultVO[]> {
  return request.post('/api/recommendations/majors', payload)
}

export type { RiskLevel }
