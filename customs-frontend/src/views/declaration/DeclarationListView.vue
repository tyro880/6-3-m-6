<template>
  <div class="declaration-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>报关单管理</span>
          <el-button type="primary" @click="$router.push('/declarations/create')">
            <el-icon><Plus /></el-icon> 新建报关单
          </el-button>
        </div>
      </template>

      <el-table :data="declarations" v-loading="loading" stripe>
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
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="$router.push(`/declarations/${row.id}`)">
              查看
            </el-button>
            <el-button link type="primary" v-if="row.status === 'DRAFT'" @click="handleSubmit(row.id)">
              申报
            </el-button>
            <el-button link type="danger" v-if="row.status === 'DRAFT'" @click="handleDelete(row.id)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        style="margin-top: 16px"
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @change="loadData"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getDeclarations, submitDeclaration, deleteDeclaration } from '@/api/declaration'
import { STATUS_MAP } from '@/types/declaration'
import type { Declaration, DeclarationStatus } from '@/types/declaration'
import { ElMessage, ElMessageBox } from 'element-plus'

const declarations = ref<Declaration[]>([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

function getStatusLabel(status: DeclarationStatus) { return STATUS_MAP[status]?.label || status }
function getStatusType(status: DeclarationStatus) { return STATUS_MAP[status]?.type || 'info' }

async function loadData() {
  loading.value = true
  try {
    const res = await getDeclarations(currentPage.value - 1, pageSize.value)
    declarations.value = res.data.content
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

async function handleSubmit(id: string) {
  await ElMessageBox.confirm('确认提交报关单至海关？', '确认')
  await submitDeclaration(id)
  ElMessage.success('提交成功')
  loadData()
}

async function handleDelete(id: string) {
  await ElMessageBox.confirm('确认删除该报关单？', '确认')
  await deleteDeclaration(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
