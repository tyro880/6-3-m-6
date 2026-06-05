export interface HsCandidate {
  hsCode: string
  hsDescription: string
  confidence: number
}

export interface HsClassificationResult {
  id: string
  goodsId: string
  requestDescription: string
  requestDescriptionEn?: string
  categoryHint?: string
  reviewStatus: 'PENDING' | 'APPROVED' | 'REJECTED'
  selectedHsCode?: string
  selectedConfidence?: number
  reviewedBy?: string
  reviewedAt?: string
  modelVersion: string
  candidates: string
  createdAt: string
}

export interface AccuracyStatistics {
  periodDays: number
  totalClassified: number
  totalReviewed: number
  approvedCount: number
  rejectedCount: number
  pendingCount: number
  accuracyRate: number
  topOneAccuracyRate: number
  threshold: number
  belowThreshold: boolean
}
