<template>
  <div class="page-card">
    <div class="toolbar">
      <el-button type="success" @click="openForm()">新增分类</el-button>
    </div>
    <el-table :data="list" v-loading="loading">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="图标" width="80">
        <template #default="{ row }"><span style="font-size: 22px">{{ row.icon }}</span></template>
      </el-table-column>
      <el-table-column prop="name" label="分类名称" />
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button link type="primary" size="small" @click="openForm(row)">编辑</el-button>
          <el-button link type="danger" size="small" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog" :title="form.id ? '编辑分类' : '新增分类'" width="440px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" maxlength="20" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="可填emoji，如 🐶" maxlength="4" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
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
import { apiCategoryList, apiCategoryAdd, apiCategoryUpdate, apiCategoryDelete } from '../api'

const list = ref([])
const loading = ref(false)
const dialog = ref(false)
const formRef = ref()
const form = reactive({ id: null, name: '', icon: '', sort: 0, status: 1 })

const rules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const res = await apiCategoryList()
    list.value = res.data
  } finally {
    loading.value = false
  }
}

function openForm(row) {
  Object.assign(form, row
    ? { id: row.id, name: row.name, icon: row.icon, sort: row.sort, status: row.status }
    : { id: null, name: '', icon: '', sort: 0, status: 1 })
  dialog.value = true
}

async function save() {
  await formRef.value.validate()
  if (form.id) {
    await apiCategoryUpdate(form.id, form)
  } else {
    await apiCategoryAdd(form)
  }
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除分类【${row.name}】吗？`, '警告', { type: 'warning' })
  await apiCategoryDelete(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>
