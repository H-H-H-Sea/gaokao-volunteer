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

// ---------------------------------------------------------------------------
// Phase 4：用户 / 收藏 / 志愿方案（对接真实后端）
// ---------------------------------------------------------------------------

export interface PageResult<T> {
  total: number
  records: T[]
  page: number
  size: number
}

export interface User {
  id: number
  username: string
  nickname?: string
  phone?: string
  email?: string
  avatar?: string
  status: string
}

export interface LoginResponse {
  token: string
  userId: number
  username: string
  nickname?: string
}

export interface VolunteerItem {
  id: number
  universityId: number
  universityName?: string
  majorId?: number | null
  majorName?: string
  riskLevel: RiskLevel
  sortOrder: number
  recommendationScore?: number | null
  reason?: string | null
  remark?: string | null
}

export interface VolunteerPlan {
  id: number
  name: string
  province?: string
  year?: number
  subjectType?: string
  candidateScore?: number
  candidateRank?: number
  createdAt?: string
  updatedAt?: string
  items: VolunteerItem[]
}

// ---------------------------------------------------------------------------
// Phase 7：专业推荐 / 推荐历史 / 专业收藏
// ---------------------------------------------------------------------------

export interface MajorRecommendationResultVO {
  universityId: number
  universityName: string
  majorId: number
  majorName: string
  recommendationScore: number
  riskLevel: RiskLevel
  rankGap: number
  rankGapRate: number
  historicalAverageRank: number
  rankTrend: string
  enrollmentTrend: string
  equivalentRankUsed: number
  confidence: string
  reasons: RecommendationReasonVO[]
  dataSource: DataSource
}

export interface RecommendationHistory {
  id: number
  recommendationType: string
  province?: string
  year?: number
  subjectType?: string
  candidateScore?: number
  candidateRank?: number
  requestSnapshot: string
  resultSnapshot: string
  createdAt: string
}

export interface MajorFavorite {
  universityId: number
  universityName: string
  majorId: number
  majorName: string
  createdAt: string
}
