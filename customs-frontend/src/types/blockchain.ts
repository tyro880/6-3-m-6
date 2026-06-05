export interface BlockchainEvidence {
  id: string
  declarationId: string
  eventType: 'SUBMIT' | 'ACCEPT' | 'RELEASE' | 'COMPLETE'
  dataHash: string
  txHash?: string
  blockNumber?: number
  chainTimestamp?: string
  contractAddress?: string
  status: 'PENDING' | 'SUBMITTED' | 'CONFIRMED' | 'FAILED'
  retryCount: number
  createdAt: string
  confirmedAt?: string
}

export const EVENT_TYPE_MAP: Record<string, { label: string; color: string }> = {
  SUBMIT: { label: '申报提交', color: '#409eff' },
  ACCEPT: { label: '海关接受', color: '#e6a23c' },
  RELEASE: { label: '放行', color: '#67c23a' },
  COMPLETE: { label: '结关', color: '#909399' }
}

export const EVIDENCE_STATUS_MAP: Record<string, { label: string; type: string }> = {
  PENDING: { label: '待上链', type: 'info' },
  SUBMITTED: { label: '已提交', type: 'warning' },
  CONFIRMED: { label: '已确认', type: 'success' },
  FAILED: { label: '失败', type: 'danger' }
}
