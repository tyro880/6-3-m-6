<template>
  <div class="rcep-management">
    <el-page-header @back="$router.back()" title="返回" content="RCEP规则管理" />

    <el-card style="margin-top: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>RCEP原产地规则</span>
          <div>
            <el-button type="primary" @click="showCreateDialog">新增规则</el-button>
            <el-button @click="showImportDialog">批量导入</el-button>
          </div>
        </div>
      </template>

      <el-table :data="rules" v-loading="loading" stripe>
        <el-table-column prop="hsCodePrefix" label="HS编码前缀" width="120" />
        <el-table-column prop="originCountry" label="原产国" width="100" />
        <el-table-column prop="destinationCountry" label="目的国" width="80" />
        <el-table-column label="优惠税率" width="100">
          <template #default="{ row }">{{ (row.preferentialRate * 100).toFixed(2) }}%</template>
        </el-table-column>
        <el-table-column label="MFN税率" width="100">
          <template #default="{ row }">{{ row.mfnRate ? (row.mfnRate * 100).toFixed(2) + '%' : '-' }}</template>
        </el-table-column>
        <el-table-column prop="ruleOfOrigin" label="原产地规则" show-overflow-tooltip />
        <el-table-column prop="effectiveDate" label="生效日期" width="120" />
        <el-table-column prop="expiryDate" label="到期日期" width="120">
          <template #default="{ row }">{{ row.expiryDate || '长期' }}</template>
        </el-table-column>
        <el-table-column prop="rcepAnnex" label="RCEP附件" width="100" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        style="margin-top: 16px; justify-content: flex-end"
        @current-change="fetchRules"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑规则' : '新增规则'" width="600px">
      <el-form :model="ruleForm" :rules="formRules" ref="ruleFormRef" label-width="120px">
        <el-form-item label="HS编码前缀" prop="hsCodePrefix">
          <el-input v-model="ruleForm.hsCodePrefix" placeholder="如: 8471, 85" />
        </el-form-item>
        <el-form-item label="原产国" prop="originCountry">
          <el-select v-model="ruleForm.originCountry" filterable>
            <el-option v-for="c in rcepCountries" :key="c.code" :label="c.name" :value="c.code" />
          </el-select>
        </el-form-item>
        <el-form-item label="优惠税率" prop="preferentialRate">
          <el-input-number v-model="ruleForm.preferentialRate" :min="0" :max="1" :step="0.01" :precision="4" />
        </el-form-item>
        <el-form-item label="MFN税率">
          <el-input-number v-model="ruleForm.mfnRate" :min="0" :max="1" :step="0.01" :precision="4" />
        </el-form-item>
        <el-form-item label="原产地规则">
          <el-input v-model="ruleForm.ruleOfOrigin" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="生效日期" prop="effectiveDate">
          <el-date-picker v-model="ruleForm.effectiveDate" type="date" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="到期日期">
          <el-date-picker v-model="ruleForm.expiryDate" type="date" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="RCEP附件号">
          <el-input v-model="ruleForm.rcepAnnex" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="importDialogVisible" title="批量导入RCEP规则" width="500px">
      <el-upload
        drag
        action=""
        :auto-upload="false"
        accept=".json"
        :on-change="handleFileChange"
      >
        <el-icon style="font-size: 40px; color: #909399"><i class="el-icon-upload" /></el-icon>
        <div>拖拽JSON文件到此处或点击上传</div>
      </el-upload>
      <template #footer>
        <el-button @click="importDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleImport" :loading="importing">导入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'
import { getRcepRules, createRcepRule, updateRcepRule, deleteRcepRule, importRcepRules } from '@/api/tax'
import type { RcepRule, RcepRuleForm } from '@/types/tax'

const loading = ref(false)
const rules = ref<RcepRule[]>([])
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)
const dialogVisible = ref(false)
const importDialogVisible = ref(false)
const editingId = ref<string | null>(null)
const submitting = ref(false)
const importing = ref(false)
const ruleFormRef = ref<FormInstance>()
const importData = ref<RcepRuleForm[]>([])

const ruleForm = reactive<RcepRuleForm>({
  hsCodePrefix: '',
  originCountry: '',
  destinationCountry: 'CN',
  preferentialRate: 0,
  mfnRate: undefined,
  ruleOfOrigin: '',
  effectiveDate: '',
  expiryDate: '',
  rcepAnnex: '',
  isActive: true
})

const formRules = {
  hsCodePrefix: [{ required: true, message: '请输入HS编码前缀', trigger: 'blur' }],
  originCountry: [{ required: true, message: '请选择原产国', trigger: 'change' }],
  preferentialRate: [{ required: true, message: '请输入优惠税率', trigger: 'blur' }],
  effectiveDate: [{ required: true, message: '请选择生效日期', trigger: 'change' }]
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

onMounted(() => fetchRules())

async function fetchRules() {
  loading.value = true
  try {
    const res = await getRcepRules(currentPage.value - 1, pageSize.value)
    rules.value = res.data.content
    total.value = res.data.total
  } catch (e: any) {
    ElMessage.error('加载规则失败')
  } finally {
    loading.value = false
  }
}

function showCreateDialog() {
  editingId.value = null
  Object.assign(ruleForm, { hsCodePrefix: '', originCountry: '', preferentialRate: 0, mfnRate: undefined, ruleOfOrigin: '', effectiveDate: '', expiryDate: '', rcepAnnex: '', isActive: true })
  dialogVisible.value = true
}

function handleEdit(row: RcepRule) {
  editingId.value = row.id
  Object.assign(ruleForm, row)
  dialogVisible.value = true
}

async function handleSubmit() {
  await ruleFormRef.value?.validate()
  submitting.value = true
  try {
    if (editingId.value) {
      await updateRcepRule(editingId.value, ruleForm)
      ElMessage.success('更新成功')
    } else {
      await createRcepRule(ruleForm)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchRules()
  } catch (e: any) {
    ElMessage.error(e.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row: RcepRule) {
  await ElMessageBox.confirm('确认删除该规则?', '提示', { type: 'warning' })
  try {
    await deleteRcepRule(row.id)
    ElMessage.success('删除成功')
    fetchRules()
  } catch (e: any) {
    ElMessage.error('删除失败')
  }
}

function showImportDialog() {
  importData.value = []
  importDialogVisible.value = true
}

function handleFileChange(file: any) {
  const reader = new FileReader()
  reader.onload = (e) => {
    try {
      importData.value = JSON.parse(e.target?.result as string)
    } catch {
      ElMessage.error('文件格式错误')
    }
  }
  reader.readAsText(file.raw)
}

async function handleImport() {
  if (!importData.value.length) {
    ElMessage.warning('请先选择文件')
    return
  }
  importing.value = true
  try {
    await importRcepRules(importData.value)
    ElMessage.success(`成功导入 ${importData.value.length} 条规则`)
    importDialogVisible.value = false
    fetchRules()
  } catch (e: any) {
    ElMessage.error('导入失败')
  } finally {
    importing.value = false
  }
}
</script>
