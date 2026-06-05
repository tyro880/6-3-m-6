import api from './axios'
import type { Declaration, DeclarationForm, PageResult } from '@/types/declaration'

export function getDeclarations(page = 0, size = 20) {
  return api.get<any, { data: PageResult<Declaration> }>('/declarations', { params: { page, size } })
}

export function getDeclaration(id: string) {
  return api.get<any, { data: Declaration }>(`/declarations/${id}`)
}

export function createDeclaration(data: DeclarationForm) {
  return api.post<any, { data: Declaration }>('/declarations', data)
}

export function updateDeclaration(id: string, data: DeclarationForm) {
  return api.put<any, { data: Declaration }>(`/declarations/${id}`, data)
}

export function deleteDeclaration(id: string) {
  return api.delete(`/declarations/${id}`)
}

export function submitDeclaration(id: string) {
  return api.post(`/declarations/${id}/submit`)
}

export function sendDeclarationEvent(id: string, event: string) {
  return api.post(`/declarations/${id}/event`, { event })
}

export function searchDeclarations(params: {
  keyword?: string
  status?: string
  dateFrom?: string
  dateTo?: string
  page?: number
  size?: number
}) {
  return api.post<any, { data: PageResult<Declaration> }>('/search/declarations', null, { params })
}

export function getStatusAggregations() {
  return api.get<any, { data: Record<string, number> }>('/search/declarations/aggregations')
}
