<template>
  <div class="declaration-detail">
    <el-page-header @back="$router.back()" :content="declaration?.declarationNo || '报关单详情'" />

    <el-steps :active="statusStep" style="margin: 24px 0" finish-status="success">
      <el-step title="草稿" />
      <el-step title="已申报" />
      <el-step title="已接单" />
      <el-step title="查验/放行" />
      <el-step title="完结" />
    </el-steps>

    <el-collapse v-model="activeNames" v-loading="loading">
      <!-- Section 1: Declaration Header -->
      <el-collapse-item title="报关单表头" name="header">
        <el-form :model="declaration" label-width="120px" :disabled="!isEditable">
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="海关编码">
                <el-input v-model="declaration.customsCode" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="口岸代码">
                <el-input v-model="declaration.portCode" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="进出口标志">
                <el-select v-model="declaration.ieFlag">
                  <el-option label="进口 (I)" value="I" />
                  <el-option label="出口 (E)" value="E" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="贸易方式">
                <el-input v-model="declaration.tradeMode" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="运输方式">
                <el-input v-model="declaration.transportMode" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="申报日期">
                <el-date-picker v-model="declaration.declareDate" type="date" style="width:100%" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="收货人">
                <el-input v-model="declaration.consigneeName" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="收货人编码">
                <el-input v-model="declaration.consigneeCode" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="申报单位">
                <el-input v-model="declaration.agentName" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="总金额">
                <el-input-number v-model="declaration.totalValue" :precision="4" style="width:100%" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="币种">
                <el-input v-model="declaration.currency" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="毛重(KG)">
                <el-input-number v-model="declaration.totalWeightGross" :precision="4" style="width:100%" />
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </el-collapse-item>

      <!-- Section 2: Goods List -->
      <el-collapse-item title="商品清单" name="goods">
        <el-table :data="declaration.goodsList" border size="small">
          <el-table-column type="expand">
            <template #default="{ row }">
              <div style="padding: 12px 20px">
                <el-row :gutter="12">
                  <el-col :span="6">毛重: {{ row.weightGross }} KG</el-col>
                  <el-col :span="6">净重: {{ row.weightNet }} KG</el-col>
                  <el-col :span="6">税率: {{ row.dutyRate }}</el-col>
                  <el-col :span="6">税额: {{ row.dutyAmount }}</el-col>
                </el-row>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="goodsNo" label="序号" width="60" />
          <el-table-column prop="sku" label="SKU" width="100" />
          <el-table-column prop="itemName" label="品名" min-width="150" />
          <el-table-column prop="hsCode" label="HS编码" width="120" />
          <el-table-column prop="quantity" label="数量" width="80" />
          <el-table-column prop="unit" label="单位" width="60" />
          <el-table-column prop="unitPrice" label="单价" width="100" />
          <el-table-column prop="totalPrice" label="总价" width="100" />
          <el-table-column prop="originCountry" label="原产国" width="80" />
        </el-table>
      </el-collapse-item>

      <!-- Section 3: Documents -->
      <el-collapse-item title="随附单证" name="documents">
        <el-upload action="/api/v1/declarations/upload" :disabled="!isEditable" drag>
          <el-icon><Upload /></el-icon>
          <div>将文件拖到此处，或点击上传</div>
        </el-upload>
      </el-collapse-item>

      <!-- Section 4: Duty Allocation -->
      <el-collapse-item title="关税分摊" name="duty">
        <el-descriptions :column="3" border>
          <el-descriptions-item label="总关税">{{ declaration.totalDuty || 0 }}</el-descriptions-item>
          <el-descriptions-item label="总税费">{{ declaration.totalTax || 0 }}</el-descriptions-item>
          <el-descriptions-item label="件数">{{ declaration.totalPackages || 0 }}</el-descriptions-item>
        </el-descriptions>
      </el-collapse-item>
    </el-collapse>

    <div class="actions" v-if="isEditable">
      <el-button @click="handleSave">保存草稿</el-button>
      <el-button type="primary" @click="handleSubmit">提交申报</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getDeclaration, updateDeclaration, submitDeclaration } from '@/api/declaration'
import type { Declaration } from '@/types/declaration'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const declaration = ref<Declaration>({} as Declaration)
const activeNames = ref(['header', 'goods', 'documents', 'duty'])

const isEditable = computed(() => declaration.value.status === 'DRAFT')

const statusStep = computed(() => {
  const map: Record<string, number> = {
    DRAFT: 0, SUBMITTED: 1, ACCEPTED: 2, INSPECTING: 3,
    RELEASED: 3, COMPLETED: 4, REJECTED: 1, HELD: 3
  }
  return map[declaration.value.status] || 0
})

async function loadData() {
  loading.value = true
  try {
    const res = await getDeclaration(route.params.id as string)
    declaration.value = res.data
  } finally {
    loading.value = false
  }
}

async function handleSave() {
  await updateDeclaration(declaration.value.id, declaration.value)
  ElMessage.success('保存成功')
}

async function handleSubmit() {
  await submitDeclaration(declaration.value.id)
  ElMessage.success('提交成功')
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.declaration-detail { padding: 0 20px; }
.actions { margin-top: 24px; text-align: center; }
</style>
