<template>
  <div class="page-card">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="商品名称" clearable style="width: 200px" @keyup.enter="load(1)" />
      <el-select v-model="query.categoryId" placeholder="分类" clearable style="width: 160px">
        <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px">
        <el-option label="在售" :value="1" />
        <el-option label="下架" :value="0" />
      </el-select>
      <el-button type="primary" @click="load(1)">查询</el-button>
      <el-button type="success" style="margin-left: auto" @click="openForm()">新增商品</el-button>
    </div>

    <el-table :data="list" v-loading="loading">
      <el-table-column label="商品" min-width="260">
        <template #default="{ row }">
          <div style="display: flex; align-items: center; gap: 10px">
            <img :src="imgUrl(row.mainImage)" style="width: 48px; height: 48px; border-radius: 6px; object-fit: cover" />
            <div>
              <div>{{ row.name }}</div>
              <div style="font-size: 12px; color: #999">{{ row.subtitle }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="categoryName" label="分类" width="110" />
      <el-table-column label="价格" width="100">
        <template #default="{ row }"><span class="price-text">¥{{ row.price }}</span></template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" width="80" />
      <el-table-column prop="sales" label="销量" width="80" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '在售' : '下架' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="210" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" size="small" @click="openForm(row)">编辑</el-button>
          <el-button link :type="row.status === 1 ? 'warning' : 'success'" size="small" @click="toggle(row)">
            {{ row.status === 1 ? '下架' : '上架' }}
          </el-button>
          <el-button link type="danger" size="small" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination background layout="prev, pager, next, total" :total="total"
        :page-size="query.size" :current-page="query.page" @current-change="load" />
    </div>

    <!-- 编辑/新增弹窗 -->
    <el-dialog v-model="dialog" :title="form.id ? '编辑商品' : '新增商品'" width="640px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" maxlength="100" />
        </el-form-item>
        <el-form-item label="副标题">
          <el-input v-model="form.subtitle" maxlength="200" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品主图" prop="mainImage">
          <div class="upload-row">
            <el-upload :show-file-list="false" accept="image/*" :http-request="uploadMain">
              <img v-if="form.mainImage" :src="imgUrl(form.mainImage)" class="preview" />
              <div v-else class="preview empty"><el-icon><Plus /></el-icon></div>
            </el-upload>
            <span class="tip">点击上传，建议正方形图片</span>
          </div>
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 180px" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="form.stock" :min="0" style="width: 180px" />
        </el-form-item>
        <el-form-item label="商品详情">
          <el-input v-model="form.detail" type="textarea" :rows="4" maxlength="1000" />
        </el-form-item>
        <el-form-item label="是否上架">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  apiProductPage, apiProductAdd, apiProductUpdate, apiProductStatus,
  apiProductDelete, apiCategoryList, apiUpload
} from '../api'
import { imgUrl } from '../api/request'

const categories = ref([])
const list = ref([])
const total = ref(0)
const loading = ref(false)
const dialog = ref(false)
const saving = ref(false)
const formRef = ref()

const query = reactive({ page: 1, size: 10, keyword: '', categoryId: null, status: null })
const form = reactive({
  id: null, name: '', subtitle: '', categoryId: null, mainImage: '',
  price: 0, stock: 0, detail: '', status: 1
})

const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  mainImage: [{ required: true, message: '请上传主图', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

async function load(page) {
  if (page) query.page = page
  loading.value = true
  try {
    const res = await apiProductPage(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function openForm(row) {
  if (row) {
    Object.assign(form, {
      id: row.id, name: row.name, subtitle: row.subtitle, categoryId: row.categoryId,
      mainImage: row.mainImage, price: Number(row.price), stock: row.stock,
      detail: row.detail, status: row.status
    })
  } else {
    Object.assign(form, {
      id: null, name: '', subtitle: '', categoryId: null, mainImage: '',
      price: 0, stock: 0, detail: '', status: 1
    })
  }
  dialog.value = true
}

async function uploadMain({ file }) {
  const res = await apiUpload(file)
  form.mainImage = res.data.url
  ElMessage.success('上传成功')
}

async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = { ...form, images: form.mainImage }
    if (form.id) {
      await apiProductUpdate(form.id, payload)
    } else {
      await apiProductAdd(payload)
    }
    ElMessage.success('保存成功')
    dialog.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function toggle(row) {
  const target = row.status === 1 ? 0 : 1
  await apiProductStatus(row.id, target)
  ElMessage.success(target === 1 ? '已上架' : '已下架')
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除商品【${row.name}】吗？`, '警告', { type: 'warning' })
  await apiProductDelete(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(async () => {
  const res = await apiCategoryList()
  categories.value = res.data.filter(c => c.status === 1)
  load()
})
</script>

<style scoped>
.upload-row {
  display: flex;
  align-items: center;
  gap: 14px;
}

.preview {
  width: 96px;
  height: 96px;
  border-radius: 8px;
  object-fit: cover;
  border: 1px solid #eee;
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
