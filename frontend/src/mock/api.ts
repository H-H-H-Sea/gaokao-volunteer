import type {
  University,
  Major,
  AdmissionRecord,
  UniversityMajor,
  EnrollmentPlan,
  RecommendConditions,
  RecommendationResultVO,
  RecommendationReasonVO,
  RecommendationResponse,
  RiskLevel,
  VolunteerPlan,
  VolunteerItem,
} from '@/types'
import {
  DATA_SOURCE,
  universities,
  majors,
  admissionRecords,
  universityMajors,
  enrollmentPlans,
  getUniversity,
  getMajor,
} from './data'

const delay = (ms = 300) => new Promise((r) => setTimeout(r, ms))

// ---------------------------------------------------------------------------
// 推荐算法阈值（对应 Phase 0 设计的 RecommendationConfig，此处以常量模拟）
// ---------------------------------------------------------------------------
const RECOMMEND_CONFIG = {
  safeThreshold: 0.3,
  stableLow: 0,
  rushLow: -0.15,
  baseWeights: [0.25, 0.35, 0.4], // 近三年权重：越新权重越高
  enrollmentShrink: -0.12, // 招生明显缩招阈值
  enrollmentExpand: 0.06, // 招生明显扩招阈值
  rankHarder: -0.08, // 位次明显变难阈值
}

function clamp(v: number, min: number, max: number) {
  return Math.max(min, Math.min(max, v))
}

function fmtPct(x: number) {
  return `${(x * 100).toFixed(1)}%`
}

function weightedAvg(values: number[], weights: number[]) {
  const w = weights.slice(weights.length - values.length)
  const sumW = w.reduce((a, b) => a + b, 0) || 1
  return values.reduce((s, v, i) => s + v * w[i], 0) / sumW
}

// ---------------------------------------------------------------------------
// 院校级推荐指标计算（对每所候选院校）
// ---------------------------------------------------------------------------
function computeRecommendation(
  university: University,
  candidateRank: number,
  conditions: RecommendConditions,
): RecommendationResultVO | null {
  const records = admissionRecords
    .filter((r) => r.universityId === university.id)
    .sort((a, b) => a.year - b.year)

  if (records.length === 0) return null

  const years = records.map((r) => r.year)
  const ranks = records.map((r) => r.minRank)
  const counts = records.map((r) => r.admitCount)

  const historicalAverageRank = weightedAvg(ranks, RECOMMEND_CONFIG.baseWeights)
  const rankGap = Math.round(historicalAverageRank - candidateRank)
  const rankGapRate = rankGap / historicalAverageRank

  // 位次趋势（相对变化，正 = 位次上行 = 变容易）
  const rankTrend =
    records.length >= 2
      ? (ranks[ranks.length - 1] - ranks[0]) / ranks[0]
      : 0

  // 招生计划趋势（最新年相对前些年均值）
  const prevAvg =
    counts.slice(0, counts.length - 1).reduce((a, b) => a + b, 0) /
    (counts.length - 1 || 1)
  const enrollmentTrend =
    records.length >= 2 ? (counts[counts.length - 1] - prevAvg) / prevAvg : 0

  // 位次波动程度（标准差 / 均值）
  const mean = ranks.reduce((a, b) => a + b, 0) / ranks.length
  const variance =
    ranks.reduce((a, b) => a + (b - mean) * (b - mean), 0) / ranks.length
  const volatility = Math.sqrt(variance) / mean

  // riskLevel 判定（以归一化 rankGapRate 为主判据）
  let riskLevel: RiskLevel | null = null
  if (rankGapRate >= RECOMMEND_CONFIG.safeThreshold) riskLevel = 'SAFE'
  else if (rankGapRate >= RECOMMEND_CONFIG.stableLow) riskLevel = 'STABLE'
  else if (rankGapRate >= RECOMMEND_CONFIG.rushLow) riskLevel = 'RUSH'
  if (!riskLevel) return null // 差距过大，不推荐

  const reasons: RecommendationReasonVO[] = []

  // 位次对比理由
  if (rankGap >= 0) {
    reasons.push({
      type: 'RANK_GAP',
      code: 'RANK_GAP_AHEAD',
      text: `近三年加权平均最低位次约 ${Math.round(historicalAverageRank)} 名，考生位次 ${candidateRank} 名，领先约 ${Math.abs(rankGap)} 名（相对领先 ${fmtPct(rankGapRate)}）`,
    })
  } else {
    reasons.push({
      type: 'RANK_GAP',
      code: 'RANK_GAP_BEHIND',
      text: `近三年加权平均最低位次约 ${Math.round(historicalAverageRank)} 名，考生位次 ${candidateRank} 名，落后约 ${Math.abs(rankGap)} 名（相对落后 ${fmtPct(Math.abs(rankGapRate))}）`,
    })
  }

  // 位次趋势理由
  if (rankTrend > 0.03) {
    reasons.push({
      type: 'RANK_TREND',
      code: 'RANK_TREND_EASIER',
      text: `近三年录取位次呈上行趋势（${fmtPct(rankTrend)}），报考难度略有下降`,
    })
  } else if (rankTrend < -0.03) {
    reasons.push({
      type: 'RANK_TREND',
      code: 'RANK_TREND_HARDER',
      text: `近三年录取位次呈下行趋势（${fmtPct(rankTrend)}），报考难度逐年上升`,
    })
  }

  // 招生计划趋势理由
  if (enrollmentTrend > RECOMMEND_CONFIG.enrollmentExpand) {
    reasons.push({
      type: 'ENROLLMENT_TREND',
      code: 'ENROLLMENT_EXPAND',
      text: `最新一年招生计划明显增加（${fmtPct(enrollmentTrend)}），录取机会上升`,
    })
  } else if (enrollmentTrend < RECOMMEND_CONFIG.enrollmentShrink) {
    reasons.push({
      type: 'ENROLLMENT_TREND',
      code: 'ENROLLMENT_SHRINK',
      text: `最新一年招生计划明显减少（${fmtPct(enrollmentTrend)}），录取难度上升`,
    })
  }

  // 数据缺失提示
  if (records.length < 3) {
    reasons.push({
      type: 'DATA_MISSING',
      code: 'DATA_INCOMPLETE',
      text: `仅有 ${records.length} 年录取数据，评估结果仅供参考`,
    })
  }

  // 趋势微调：明显缩招或明显变难时，风险等级下调一档
  let adjustedLevel = riskLevel
  if (
    enrollmentTrend < RECOMMEND_CONFIG.enrollmentShrink ||
    rankTrend < RECOMMEND_CONFIG.rankHarder
  ) {
    if (riskLevel === 'SAFE') {
      adjustedLevel = 'STABLE'
      reasons.push({
        type: 'RISK_LEVEL',
        code: 'RISK_DOWNGRADE',
        text: '因招生计划收缩或录取位次下行，风险等级由「保」下调为「稳」',
      })
    } else if (riskLevel === 'STABLE') {
      adjustedLevel = 'RUSH'
      reasons.push({
        type: 'RISK_LEVEL',
        code: 'RISK_DOWNGRADE',
        text: '因招生计划收缩或录取位次下行，风险等级由「稳」下调为「冲」',
      })
    }
  }

  // recommendationScore 计算（0-100）
  const ideal = 0.12
  const rankFit = clamp(Math.round(45 - Math.abs(rankGapRate - ideal) * 55), 10, 45)

  let preferenceMatch = 0
  if (conditions.regionPreference && conditions.regionPreference !== '不限') {
    if (university.province === conditions.regionPreference) preferenceMatch += 10
  }
  if (conditions.universityLevelPreference && conditions.universityLevelPreference !== '不限') {
    if (university.level === conditions.universityLevelPreference) preferenceMatch += 7
  }
  preferenceMatch = clamp(preferenceMatch, 0, 25)

  let trendBonus = 8
  if (enrollmentTrend > RECOMMEND_CONFIG.enrollmentExpand) trendBonus += 3.5
  else if (enrollmentTrend < RECOMMEND_CONFIG.enrollmentShrink) trendBonus -= 3.5
  if (rankTrend > 0.03) trendBonus += 3.5
  else if (rankTrend < RECOMMEND_CONFIG.rankHarder) trendBonus -= 3.5
  trendBonus = clamp(Math.round(trendBonus), 0, 15)

  let stability = 12
  if (records.length === 3) stability += 3
  else stability -= 4
  if (volatility > 0.08) stability -= 3
  stability = clamp(stability, 0, 15)

  const recommendationScore = clamp(
    rankFit + preferenceMatch + trendBonus + stability,
    0,
    100,
  )

  const levelLabel: Record<RiskLevel, string> = {
    RUSH: '冲刺',
    STABLE: '稳妥',
    SAFE: '保底',
  }

  const summary = `${university.name} 近三年加权平均最低位次约 ${Math.round(
    historicalAverageRank,
  )} 名，考生位次 ${candidateRank} 名，综合评估为「${levelLabel[adjustedLevel]}」。`

  return {
    universityId: university.id,
    universityName: university.name,
    recommendationScore,
    riskLevel: adjustedLevel,
    rankGap,
    rankGapRate,
    historicalAverageRank: Math.round(historicalAverageRank),
    rankTrend,
    enrollmentTrend,
    reasons,
    summary,
    dataSource: DATA_SOURCE,
  }
}

// ---------------------------------------------------------------------------
// 对外 API（模拟）
// ---------------------------------------------------------------------------
export async function fetchRecommendations(
  conditions: RecommendConditions,
): Promise<RecommendationResponse> {
  await delay(500)
  const list: RecommendationResultVO[] = []
  let excludedCount = 0

  for (const u of universities) {
    // 可选：地区偏好 / 层次偏好过滤
    if (conditions.universityLevelPreference && conditions.universityLevelPreference !== '不限') {
      if (u.level !== conditions.universityLevelPreference) continue
    }
    if (conditions.regionPreference && conditions.regionPreference !== '不限') {
      if (u.province !== conditions.regionPreference) continue
    }
    const result = computeRecommendation(u, conditions.rank, conditions)
    if (result) list.push(result)
    else excludedCount++
  }

  list.sort((a, b) => b.recommendationScore - a.recommendationScore)
  return { results: list, excludedCount, dataSource: DATA_SOURCE }
}

export async function fetchUniversities(params?: {
  keyword?: string
  province?: string
  level?: string
  type?: string
}): Promise<University[]> {
  await delay(250)
  let list = [...universities]
  if (params?.keyword) {
    list = list.filter((u) => u.name.includes(params.keyword!))
  }
  if (params?.province && params.province !== '全部') {
    list = list.filter((u) => u.province === params.province)
  }
  if (params?.level && params.level !== '全部') {
    list = list.filter((u) => u.level === params.level)
  }
  if (params?.type && params.type !== '全部') {
    list = list.filter((u) => u.type === params.type)
  }
  return list
}

export async function fetchUniversity(id: number): Promise<University | undefined> {
  await delay(200)
  return getUniversity(id)
}

export async function fetchAdmissionRecords(universityId: number): Promise<AdmissionRecord[]> {
  await delay(200)
  return admissionRecords
    .filter((r) => r.universityId === universityId)
    .sort((a, b) => a.year - b.year)
}

export async function fetchEnrollmentPlans(universityId: number): Promise<EnrollmentPlan[]> {
  await delay(200)
  return enrollmentPlans
    .filter((r) => r.universityId === universityId)
    .sort((a, b) => a.year - b.year)
}

export async function fetchUniversityMajors(universityId: number): Promise<UniversityMajor[]> {
  await delay(200)
  return universityMajors.filter((um) => um.universityId === universityId)
}

export async function fetchMajors(params?: {
  keyword?: string
  category?: string
}): Promise<Major[]> {
  await delay(250)
  let list = [...majors]
  if (params?.keyword) {
    list = list.filter((m) => m.name.includes(params.keyword!))
  }
  if (params?.category && params.category !== '全部') {
    list = list.filter((m) => m.category === params.category)
  }
  return list
}

export async function fetchMajor(id: number): Promise<Major | undefined> {
  await delay(200)
  return getMajor(id)
}

export async function fetchMajorUniversities(majorId: number): Promise<UniversityMajor[]> {
  await delay(200)
  return universityMajors.filter((um) => um.majorId === majorId)
}

export function getUniversityMajorsSync(universityId: number): UniversityMajor[] {
  return universityMajors.filter((um) => um.universityId === universityId)
}

export function getMajorSync(majorId: number): Major | undefined {
  return getMajor(majorId)
}

// ---------------------------------------------------------------------------
// 我的志愿（localStorage 持久化）
// ---------------------------------------------------------------------------
const PLAN_STORAGE_KEY = 'gaokao_volunteer_plans'

function loadPlans(): VolunteerPlan[] {
  try {
    const raw = localStorage.getItem(PLAN_STORAGE_KEY)
    if (raw) return JSON.parse(raw)
  } catch {
    /* ignore */
  }
  const seedPlan: VolunteerPlan = {
    id: 1,
    name: '我的第一套志愿方案',
    province: '四川',
    year: 2024,
    score: 606,
    rank: 9200,
    items: [
      {
        id: 1,
        universityId: 10,
        universityName: '中山大学',
        majorName: '计算机科学与技术',
        riskLevel: 'RUSH',
        recommendationScore: 78,
        reason: '近三年平均最低位次约 8750 名，考生位次 9200 名，属于冲刺。',
        dataSource: DATA_SOURCE,
      },
      {
        id: 2,
        universityId: 13,
        universityName: '四川大学',
        majorName: '软件工程',
        riskLevel: 'STABLE',
        recommendationScore: 86,
        reason: '近三年平均最低位次约 10100 名，考生位次 9200 名，属于稳妥。',
        dataSource: DATA_SOURCE,
      },
      {
        id: 3,
        universityId: 16,
        universityName: '重庆大学',
        majorName: '电气工程及其自动化',
        riskLevel: 'SAFE',
        recommendationScore: 74,
        reason: '近三年平均最低位次约 14000 名，考生位次 9200 名，属于保底。',
        dataSource: DATA_SOURCE,
      },
    ],
  }
  return [seedPlan]
}

function savePlans(plans: VolunteerPlan[]) {
  try {
    localStorage.setItem(PLAN_STORAGE_KEY, JSON.stringify(plans))
  } catch {
    /* ignore */
  }
}

export async function fetchPlans(): Promise<VolunteerPlan[]> {
  await delay(250)
  return loadPlans()
}

export async function addPlanItem(
  planId: number,
  item: Omit<VolunteerItem, 'id'>,
): Promise<VolunteerPlan[]> {
  await delay(200)
  const plans = loadPlans()
  const plan = plans.find((p) => p.id === planId)
  if (plan) {
    const nextId = plan.items.length ? Math.max(...plan.items.map((i) => i.id)) + 1 : 1
    plan.items.push({ ...item, id: nextId })
  }
  savePlans(plans)
  return plans
}

export async function removePlanItem(planId: number, itemId: number): Promise<VolunteerPlan[]> {
  await delay(200)
  const plans = loadPlans()
  const plan = plans.find((p) => p.id === planId)
  if (plan) {
    plan.items = plan.items.filter((i) => i.id !== itemId)
  }
  savePlans(plans)
  return plans
}
