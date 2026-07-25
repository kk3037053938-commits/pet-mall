<template>
  <div class="page-card">
    <div class="toolbar">
      <el-button type="success" @click="openForm()">新增优惠券</el-button>
    </div>
    <el-table :data="list" v-loading="loading">
      <el-table-column prop="name" label="名称" min-width="150" />
      <el-table-column label="门槛" width="110">
        <template #default="{ row }">满 ¥{{ row.thresholdAmount }}</template>
      </el-table-column>
      <el-table-column label="立减" width="90">
        <template #default="{ row }"><span class="price-text">¥{{ row.discountAmount }}</span></template>
      </el-table-column>
      <el-table-column label="发放/领取" width="120">
        <template #default="{ row }">
          {{ row.totalCount === -1 ? '不限量' : row.totalCount }} / {{ row.receivedCount }}
        </template>
      </el-table-column>
      <el-table-column label="有效期" min-width="200">
        <template #default="{ row }">
          {{ (row.validStart || '').slice(0, 10) }} ~ {{ (row.validEnd || '').slice(0, 10) }}
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button link type="primary" size="small" @click="openForm(row)">编辑</el-button>
          <el-button link type="danger" size="small" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pager">
      <el-pagination background layout="prev, pager, next, total" :total="total"
        :page-size="query.size" :current-page="query.page" @current-change="load" />
    </div>

    <el-dialog v-model="dialog" :title="form.id ? '编辑优惠券' : '新增优惠券'" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="如：新客满100减10" maxlength="30" />
        </el-form-item>
        <el-form-item label="满减门槛" prop="thresholdAmount">
          <el-input-number v-model="form.thresholdAmount" :min="0" :precision="2" style="width: 180px" />
        </el-form-item>
        <el-form-item label="立减金额" prop="discountAmount">
          <el-input-number v-model="form.discountAmount" :min="0.01" :precision="2" style="width: 180px" />
        </el-form-item>
        <el-form-item label="发放总量">
          <el-input-number v-model="form.totalCount" :min="-1" style="width: 180px" />
          <span class="tip"> -1 表示不限量</span>
        </el-form-item>
        <el-form-item label="有效期" prop="range">
          <el-date-picker v-model="form.range" type="datetimerange" range-separator="至"
            start-placeholder="开始时间" end-placeholder="结束时间" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { apiCouponPage, apiCouponAdd, apiCouponUpdate, apiCouponDelete } from '../api'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const dialog = ref(false)
const formRef = ref()
const query = reactive({ page: 1, size: 10 })
const form = reactive({
  id: null, name: '', thresholdAmount: 100, discountAmount: 10,
  totalCount: -1, range: [], status: 1
})

const rules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  thresholdAmount: [{ required: true, message: '请输入门槛金额', trigger: 'blur' }],
  discountAmount: [{ required: true, message: '请输入立减金额', trigger: 'blur' }],
  range: [{ required: true, type: 'array', len: 2, message: '请选择有效期', trigger: 'change' }]
}

async function load(page) {
  if (page) query.page = page
  loading.value = true
  try {
    const res = await apiCouponPage(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function openForm(row) {
  Object.assign(form, row ? {
    id: row.id, name: row.name,
    thresholdAmount: Number(row.thresholdAmount), discountAmount: Number(row.discountAmount),
    totalCount: row.totalCount, range: [row.validStart, row.validEnd], status: row.status
  } : { id: null, name: '', thresholdAmount: 100, discountAmount: 10, totalCount: -1, range: [], status: 1 })
  dialog.value = true
}

async function save() {
  await formRef.value.validate()
  const payload = {
    name: form.name,
    thresholdAmount: form.thresholdAmount,
    discountAmount: form.discountAmount,
    totalCount: form.totalCount,
    validStart: form.range[0],
    validEnd: form.range[1],
    status: form.status
  }
  if (form.id) {
    await apiCouponUpdate(form.id, payload)
  } else {
    await apiCouponAdd(payload)
  }
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除优惠券【${row.name}】吗？`, '警告', { type: 'warning' })
  await apiCouponDelete(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>

<style scoped>
.tip {
  color: #999;
  font-size: 12px;
  margin-left: 8px;
}
</style>
