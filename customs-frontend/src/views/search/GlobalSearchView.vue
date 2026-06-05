<template>
  <div class="global-search">
    <el-card>
      <template #header>全局搜索</template>
      <el-row :gutter="16">
        <el-col :span="16">
          <el-input v-model="keyword" placeholder="搜索报关单号、品名、HS编码..." clearable size="large"
                    @keyup.enter="doSearch">
            <template #append>
              <el-button @click="doSearch"><el-icon><Search /></el-icon></el-button>
            </template>
          </el-input>
        </el-col>
        <el-col :span="4">
          <el-select v-model="statusFilter" placeholder="状态" clearable @change="doSearch">
            <el-option v-for="(v, k) in STATUS_MAP" :key="k" :label="v.label" :value="k" />
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-date-picker v-model="dateRange" type="daterange" start-placeholder="开始"
                          end-placeholder="结束" @change="doSearch" style="width:100%" />
        </el-col>
      </el-row>
    </el-card>

    <el-card style="margin-top:16px" v-loading="loading">
      <el-table :data="results" stripe @row-click="goDetail">
        <el-table-column prop="declarationNo" label="报关单号" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="consigneeName" label="收货人" />
        <el-table-column prop="totalValue" label="总金额" width="120" />
        <el-table-column prop="declareDate" label="申报日期" width="120" />
      </el-table>
      <el-pagination style="margin-top:16px" v-model:current-page="page"
                     :total="total" :page-size="20" @change="doSearch" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { searchDeclarations } from '@/api/declaration'
import { STATUS_MAP } from '@/types/declaration'
import type { Declaration, DeclarationStatus } from '@/types/declaration'

const router = useRouter()
const keyword = ref('')
const statusFilter = ref('')
const dateRange = ref<[string, string] | null>(null)
const results = ref<Declaration[]>([])
const loading = ref(false)
const page = ref(1)
const total = ref(0)

function getStatusLabel(s: DeclarationStatus) { return STATUS_MAP[s]?.label || s }
function getStatusType(s: DeclarationStatus) { return STATUS_MAP[s]?.type || 'info' }

async function doSearch() {
  loading.value = true
  try {
    const res = await searchDeclarations({
      keyword: keyword.value || undefined,
      status: statusFilter.value || undefined,
      dateFrom: dateRange.value?.[0],
      dateTo: dateRange.value?.[1],
      page: page.value - 1,
      size: 20
    })
    results.value = res.data.content
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function goDetail(row: Declaration) {
  router.push(`/declarations/${row.id}`)
}
</script>
