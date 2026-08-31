import request from './request'
import type { VolunteerPlan, VolunteerItem, RiskLevel } from '@/types'

export interface PlanPayload {
  name: string
  province?: string
  year?: number
  subjectType?: string
  candidateScore?: number
  candidateRank?: number
}

export interface ItemPayload {
  universityId: number
  majorId?: number | null
  riskLevel: RiskLevel
  recommendationScore?: number | null
  reason?: string | null
  remark?: string | null
}

export function createPlan(payload: PlanPayload): Promise<VolunteerPlan> {
  return request.post('/api/volunteer-plans', payload)
}

export function listPlans(): Promise<VolunteerPlan[]> {
  return request.get('/api/volunteer-plans')
}

export function getPlan(id: number): Promise<VolunteerPlan> {
  return request.get(`/api/volunteer-plans/${id}`)
}

export function updatePlan(id: number, payload: PlanPayload): Promise<VolunteerPlan> {
  return request.put(`/api/volunteer-plans/${id}`, payload)
}

export function deletePlan(id: number): Promise<void> {
  return request.delete(`/api/volunteer-plans/${id}`)
}

export function addItem(planId: number, payload: ItemPayload): Promise<VolunteerItem> {
  return request.post(`/api/volunteer-plans/${planId}/items`, payload)
}

export function updateItem(
  planId: number,
  itemId: number,
  payload: Partial<ItemPayload> & { sortOrder?: number },
): Promise<VolunteerItem> {
  return request.put(`/api/volunteer-plans/${planId}/items/${itemId}`, payload)
}

export function removeItem(planId: number, itemId: number): Promise<void> {
  return request.delete(`/api/volunteer-plans/${planId}/items/${itemId}`)
}
