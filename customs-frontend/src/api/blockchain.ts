import api from './axios'
import type { BlockchainEvidence } from '@/types/blockchain'

export function getEvidenceChain(declarationId: string) {
  return api.get<any, { data: BlockchainEvidence[] }>(`/blockchain/evidence/${declarationId}`)
}

export function verifyEvidence(evidenceId: string) {
  return api.post<any, { data: { evidenceId: string; verified: boolean } }>(`/blockchain/verify/${evidenceId}`)
}

export function recheckEvidenceStatus(evidenceId: string) {
  return api.post<any, { data: BlockchainEvidence }>(`/blockchain/recheck/${evidenceId}`)
}

export function triggerRetryAll() {
  return api.post('/blockchain/retry-all')
}

export interface BlockchainEvidenceStats {
  totalCount: number
  pendingCount: number
  submittedCount: number
  confirmedCount: number
  failedCount: number
  exhaustedCount: number
  maxRetry: number
}

export function getBlockchainStats() {
  return api.get<any, { data: BlockchainEvidenceStats }>('/blockchain/stats')
}
