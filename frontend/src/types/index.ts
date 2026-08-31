export type RiskLevel = 'RUSH' | 'STABLE' | 'SAFE'
export type DataSource = 'MOCK' | 'REAL'

export interface University {
  id: number
  code: string
  name: string
  englishName: string
  province: string
  city: string
  level: string
  type: string
  nature: string
  website?: string
  description: string
  tags: string[]
  dataSource: DataSource
}

export interface AdmissionRecord {
  id: number
  universityId: number
  province: string
  year: number
  subjectType: string
  minScore: number
  minRank: number
  avgScore: number
  admitCount: number
  dataSource: DataSource
}

export interface Major {
  id: number
  code: string
  name: string
  category: string
  description: string
  dataSource: DataSource
}

export interface UniversityMajor {
  id: number
  universityId: number
  majorId: number
  minScore: number
  dataSource: DataSource
}

export interface EnrollmentPlan {
  id: number
  universityId: number
  province: string
  year: number
  planCount: number
  dataSource: DataSource
}

export interface RecommendationReasonVO {
  type: string
  code: string
  text: string
}

export interface RecommendationResultVO {
  universityId: number
  universityName: string
  recommendationScore: number
  riskLevel: RiskLevel
  rankGap: number
  rankGapRate: number
  historicalAverageRank: number
  rankTrend: number
  enrollmentTrend: number
  reasons: RecommendationReasonVO[]
  summary: string
  dataSource: DataSource
}

export interface RecommendConditions {
  province: string
  year: number
  score: number
  rank: number
  subjectCombination: string
  regionPreference?: string
  majorPreference?: string
  universityLevelPreference?: string
}

export interface RecommendationResponse {
  results: RecommendationResultVO[]
  excludedCount: number
  dataSource: DataSource
}

export interface VolunteerItem {
  id: number
  universityId: number
  universityName: string
  majorName?: string
  riskLevel: RiskLevel
  recommendationScore: number
  reason: string
  dataSource: DataSource
}

export interface VolunteerPlan {
  id: number
  name: string
  province: string
  year: number
  score: number
  rank: number
  items: VolunteerItem[]
}
