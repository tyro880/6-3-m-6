import api from './axios'
import type { HsClassificationResult, AccuracyStatistics } from '@/types/classification'
import type { PageResult } from '@/types/declaration'

export function classifyGoods(goodsId: string, description?: string, descriptionEn?: string, categoryHint?: string) {
  return api.post<any, { data: HsClassificationResult }>('/hs-classification/classify', {
    goodsId,
    description,
    descriptionEn,
    categoryHint
  })
}

export function getPendingClassifications(page: number = 0, size: number = 20) {
  return api.get<any, { data: PageResult<HsClassificationResult> }>('/hs-classification/pending', {
    params: { page, size }
  })
}

export function getClassificationResult(id: string) {
  return api.get<any, { data: HsClassificationResult }>(`/hs-classification/${id}`)
}

export function reviewClassification(id: string, action: 'APPROVE' | 'REJECT', selectedHsCode?: string) {
  return api.post<any, { data: HsClassificationResult }>(`/hs-classification/${id}/review`, {
    action,
    selectedHsCode
  })
}

export function getAccuracyStatistics(days: number = 7) {
  return api.get<any, { data: AccuracyStatistics }>('/hs-classification/accuracy', {
    params: { days }
  })
}
