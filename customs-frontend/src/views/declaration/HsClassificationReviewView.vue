<template>
  <div class="hs-classification-review">
    <el-page-header @back="$router.back()" title="返回" content="HS编码智能归类审核" />

    <!-- Accuracy Statistics Panel -->
    <el-row :gutter="16" style="margin-top: 20px">
      <el-col :span="6">
        <el-statistic title="准确率" :value="(accuracyStats?.accuracyRate ?? 0) * 100" suffix="%" :precision="1">
          <template #prefix>
            <el-icon v-if="accuracyStats?.belowThreshold" style="color: #f56c6c"><WarningFilled /></el-icon>
          </template>
        </el-statistic>
      </el-col>
      <el-col :span="6">
        <el-statistic title="Top-1命中率" :value="(accuracyStats?.topOneAccuracyRate ?? 0) * 100" suffix="%" :precision="1" />
      </el-col>
      <el-col :span="4">
        <el-statistic title="已审核" :value="accuracyStats?.totalReviewed ?? 0" />
      </el-col>
      <el-col :span="4">
        <el-statistic title="通过" :value="accuracyStats?.approvedCount ?? 0" />
      </el-col>
      <el-col :span="4">
        <el-statistic title="驳回" :value="accuracyStats?.rejectedCount ?? 0" />
      </el-col>
    </el-row>
    <el-alert
      v-if="accuracyStats?.belowThreshold"
      type="error"
      title="准确率预警"
      :description="`当前归类准确率 ${((accuracyStats?.accuracyRate ?? 0) * 100).toFixed(1)}% 低于阈值 ${((accuracyStats?.threshold ?? 0.85) * 100).toFixed(0)}%，建议检查模型或训练数据质量。`"
      show-icon
      style="margin-top: 12px"
      :closable="false"
    />

    <el-card style="margin-top: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>待审核列表</span>
          <el-button type="primary" link @click="fetchPending" :loading="loading">刷新</el-button>
        </div>
      </template>

      <el-table :data="results" v-loading="loading" stripe>
        <el-table-column prop="requestDescription" label="商品描述" show-overflow-tooltip min-width="200" />
        <el-table-column prop="requestDescriptionEn" label="英文描述" show-overflow-tooltip width="180" />
        <el-table-column prop="modelVersion" label="模型版本" width="150" />
        <el-table-column prop="createdAt" label="分类时间" width="160" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openReviewDialog(row)">审核</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        style="margin-top: 16px; justify-content: flex-end"
        @current-change="fetchPending"
      />
    </el-card>

    <el-dialog v-model="reviewDialogVisible" title="审核HS编码分类" width="700px">
      <div v-if="currentReview">
        <el-descriptions :column="1" border style="margin-bottom: 20px">
          <el-descriptions-item label="商品描述">{{ currentReview.requestDescription }}</el-descriptions-item>
          <el-descriptions-item v-if="currentReview.requestDescriptionEn" label="英文描述">
            {{ currentReview.requestDescriptionEn }}
          </el-descriptions-item>
        </el-descriptions>

        <h4 style="margin-bottom: 12px">AI推荐候选编码</h4>
        <el-table :data="parsedCandidates" @row-click="selectCandidate" highlight-current-row>
          <el-table-column label="选择" width="60">
            <template #default="{ row }">
              <el-radio v-model="selectedHsCode" :value="row.hsCode">&nbsp;</el-radio>
            </template>
          </el-table-column>
          <el-table-column prop="hsCode" label="HS编码" width="130" />
          <el-table-column prop="hsDescription" label="描述" show-overflow-tooltip />
          <el-table-column label="置信度" width="200">
            <template #default="{ row }">
              <el-progress
                :percentage="Math.round(row.confidence * 100)"
                :color="getConfidenceColor(row.confidence)"
                :stroke-width="16"
                :text-inside="true"
              />
            </template>
          </el-table-column>
        </el-table>

        <el-form style="margin-top: 16px">
          <el-form-item label="手动输入HS编码（可选）">
            <el-input v-model="manualHsCode" placeholder="如AI推荐不合适可手动输入" clearable />
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="handleReject" :loading="submitting">驳回</el-button>
        <el-button type="primary" @click="handleApprove" :loading="submitting">通过</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPendingClassifications, reviewClassification, getAccuracyStatistics } from '@/api/classification'
import type { HsClassificationResult, HsCandidate, AccuracyStatistics } from '@/types/classification'

const loading = ref(false)
const results = ref<HsClassificationResult[]>([])
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)
const reviewDialogVisible = ref(false)
const currentReview = ref<HsClassificationResult | null>(null)
const selectedHsCode = ref('')
const manualHsCode = ref('')
const submitting = ref(false)
const accuracyStats = ref<AccuracyStatistics | null>(null)

const parsedCandidates = computed<HsCandidate[]>(() => {
  if (!currentReview.value) return []
  try {
    return JSON.parse(currentReview.value.candidates)
  } catch {
    return []
  }
})

onMounted(() => {
  fetchPending()
  fetchAccuracy()
})

async function fetchAccuracy() {
  try {
    const res = await getAccuracyStatistics(7)
    accuracyStats.value = res.data
  } catch {}
}

async function fetchPending() {
  loading.value = true
  try {
    const res = await getPendingClassifications(currentPage.value - 1, pageSize.value)
    results.value = res.data.content
    total.value = res.data.total
  } catch {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

function openReviewDialog(row: HsClassificationResult) {
  currentReview.value = row
  selectedHsCode.value = ''
  manualHsCode.value = ''
  reviewDialogVisible.value = true
}

function selectCandidate(row: HsCandidate) {
  selectedHsCode.value = row.hsCode
}

function getConfidenceColor(confidence: number): string {
  if (confidence >= 0.85) return '#67c23a'
  if (confidence >= 0.6) return '#e6a23c'
  return '#f56c6c'
}

async function handleApprove() {
  const hsCode = manualHsCode.value || selectedHsCode.value
  if (!hsCode) {
    ElMessage.warning('请选择或输入HS编码')
    return
  }
  submitting.value = true
  try {
    await reviewClassification(currentReview.value!.id, 'APPROVE', hsCode)
    ElMessage.success('审核通过，HS编码已更新')
    reviewDialogVisible.value = false
    fetchPending()
  } catch (e: any) {
    ElMessage.error(e.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

async function handleReject() {
  await ElMessageBox.confirm('确认驳回该分类结果？', '提示', { type: 'warning' })
  submitting.value = true
  try {
    await reviewClassification(currentReview.value!.id, 'REJECT')
    ElMessage.success('已驳回')
    reviewDialogVisible.value = false
    fetchPending()
  } catch (e: any) {
    ElMessage.error(e.message || '操作失败')
  } finally {
    submitting.value = false
  }
}
</script>
