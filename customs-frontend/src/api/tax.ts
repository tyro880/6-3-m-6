import api from './axios'
import type { TaxCalculationResult, RcepRule, RcepRuleForm, RcepEligibility } from '@/types/tax'
import type { PageResult } from '@/types/declaration'

export function calculateTax(goodsId: string) {
  return api.post<any, { data: TaxCalculationResult }>('/tax/calculate', { goodsId })
}

export function calculateTaxForDeclaration(declarationId: string) {
  return api.post<any, { data: TaxCalculationResult[] }>('/tax/calculate', { declarationId })
}

export function getTaxCalculation(goodsId: string) {
  return api.get<any, { data: TaxCalculationResult }>(`/tax/calculation/${goodsId}`)
}

export function checkRcepEligibility(hsCode: string, originCountry: string) {
  return api.get<any, { data: RcepEligibility }>('/tax/rcep/check', {
    params: { hsCode, originCountry }
  })
}

export function getRcepRules(page: number = 0, size: number = 20) {
  return api.get<any, { data: PageResult<RcepRule> }>('/rcep-rules', {
    params: { page, size }
  })
}

export function createRcepRule(data: RcepRuleForm) {
  return api.post<any, { data: RcepRule }>('/rcep-rules', data)
}

export function updateRcepRule(id: string, data: RcepRuleForm) {
  return api.put<any, { data: RcepRule }>(`/rcep-rules/${id}`, data)
}

export function deleteRcepRule(id: string) {
  return api.delete(`/rcep-rules/${id}`)
}

export function importRcepRules(rules: RcepRuleForm[]) {
  return api.post<any, { data: RcepRule[] }>('/rcep-rules/import', rules)
}
