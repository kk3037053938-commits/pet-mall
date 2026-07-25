<template>
  <div class="container" v-if="order">
    <div class="page-card pay-card">
      <template v-if="order.status === 0">
        <div class="pay-icon">💰</div>
        <h2>订单待支付</h2>
        <p class="text-gray">订单号：{{ order.orderNo }}</p>
        <div class="amount price">{{ order.payAmount }}</div>
        <p class="text-gray">收货人：{{ order.receiverName }} {{ order.receiverPhone }}</p>
        <p class="text-gray">{{ order.receiverAddress }}</p>
        <div class="btn-row">
          <el-button type="danger" size="large" round :loading="paying" @click="pay">
            确认支付（模拟）
          </el-button>
          <el-button size="large" round @click="cancel">取消订单</el-button>
        </div>
      </template>
      <template v-else>
        <div class="pay-icon">✅</div>
        <h2>支付成功</h2>
        <p class="text-gray">订单号：{{ order.orderNo }}</p>
        <p class="text-gray">卖家正在为您准备商品，可在“我的订单”查看进度</p>
        <div class="btn-row">
          <el-button type="primary" round @click="$router.push('/my/orders')">查看订单</el-button>
          <el-button round @click="$router.push('/')">继续逛逛</el-button>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { apiOrderDetail, apiOrderPay, apiOrderCancel } from '../api'

const route = useRoute()
const router = useRouter()
const order = ref(null)
const paying = ref(false)
const orderNo = route.params.orderNo

async function load() {
  const res = await apiOrderDetail(orderNo)
  order.value = res.data
}

async function pay() {
  paying.value = true
  try {
    await apiOrderPay(orderNo)
    ElMessage.success('支付成功')
    load()
  } finally {
    paying.value = false
  }
}

async function cancel() {
  await ElMessageBox.confirm('确定取消该订单吗？', '提示', { type: 'warning' })
  await apiOrderCancel(orderNo)
  ElMessage.success('订单已取消')
  router.push('/my/orders')
}

onMounted(load)
</script>

<style scoped>
.pay-card {
  margin-top: 40px;
  max-width: 560px;
  margin-left: auto;
  margin-right: auto;
  text-align: center;
  padding: 48px 32px;
}

.pay-icon {
  font-size: 56px;
  margin-bottom: 12px;
}

.amount {
  font-size: 40px;
  margin: 18px 0;
}

.btn-row {
  margin-top: 26px;
  display: flex;
  justify-content: center;
  gap: 14px;
}
</style>
