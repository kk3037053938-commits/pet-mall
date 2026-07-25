<template>
  <div class="page-card">
    <div class="toolbar">
      <el-button type="success" @click="openForm()">新增轮播图</el-button>
    </div>
    <el-table :data="list" v-loading="loading">
      <el-table-column label="图片" width="220">
        <template #default="{ row }">
          <img :src="imgUrl(row.image)" style="width: 200px; height: 66px; border-radius: 6px; object-fit: cover" />
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" min-width="160" />
      <el-table-column prop="productId" label="跳转商品ID" width="110">
        <template #default="{ row }">{{ row.productId || '-' }}</template>
      </el-table-column>
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '显示' : '隐藏' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button link type="primary" size="small" @click="openForm(row)">编辑</el-button>
          <el-button link type="danger" size="small" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog" :title="form.id ? '编辑轮播图' : '新增轮播图'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="标题">
          <el-input v-model="form.title" maxlength="50" />
        </el-form-item>
        <el-form-item label="图片" prop="image">
          <el-upload :show-file-list="false" accept="image/*" :http-request="uploadImg">
            <img v-if="form.image" :src="imgUrl(form.image)" class="preview" />
            <div v-else class="preview empty"><el-icon><Plus /></el-icon></div>
          </el-upload>
        </el-form-item>
        <el-form-item label="跳转商品ID">
          <el-input-number v-model="form.productId" :min="0" placeholder="选填" style="width: 180px" />
          <span class="tip"> 填0表示不跳转</span>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" style="width: 180px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="显示" />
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
import { apiBannerList, apiBannerAdd, apiBannerUpdate, apiBannerDelete, apiUpload } from '../api'
import { imgUrl } from '../api/request'

const list = ref([])
const loading = ref(false)
const dialog = ref(false)
const formRef = ref()
const form = reactive({ id: null, title: '', image: '', productId: null, sort: 0, status: 1 })

const rules = {
  image: [{ required: true, message: '请上传图片', trigger: 'change' }]
}

async function load() {
  loading.value = true
  try {
    const res = await apiBannerList()
    list.value = res.data
  } finally {
    loading.value = false
  }
}

function openForm(row) {
  Object.assign(form, row
    ? { id: row.id, title: row.title, image: row.image, productId: row.productId, sort: row.sort, status: row.status }
    : { id: null, title: '', image: '', productId: null, sort: 0, status: 1 })
  dialog.value = true
}

async function uploadImg({ file }) {
  const res = await apiUpload(file)
  form.image = res.data.url
  ElMessage.success('上传成功')
}

async function save() {
  await formRef.value.validate()
  const payload = { ...form, productId: form.productId || null }
  if (form.id) {
    await apiBannerUpdate(form.id, payload)
  } else {
    await apiBannerAdd(payload)
  }
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm('确定删除该轮播图吗？', '警告', { type: 'warning' })
  await apiBannerDelete(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>

<style scoped>
.preview {
  width: 320px;
  height: 107px;
  border-radius: 8px;
  object-fit: cover;
}

.preview.empty {
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px dashed #ccc;
  color: #999;
  font-size: 26px;
  cursor: pointer;
}

.tip {
  color: #999;
  font-size: 12px;
}
</style>
