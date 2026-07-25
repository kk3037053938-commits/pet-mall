<template>
  <div class="container">
    <div class="page-card" style="margin-top: 16px">
      <h2 style="margin-bottom: 18px">📋 确认订单</h2>

      <!-- 收货地址 -->
      <div class="block-title">收货地址</div>
      <div v-if="addresses.length" class="addr-list">
        <div
          v-for="a in addresses"
          :key="a.id"
          class="addr-card"
          :class="{ active: selectedAddressId === a.id }"
          @click="selectedAddressId = a.id"
        >
          <div class="flex-between">
            <b>{{ a.receiver }}</b>
            <span>{{ a.phone }}</span>
          </div>
          <div class="addr-detail">{{ a.province }}{{ a.city }}{{ a.district }}{{ a.detail }}</div>
          <el-tag v-if="a.isDefault === 1" size="small" type="danger">默认</el-tag>
        </div>
        <div class="addr-card add-new" @click="addrDialog = true">
          <el-icon :size="24"><Plus /></el-icon>
          <span>新增地址</span>
        </div>
      </div>
      <el-empty v-else description="请先添加收货地址" :image-size="80">
        <el-button type="primary" @click="addrDialog = true">添加地址</el-button>
      </el-empty>

      <!-- 商品清单 -->
      <div class="block-title">商品清单</div>
      <div v-for="item in cartItems" :key="item.id" class="goods-row">
        <img :src="imgUrl(item.product?.mainImage)" />
        <span class="gname">{{ item.product?.name }}</span>
        <span class="price">{{ item.product?.price }} × {{ item.quantity }}</span>
        <span class="price">{{ (item.product?.price * item.quantity).toFixed(2) }}</span>
      </div>

      <!-- 优惠券 -->
      <div class="block-title">优惠券</div>
      <el-select v-model="selectedCouponId" placeholder="选择可用优惠券" clearable style="width: 340px">
        <el-option
          v-for="uc in usableCoupons"
          :key="uc.id"
          :value="uc.id"
          :label="`${uc.coupon.name}（满${uc.coupon.thresholdAmount}减${uc.coupon.discountAmount}）`"
        />
      </el-select>
      <span v-if="!usableCoupons.length" class="text-gray" style="margin-left: 12px">
        暂无可用优惠券，可先到领券中心领取
      </span>

      <!-- 备注 -->
      <div class="block-title">订单备注</div>
      <el-input v-model="remark" type="textarea" :rows="2" maxlength="200" show-word-limit
        placeholder="选填，给卖家留言" style="width: 480px" />

      <!-- 金额汇总 -->
      <div class="summary-box">
        <div class="sum-row"><span>商品金额</span><span class="price">{{ totalAmount }}</span></div>
        <div class="sum-row"><span>优惠金额</span><span style="color:#67c23a">- ¥{{ discountAmount }}</span></div>
        <div class="sum-row pay"><span>应付金额</span><span class="price pay-price">{{ payAmount }}</span></div>
        <el-button type="danger" size="large" round :loading="submitting" :disabled="!selectedAddressId" @click="submit">
          提交订单
        </el-button>
      </div>
    </div>

    <!-- 新增地址弹窗 -->
    <AddressForm v-model="addrDialog" @saved="onAddrSaved" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { apiAddressList, apiCartList, apiCouponMy, apiOrderCreate } from '../api'
import { imgUrl } from '../api/request'
import AddressForm from '../components/AddressForm.vue'

const router = useRouter()
const addresses = ref([])
const cartItems = ref([])
const coupons = ref([])
const selectedAddressId = ref(null)
const selectedCouponId = ref(null)
const remark = ref('')
const addrDialog = ref(false)
const submitting = ref(false)

const totalAmount = computed(() =>
  cartItems.value.reduce((s, i) => s + i.product.price * i.quantity, 0)
)

const usableCoupons = computed(() =>
  coupons.value.filter(uc =>
    uc.status === 0 &&
    uc.coupon &&
    totalAmount.value >= uc.coupon.thresholdAmount &&
    new Date(uc.coupon.validEnd) > new Date()
  )
)

const discountAmount = computed(() => {
  const uc = usableCoupons.value.find(x => x.id === selectedCouponId.value)
  return uc ? Number(uc.coupon.discountAmount) : 0
})

const payAmount = computed(() =>
  Math.max(totalAmount.value - discountAmount.value, 0).toFixed(2)
)

async function submit() {
  submitting.value = true
  try {
    const res = await apiOrderCreate({
      addressId: selectedAddressId.value,
      userCouponId: selectedCouponId.value,
      remark: remark.value || null
    })
    ElMessage.success('订单创建成功，请尽快支付')
    router.push(`/order/pay/${res.data.orderNo}`)
  } finally {
    submitting.value = false
  }
}

async function onAddrSaved() {
  const res = await apiAddressList()
  addresses.value = res.data
  if (!selectedAddressId.value && res.data.length) {
    selectedAddressId.value = (res.data.find(a => a.isDefault === 1) || res.data[0]).id
  }
}

onMounted(async () => {
  const [addr, cart, cp] = await Promise.all([apiAddressList(), apiCartList(), apiCouponMy()])
  addresses.value = addr.data
  cartItems.value = cart.data.filter(i => i.checked === 1)
  coupons.value = cp.data
  if (!cartItems.value.length) {
    ElMessage.warning('没有待结算的商品')
    router.push('/cart')
    return
  }
  if (addr.data.length) {
    selectedAddressId.value = (addr.data.find(a => a.isDefault === 1) || addr.data[0]).id
  }
})
</script>

<style scoped>
.block-title {
  font-weight: 600;
  margin: 22px 0 12px;
  padding-left: 10px;
  border-left: 4px solid #ff9f43;
}

.addr-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.addr-card {
  width: 260px;
  border: 2px solid #eee;
  border-radius: 10px;
  padding: 14px;
  cursor: pointer;
  font-size: 14px;
}

.addr-card.active {
  border-color: #ff5000;
  background: #fff8f3;
}

.addr-detail {
  color: #666;
  font-size: 13px;
  margin: 8px 0;
  min-height: 36px;
}

.add-new {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #999;
  min-height: 110px;
}

.goods-row {
  display: grid;
  grid-template-columns: 60px 1fr 180px 120px;
  align-items: center;
  gap: 14px;
  padding: 10px 0;
  border-bottom: 1px solid #f5f5f5;
  font-size: 14px;
}

.goods-row img {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  object-fit: cover;
}

.summary-box {
  margin-top: 26px;
  margin-left: auto;
  width: 320px;
  display: flex;
  flex-direction: column;
  gap: 10px;
  align-items: stretch;
}

.sum-row {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
}

.sum-row.pay {
  font-size: 16px;
  font-weight: 600;
}

.pay-price {
  font-size: 26px;
}
</style>
