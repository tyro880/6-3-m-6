<template>
  <div class="audit-log">
    <el-card>
      <template #header>审计日志</template>
      <el-form inline style="margin-bottom:16px">
        <el-form-item label="实体类型">
          <el-select v-model="entityType" clearable placeholder="全部">
            <el-option label="报关单" value="Declaration" />
            <el-option label="采购单" value="PurchaseOrder" />
            <el-option label="出库单" value="OutboundOrder" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker v-model="dateRange" type="daterange" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="logs" v-loading="loading" stripe>
        <el-table-column prop="timestamp" label="时间" width="180" />
        <el-table-column prop="entityType" label="实体类型" width="120" />
        <el-table-column prop="entityId" label="实体ID" width="280" />
        <el-table-column prop="action" label="操作" width="120">
          <template #default="{ row }">
            <el-tag :type="actionType(row.action)" size="small">{{ row.action }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="userName" label="操作人" width="100" />
        <el-table-column prop="changeSet" label="变更内容">
          <template #default="{ row }">
            <span>{{ JSON.stringify(row.changeSet || {}).slice(0, 80) }}</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import api from '@/api/axios'

const logs = ref<any[]>([])
const loading = ref(false)
const entityType = ref('')
const dateRange = ref<any>(null)

function actionType(action: string) {
  const map: Record<string, string> = { CREATE: 'success', UPDATE: '', DELETE: 'danger', STATE_CHANGE: 'warning' }
  return map[action] || 'info'
}

async function loadData() {
  loading.value = true
  try {
    const res = await api.get('/audit-logs', { params: { page: 0, size: 50 } })
    logs.value = Array.isArray((res as any).data) ? (res as any).data : (res as any).data?.content || []
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>
