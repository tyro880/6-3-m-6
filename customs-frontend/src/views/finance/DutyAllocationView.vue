<template>
  <div class="duty-allocation">
    <el-card>
      <template #header>关税自动分摊</template>
      <el-form inline>
        <el-form-item label="报关单ID">
          <el-input v-model="declarationId" placeholder="输入报关单ID" style="width: 300px" />
        </el-form-item>
        <el-form-item label="分摊方式">
          <el-select v-model="allocationType">
            <el-option label="按重量" value="WEIGHT" />
            <el-option label="按货值" value="VALUE" />
            <el-option label="平均分摊" value="CUSTOM" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="doAllocate">执行分摊</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top:16px" v-if="record">
      <template #header>分摊结果</template>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="总关税">{{ record.totalDuty }}</el-descriptions-item>
        <el-descriptions-item label="总税费">{{ record.totalTax }}</el-descriptions-item>
        <el-descriptions-item label="分摊方式">{{ record.allocationType }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="record.allocations" style="margin-top:16px" border size="small">
        <el-table-column prop="goodsId" label="商品ID" />
        <el-table-column prop="allocationRatio" label="分摊比例" width="120" />
        <el-table-column prop="allocatedDuty" label="分摊关税" width="120" />
        <el-table-column prop="allocatedTax" label="分摊税费" width="120" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import api from '@/api/axios'
import { ElMessage } from 'element-plus'

const declarationId = ref('')
const allocationType = ref('VALUE')
const record = ref<any>(null)

async function doAllocate() {
  if (!declarationId.value) { ElMessage.warning('请输入报关单ID'); return }
  const res = await api.post('/finance/duty-allocation', null, {
    params: { declarationId: declarationId.value, type: allocationType.value }
  })
  record.value = (res as any).data
  ElMessage.success('分摊完成')
}
</script>
