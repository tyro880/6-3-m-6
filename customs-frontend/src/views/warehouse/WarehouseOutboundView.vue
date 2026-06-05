<template>
  <div class="warehouse-outbound">
    <el-card>
      <template #header>仓储出库管理</template>
      <el-table :data="orders" v-loading="loading" stripe>
        <el-table-column prop="outboundNo" label="出库单号" width="160" />
        <el-table-column prop="warehouseCode" label="仓库" width="100" />
        <el-table-column prop="totalWeight" label="总重量(KG)" width="120" />
        <el-table-column prop="totalPackages" label="件数" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button link type="primary" @click="showLinkDialog(row)">
              关联报关单
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="关联报关单并填充商品">
      <el-form>
        <el-form-item label="报关单ID">
          <el-input v-model="targetDeclarationId" placeholder="输入报关单ID" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="doPopulate">填充商品清单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import api from '@/api/axios'
import { ElMessage } from 'element-plus'

const orders = ref<any[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const targetDeclarationId = ref('')
const currentOutbound = ref<any>(null)

async function loadData() {
  loading.value = true
  try {
    const res = await api.get('/warehouse/outbound')
    orders.value = Array.isArray((res as any).data) ? (res as any).data : []
  } finally {
    loading.value = false
  }
}

function showLinkDialog(row: any) {
  currentOutbound.value = row
  dialogVisible.value = true
}

async function doPopulate() {
  if (!targetDeclarationId.value) { ElMessage.warning('请输入报关单ID'); return }
  await api.post(`/warehouse/outbound/${currentOutbound.value.id}/populate-goods/${targetDeclarationId.value}`)
  ElMessage.success('商品清单已填充')
  dialogVisible.value = false
  loadData()
}

onMounted(loadData)
</script>
