<template>
  <div class="blockchain-evidence">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>区块链存证记录</span>
          <el-button link type="primary" @click="fetchEvidences" :loading="loading">刷新</el-button>
        </div>
      </template>

      <el-empty v-if="!loading && evidences.length === 0" description="暂无存证记录" />

      <el-timeline v-else>
        <el-timeline-item
          v-for="evidence in evidences"
          :key="evidence.id"
          :timestamp="evidence.createdAt"
          :color="getEventColor(evidence.eventType)"
          placement="top"
        >
          <el-card shadow="hover" class="evidence-card">
            <div class="evidence-header">
              <el-tag :type="getStatusType(evidence.status)" size="small">
                {{ getStatusLabel(evidence.status) }}
              </el-tag>
              <span class="event-label">{{ getEventLabel(evidence.eventType) }}</span>
            </div>

            <el-descriptions :column="1" size="small" style="margin-top: 12px">
              <el-descriptions-item label="数据哈希">
                <el-text class="hash-text" truncated>{{ evidence.dataHash }}</el-text>
              </el-descriptions-item>
              <el-descriptions-item v-if="evidence.txHash" label="交易哈希">
                <el-text class="hash-text" truncated>{{ evidence.txHash }}</el-text>
              </el-descriptions-item>
              <el-descriptions-item v-if="evidence.blockNumber" label="区块号">
                {{ evidence.blockNumber }}
              </el-descriptions-item>
              <el-descriptions-item v-if="evidence.confirmedAt" label="确认时间">
                {{ evidence.confirmedAt }}
              </el-descriptions-item>
            </el-descriptions>

            <div class="evidence-actions" v-if="evidence.txHash">
              <el-button
                size="small"
                type="primary"
                link
                @click="handleVerify(evidence)"
                :loading="verifyingId === evidence.id"
              >
                验证存证
              </el-button>
              <el-button
                v-if="evidence.status === 'SUBMITTED' || evidence.status === 'FAILED'"
                size="small"
                type="warning"
                link
                @click="handleRecheck(evidence)"
                :loading="recheckingId === evidence.id"
              >
                回查状态
              </el-button>
            </div>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getEvidenceChain, verifyEvidence, recheckEvidenceStatus } from '@/api/blockchain'
import { EVENT_TYPE_MAP, EVIDENCE_STATUS_MAP } from '@/types/blockchain'
import type { BlockchainEvidence } from '@/types/blockchain'

const props = defineProps<{ declarationId: string }>()

const loading = ref(false)
const evidences = ref<BlockchainEvidence[]>([])
const verifyingId = ref<string | null>(null)
const recheckingId = ref<string | null>(null)

onMounted(() => fetchEvidences())

async function fetchEvidences() {
  loading.value = true
  try {
    const res = await getEvidenceChain(props.declarationId)
    evidences.value = res.data
  } catch (e) {
    ElMessage.error('加载存证记录失败')
  } finally {
    loading.value = false
  }
}

function getEventColor(eventType: string): string {
  return EVENT_TYPE_MAP[eventType]?.color || '#909399'
}

function getEventLabel(eventType: string): string {
  return EVENT_TYPE_MAP[eventType]?.label || eventType
}

function getStatusType(status: string): string {
  return (EVIDENCE_STATUS_MAP[status]?.type || 'info') as string
}

function getStatusLabel(status: string): string {
  return EVIDENCE_STATUS_MAP[status]?.label || status
}

async function handleVerify(evidence: BlockchainEvidence) {
  verifyingId.value = evidence.id
  try {
    const res = await verifyEvidence(evidence.id)
    if (res.data.verified) {
      ElMessage.success('存证验证通过，链上数据完整')
    } else {
      ElMessage.warning('存证验证未通过')
    }
  } catch (e) {
    ElMessage.error('验证失败')
  } finally {
    verifyingId.value = null
  }
}

async function handleRecheck(evidence: BlockchainEvidence) {
  recheckingId.value = evidence.id
  try {
    const res = await recheckEvidenceStatus(evidence.id)
    const updated = res.data
    const idx = evidences.value.findIndex(e => e.id === evidence.id)
    if (idx >= 0) {
      evidences.value[idx] = updated
    }
    if (updated.status === 'CONFIRMED') {
      ElMessage.success('状态回查完成：已确认上链')
    } else if (updated.status === 'FAILED') {
      ElMessage.warning('状态回查：交易失败，将自动重试')
    } else {
      ElMessage.info('状态回查完成：当前状态 ' + updated.status)
    }
  } catch (e) {
    ElMessage.error('状态回查失败')
  } finally {
    recheckingId.value = null
  }
}
</script>

<style scoped>
.evidence-card {
  max-width: 500px;
}
.evidence-header {
  display: flex;
  align-items: center;
  gap: 8px;
}
.event-label {
  font-weight: 600;
  font-size: 14px;
}
.hash-text {
  font-family: monospace;
  font-size: 12px;
}
.evidence-actions {
  margin-top: 8px;
}
</style>
