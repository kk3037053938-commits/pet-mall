<template>
  <div class="page-card">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="用户名 / 昵称" clearable style="width: 220px" @keyup.enter="load(1)" />
      <el-button type="primary" @click="load(1)">查询</el-button>
    </div>
    <el-table :data="list" v-loading="loading">
      <el-table-column label="用户" min-width="180">
        <template #default="{ row }">
          <div style="display: flex; align-items: center; gap: 10px">
            <el-avatar :size="36" :src="imgUrl(row.avatar)" />
            <div>
              <div>{{ row.nickname }}</div>
              <div style="font-size: 12px; color: #999">@{{ row.username }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" width="130" />
      <el-table-column prop="email" label="邮箱" min-width="160">
        <template #default="{ row }">{{ row.email || '-' }}</template>
      </el-table-column>
      <el-table-column label="性别" width="80">
        <template #default="{ row }">{{ ['保密', '男', '女'][row.gender ?? 0] }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="注册时间" width="170" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 0 ? 'success' : 'danger'" size="small">
            {{ row.status === 0 ? '正常' : '已禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="110">
        <template #default="{ row }">
          <el-button link :type="row.status === 0 ? 'danger' : 'success'" size="small" @click="toggle(row)">
            {{ row.status === 0 ? '禁用' : '启用' }}
          </el-button>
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
import { apiUserPage, apiUserStatus } from '../api'
import { imgUrl } from '../api/request'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 10, keyword: '' })

async function load(page) {
  if (page) query.page = page
  loading.value = true
  try {
    const res = await apiUserPage(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

async function toggle(row) {
  const target = row.status === 0 ? 1 : 0
  await ElMessageBox.confirm(
    target === 1 ? `确定禁用用户【${row.nickname}】吗？禁用后无法登录。` : `确定恢复用户【${row.nickname}】吗？`,
    '提示', { type: 'warning' }
  )
  await apiUserStatus(row.id, target)
  ElMessage.success('操作成功')
  load()
}

onMounted(load)
</script>
