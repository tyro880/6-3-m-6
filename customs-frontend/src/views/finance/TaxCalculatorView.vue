<template>
  <div class="tax-calculator">
    <el-page-header @back="$router.back()" title="返回" content="税率智能计算" />

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="10">
        <el-card header="计算参数">
          <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
            <el-form-item label="HS编码" prop="hsCode">
              <el-input v-model="form.hsCode" placeholder="请输入HS编码" />
            </el-form-item>
            <el-form-item label="原产国" prop="originCountry">
              <el-select v-model="form.originCountry" placeholder="选择原产国" filterable>
                <el-option v-for="c in rcepCountries" :key="c.code" :label="c.name" :value="c.code" />
              </el-select>
            </el-form-item>
            <el-form-item label="货值" prop="goodsValue">
              <el-input-number v-model="form.goodsValue" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
            <el-form-item label="币种" prop="currency">
              <el-select v-model="form.currency" placeholder="选择币种">
                <el-option label="USD" value="USD" />
                <el-option label="EUR" value="EUR" />
                <el-option label="JPY" value="JPY" />
                <el-option label="KRW" value="KRW" />
                <el-option label="AUD" value="AUD" />
                <el-option label="CNY" value="CNY" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleCalculate" :loading="calculating">
                计算税费
              </el-button>
              <el-button @click="handleCheckRcep" :loading="checkingRcep">
                检查RCEP资格
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <el-col :span="14">
        <el-card v-if="rcepResult" header="RCEP资格判定">
          <el-result
            :icon="rcepResult.eligible ? 'success' : 'warning'"
            :title="rcepResult.eligible ? 'RCEP优惠税率适用' : 'RCEP优惠税率不适用'"
          >
            <template #sub-title>
              <div v-if="rcepResult.eligible">
                <p>优惠税率: {{ (rcepResult.preferentialRate * 100).toFixed(2) }}%</p>
                <p v-if="rcepResult.ruleOfOrigin">原产地规则: {{ rcepResult.ruleOfOrigin }}</p>
              </div>
              <div v-else>
                <p>当前HS编码和原产国组合不满足RCEP优惠条件</p>
              </div>
            </template>
          </el-result>
        </el-card>

        <el-card v-if="calcResult" header="计算结果" style="margin-top: 20px">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="HS编码">{{ calcResult.hsCode }}</el-descriptions-item>
            <el-descriptions-item label="原产国">{{ calcResult.originCountry }}</el-descriptions-item>
            <el-descriptions-item label="货值">{{ calcResult.goodsValue }} {{ calcResult.goodsCurrency }}</el-descriptions-item>
            <el-descriptions-item label="汇率">{{ calcResult.exchangeRate }}</el-descriptions-item>
            <el-descriptions-item label="CNY货值">¥{{ calcResult.goodsValueCny.toFixed(2) }}</el-descriptions-item>
            <el-descriptions-item label="RCEP适用">
              <el-tag :type="calcResult.rcepApplicable ? 'success' : 'info'">
                {{ calcResult.rcepApplicable ? '是' : '否' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="MFN税率">{{ ((calcResult.mfnDutyRate || 0) * 100).toFixed(2) }}%</el-descriptions-item>
            <el-descriptions-item label="适用关税率">
              <span :style="{ color: calcResult.rcepApplicable ? '#67c23a' : '' }">
                {{ (calcResult.appliedDutyRate * 100).toFixed(2) }}%
              </span>
            </el-descriptions-item>
            <el-descriptions-item label="关税">¥{{ calcResult.dutyAmount.toFixed(2) }}</el-descriptions-item>
            <el-descriptions-item label="增值税率">{{ (calcResult.vatRate * 100).toFixed(2) }}%</el-descriptions-item>
            <el-descriptions-item label="增值税">¥{{ calcResult.vatAmount.toFixed(2) }}</el-descriptions-item>
            <el-descriptions-item label="消费税">¥{{ calcResult.consumptionTaxAmount.toFixed(2) }}</el-descriptions-item>
          </el-descriptions>
          <div style="margin-top: 16px; text-align: right; font-size: 18px; font-weight: bold">
            总税费: <span style="color: #e6a23c">¥{{ calcResult.totalTax.toFixed(2) }}</span>
          </div>
          <div v-if="calcResult.rcepApplicable && calcResult.mfnDutyRate" style="margin-top: 8px; text-align: right; color: #67c23a">
            RCEP优惠节省: ¥{{ ((calcResult.mfnDutyRate - calcResult.appliedDutyRate) * calcResult.goodsValueCny).toFixed(2) }}
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage, type FormInstance } from 'element-plus'
import { checkRcepEligibility } from '@/api/tax'
import type { TaxCalculationResult, RcepEligibility } from '@/types/tax'
import api from '@/api/axios'

const formRef = ref<FormInstance>()
const calculating = ref(false)
const checkingRcep = ref(false)
const calcResult = ref<TaxCalculationResult | null>(null)
const rcepResult = ref<RcepEligibility | null>(null)

const form = reactive({
  hsCode: '',
  originCountry: '',
  goodsValue: 0,
  currency: 'USD'
})

const rules = {
  hsCode: [{ required: true, message: '请输入HS编码', trigger: 'blur' }],
  originCountry: [{ required: true, message: '请选择原产国', trigger: 'change' }],
  goodsValue: [{ required: true, message: '请输入货值', trigger: 'blur' }]
}

const rcepCountries = [
  { code: 'AU', name: '澳大利亚' },
  { code: 'BN', name: '文莱' },
  { code: 'KH', name: '柬埔寨' },
  { code: 'ID', name: '印度尼西亚' },
  { code: 'JP', name: '日本' },
  { code: 'KR', name: '韩国' },
  { code: 'LA', name: '老挝' },
  { code: 'MY', name: '马来西亚' },
  { code: 'MM', name: '缅甸' },
  { code: 'NZ', name: '新西兰' },
  { code: 'PH', name: '菲律宾' },
  { code: 'SG', name: '新加坡' },
  { code: 'TH', name: '泰国' },
  { code: 'VN', name: '越南' }
]

async function handleCalculate() {
  await formRef.value?.validate()
  calculating.value = true
  try {
    const res = await api.post<any, { data: TaxCalculationResult }>('/tax/calculate-preview', {
      hsCode: form.hsCode,
      originCountry: form.originCountry,
      goodsValue: form.goodsValue,
      currency: form.currency
    })
    calcResult.value = res.data
    ElMessage.success('计算完成')
  } catch (e: any) {
    ElMessage.error(e.message || '计算失败')
  } finally {
    calculating.value = false
  }
}

async function handleCheckRcep() {
  if (!form.hsCode || !form.originCountry) {
    ElMessage.warning('请先输入HS编码和原产国')
    return
  }
  checkingRcep.value = true
  try {
    const res = await checkRcepEligibility(form.hsCode, form.originCountry)
    rcepResult.value = res.data
  } catch (e: any) {
    ElMessage.error(e.message || '查询失败')
  } finally {
    checkingRcep.value = false
  }
}
</script>
