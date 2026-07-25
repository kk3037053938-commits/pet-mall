<template>
  <div class="page-card">
    <div class="toolbar">
      <el-input v-model="query.orderNo" placeholder="订单号" clearable style="width: 220px" @keyup.enter="load(1)" />
      <el-select v-model="query.status" placeholder="订单状态" clearable style="width: 140px">
        <el-option v-for="(v, k) in statusMap" :key="k" :label="v.text" :value="Number(k)" />
      </el-select>
      <el-button type="primary" @click="load(1)">查询</el-button>
    </div>

    <el-table :data="list" v-loading="loading">
      <el-table-column prop="orderNo" label="订单号" width="190" />
      <el-table-column label="买家" width="120">
        <template #default="{ row }">{{ row.nickname || row.username }}</template>
      </el-table-column>
      <el-table-column label="商品" min-width="220">
        <template #default="{ row }">
          <div v-for="item in row.items" :key="item.id" style="font-size: 13px; line-height: 1.6">
            {{ item.productName }} ×{{ item.quantity }}
          </div>
        </template>
      </el-table-column>
      <el-table-column label="实付金额" width="110">
        <template #default="{ row }"><span class="price-text">¥{{ row.payAmount }}</span></template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="statusMap[row.status].type" size="small">{{ statusMap[row.status].text }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="下单时间" width="170" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" size="small" @click="showDetail(row)">详情</el-button>
          <el-button v-if="row.status === 1" link type="success" size="small" @click="ship(row)">发货</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination background layout="prev, pager, next, total" :total="total"
        :page-size="query.size" :current-page="query.page" @current-change="load" />
    </div>

    <el-dialog v-model="dialog" title="订单详情" width="620px">
      <div v-if="current" class="detail">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="订单号">{{ current.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag :type="statusMap[current.status].type" size="small">{{ statusMap[current.status].text }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="买家">{{ current.nickname || current.username }}</el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ current.createTime }}</el-descriptions-item>
          <el-descriptions-item label="收货人">{{ current.receiverName }} {{ current.receiverPhone }}</el-descriptions-item>
          <el-descriptions-item label="支付时间">{{ current.payTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="收货地址" :span="2">{{ current.receiverAddress }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ current.remark || '-' }}</el-descriptions-item>
        </el-descriptions>
        <el-table :data="current.items" size="small" style="margin-top: 14px">
          <el-table-column prop="productName" label="商品" />
          <el-table-column label="单价" width="100">
            <template #default="{ row }">¥{{ row.price }}</template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="70" />
          <el-table-column label="小计" width="110">
            <template #default="{ row }"><span class="price-text">¥{{ row.totalPrice }}</span></template>
          </el-table-column>
        </el-table>
        <div class="amount-line">
          <span>商品金额：¥{{ current.totalAmount }}</span>
          <span>优惠：-¥{{ current.discountAmount }}</span>
          <span class="price-text" style="font-size: 18px">实付：¥{{ current.payAmount }}</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { apiOrderPage, apiOrderShip } from '../api'

const statusMap = {
  0: { text: '待付款', type: 'warning' },
  1: { text: '待发货', type: 'primary' },
  2: { text: '待收货', type: 'success' },
  3: { text: '已完成', type: 'info' },
  4: { text: '已取消', type: 'danger' }
}

const list = ref([])
const total = ref(0)
const loading = ref(false)
const dialog = ref(false)
const current = ref(null)
const query = reactive({ page: 1, size: 10, orderNo: '', status: null })

async function load(page) {
  if (page) query.page = page
  loading.value = true
  try {
    const res = await apiOrderPage(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function showDetail(row) {
  current.value = row
  dialog.value = true
}

async function ship(row) {
  await ElMessageBox.confirm(`确认订单【${row.orderNo}】发货吗？`, '发货确认', { type: 'info' })
  await apiOrderShip(row.id)
  ElMessage.success('已发货')
  load()
}

onMounted(load)
</script>

<style scoped>
.detail {
  font-size: 14px;
}

.amount-line {
  margin-top: 14px;
  display: flex;
  justify-content: flex-end;
  gap: 20px;
  align-items: baseline;
}
</style>
