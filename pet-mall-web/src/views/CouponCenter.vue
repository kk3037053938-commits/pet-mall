<template>
  <div class="container">
    <div class="page-card" style="margin-top: 16px">
      <h2 style="margin-bottom: 16px">🎟️ 领券中心</h2>
      <div class="coupon-list" v-if="list.length">
        <div v-for="c in list" :key="c.id" class="coupon-card">
          <div class="coupon-left">
            <span class="amount">¥{{ c.discountAmount }}</span>
            <span class="threshold">满{{ c.thresholdAmount }}可用</span>
          </div>
          <div class="coupon-right">
            <b>{{ c.name }}</b>
            <span class="valid">有效期至 {{ (c.validEnd || '').slice(0, 10) }}</span>
            <span class="valid" v-if="c.totalCount !== -1">剩余 {{ c.totalCount - c.receivedCount }} 张</span>
            <el-button
              type="danger" size="small" round
              :disabled="receivedIds.includes(c.id) || (c.totalCount !== -1 && c.receivedCount >= c.totalCount)"
              @click="receive(c)"
            >
              {{ receivedIds.includes(c.id) ? '已领取' : '立即领取' }}
            </el-button>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无优惠券活动" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { apiCouponAvailable, apiCouponReceive, apiCouponMy } from '../api'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()
const list = ref([])
const receivedIds = ref([])

async function load() {
  const res = await apiCouponAvailable()
  list.value = res.data
  if (userStore.isLogin) {
    const my = await apiCouponMy()
    receivedIds.value = my.data.map(uc => uc.couponId)
  }
}

async function receive(c) {
  if (!userStore.isLogin) return router.push({ path: '/login', query: { redirect: '/coupon' } })
  await apiCouponReceive(c.id)
  ElMessage.success('领取成功，下单时可用')
  load()
}

onMounted(load)
</script>

<style scoped>
.coupon-list {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.coupon-card {
  display: flex;
  width: 320px;
  border-radius: 12px;
  overflow: hidden;
  background: linear-gradient(90deg, #ff6b81, #ff9f43);
  color: #fff;
  box-shadow: 0 6px 16px rgba(255, 107, 129, 0.25);
}

.coupon-left {
  width: 110px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px 0;
  border-right: 2px dashed rgba(255, 255, 255, 0.5);
}

.amount {
  font-size: 30px;
  font-weight: 700;
}

.threshold {
  font-size: 12px;
}

.coupon-right {
  flex: 1;
  padding: 14px 16px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 13px;
  align-items: flex-start;
}

.valid {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.85);
}
</style>
