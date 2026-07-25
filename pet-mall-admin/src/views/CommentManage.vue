<template>
  <div class="page-card">
    <el-table :data="list" v-loading="loading">
      <el-table-column label="用户" width="140">
        <template #default="{ row }">
          <div style="display: flex; align-items: center; gap: 8px">
            <el-avatar :size="30" :src="imgUrl(row.avatar)" />
            <span>{{ row.nickname || '匿名' }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="productName" label="商品" min-width="180" />
      <el-table-column label="评分" width="150">
        <template #default="{ row }">
          <el-rate :model-value="row.score" disabled size="small" />
        </template>
      </el-table-column>
      <el-table-column prop="content" label="评价内容" min-width="240" show-overflow-tooltip />
      <el-table-column prop="createTime" label="评价时间" width="170" />
      <el-table-column label="操作" width="90">
        <template #default="{ row }">
          <el-button link type="danger" size="small" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pager">
      <el-pagination background layout="prev, pager, next, total" :total="total"
        :page-size="query.size" :current-page="query.page" @current-change="load" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { apiCommentPage, apiCommentDelete } from '../api'
import { imgUrl } from '../api/request'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 10 })

async function load(page) {
  if (page) query.page = page
  loading.value = true
  try {
    const res = await apiCommentPage(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

async function remove(row) {
  await ElMessageBox.confirm('确定删除该评价吗？', '警告', { type: 'warning' })
  await apiCommentDelete(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>
