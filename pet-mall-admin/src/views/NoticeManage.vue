<template>
  <div class="page-card">
    <div class="toolbar">
      <el-button type="success" @click="openForm()">新增公告</el-button>
    </div>
    <el-table :data="list" v-loading="loading">
      <el-table-column prop="title" label="标题" min-width="180" />
      <el-table-column prop="content" label="内容" min-width="300" show-overflow-tooltip />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '显示' : '隐藏' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="发布时间" width="180" />
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button link type="primary" size="small" @click="openForm(row)">编辑</el-button>
          <el-button link type="danger" size="small" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog" :title="form.id ? '编辑公告' : '新增公告'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" maxlength="50" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="5" maxlength="500" />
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
import { apiNoticeList, apiNoticeAdd, apiNoticeUpdate, apiNoticeDelete } from '../api'

const list = ref([])
const loading = ref(false)
const dialog = ref(false)
const formRef = ref()
const form = reactive({ id: null, title: '', content: '', status: 1 })

const rules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const res = await apiNoticeList()
    list.value = res.data
  } finally {
    loading.value = false
  }
}

function openForm(row) {
  Object.assign(form, row
    ? { id: row.id, title: row.title, content: row.content, status: row.status }
    : { id: null, title: '', content: '', status: 1 })
  dialog.value = true
}

async function save() {
  await formRef.value.validate()
  if (form.id) {
    await apiNoticeUpdate(form.id, form)
  } else {
    await apiNoticeAdd(form)
  }
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除公告【${row.title}】吗？`, '警告', { type: 'warning' })
  await apiNoticeDelete(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>
