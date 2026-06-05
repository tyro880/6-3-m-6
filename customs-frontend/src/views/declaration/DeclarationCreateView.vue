<template>
  <div class="declaration-create">
    <el-page-header @back="$router.back()" content="新建报关单" />

    <el-form :model="form" :rules="rules" ref="formRef" label-width="120px" style="margin-top:24px">
      <el-card>
        <template #header>表头信息</template>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="收货人" prop="consigneeName">
              <el-input v-model="form.consigneeName" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="收货人编码">
              <el-input v-model="form.consigneeCode" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="进出口">
              <el-select v-model="form.ieFlag" style="width:100%">
                <el-option label="进口" value="I" />
                <el-option label="出口" value="E" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="海关编码">
              <el-input v-model="form.customsCode" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="口岸代码">
              <el-input v-model="form.portCode" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="贸易方式">
              <el-input v-model="form.tradeMode" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-card>

      <div style="text-align:center; margin-top:24px">
        <el-button @click="$router.back()">取消</el-button>
        <el-button type="primary" @click="handleCreate">创建</el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { createDeclaration } from '@/api/declaration'
import type { DeclarationForm } from '@/types/declaration'
import { ElMessage } from 'element-plus'
import type { FormInstance } from 'element-plus'

const router = useRouter()
const formRef = ref<FormInstance>()
const form = reactive<DeclarationForm>({
  consigneeName: '',
  ieFlag: 'I',
  currency: 'CNY'
})

const rules = {
  consigneeName: [{ required: true, message: '请输入收货人', trigger: 'blur' }]
}

async function handleCreate() {
  await formRef.value?.validate()
  const res = await createDeclaration(form)
  ElMessage.success('创建成功')
  router.push(`/declarations/${res.data.id}`)
}
</script>
