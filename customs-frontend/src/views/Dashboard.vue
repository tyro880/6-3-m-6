<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6" v-for="stat in stats" :key="stat.label">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-card style="margin-top: 20px">
      <template #header>报关单状态分布</template>
      <el-row :gutter="10">
        <el-col :span="3" v-for="(count, status) in statusAgg" :key="status">
          <el-statistic :title="getStatusLabel(status as string)" :value="count" />
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getStatusAggregations } from '@/api/declaration'
import { STATUS_MAP } from '@/types/declaration'
import type { DeclarationStatus } from '@/types/declaration'

const stats = ref([
  { label: '报关单总数', value: 0 },
  { label: '待申报', value: 0 },
  { label: '已放行', value: 0 },
  { label: '异常单', value: 0 }
])

const statusAgg = ref<Record<string, number>>({})

function getStatusLabel(status: string): string {
  return STATUS_MAP[status as DeclarationStatus]?.label || status
}

onMounted(async () => {
  try {
    const res = await getStatusAggregations()
    statusAgg.value = res.data
    const total = Object.values(res.data).reduce((a, b) => a + b, 0)
    stats.value[0].value = total
    stats.value[1].value = res.data['DRAFT'] || 0
    stats.value[2].value = res.data['RELEASED'] || 0
    stats.value[3].value = (res.data['REJECTED'] || 0) + (res.data['HELD'] || 0)
  } catch { /* empty */ }
})
</script>

<style scoped>
.stat-item { text-align: center; }
.stat-value { font-size: 28px; font-weight: bold; color: #409eff; }
.stat-label { color: #909399; margin-top: 8px; }
</style>
