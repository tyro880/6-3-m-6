<template>
  <div class="purchase-order-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>采购单管理</span>
          <el-button type="primary" @click="batchGenerate">批量生成报关单</el-button>
        </div>
      </template>
      <el-table :data="orders" v-loading="loading" stripe @selection-change="handleSelect">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="poNumber" label="采购单号" width="160" />
        <el-table-column prop="supplierName" label="供应商" />
        <el-table-column prop="supplierCountry" label="供应商国" width="80" />
        <el-table-column prop="totalValue" label="总金额" width="120" />
        <el-table-column prop="currency" label="币种" width="60" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'DECLARED' ? 'success' : 'info'" size="small">
              {{ row.status === 'DECLARED' ? '已生成' : '待处理' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button link type="primary" @click="generateSingle(row.id)"
                       :disabled="row.status === 'DECLARED'">
              生成报关单
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import api from '@/api/axios'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

const router = useRouter()
const orders = ref<any[]>([])
const loading = ref(false)
const selected = ref<any[]>([])

function handleSelect(rows: any[]) { selected.value = rows }

async function loadData() {
  loading.value = true
  try {
    const res = await api.get('/purchase-orders', { params: { page: 0, size: 50 } })
    orders.value = (res as any).data.content
  } finally {
    loading.value = false
  }
}

async function generateSingle(id: string) {
  const res = await api.post(`/purchase-orders/${id}/generate-declaration`)
  ElMessage.success('报关单已生成')
  router.push(`/declarations/${(res as any).data.id}`)
}

async function batchGenerate() {
  if (!selected.value.length) { ElMessage.warning('请选择采购单'); return }
  const ids = selected.value.map((o: any) => o.id)
  await api.post('/purchase-orders/batch-generate', ids)
  ElMessage.success(`已生成 ${ids.length} 份报关单`)
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
