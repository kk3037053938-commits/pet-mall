<template>
  <div class="container">
    <div class="page-card" style="margin-top: 16px">
      <h2 style="margin-bottom: 18px">🛒 我的购物车</h2>

      <template v-if="list.length">
        <div class="cart-head cart-row">
          <el-checkbox :model-value="allChecked" @change="onCheckAll">全选</el-checkbox>
          <span class="col-product">商品</span>
          <span class="col-price">单价</span>
          <span class="col-qty">数量</span>
          <span class="col-total">小计</span>
          <span class="col-op">操作</span>
        </div>

        <div v-for="item in list" :key="item.id" class="cart-row">
          <el-checkbox
            :model-value="item.checked === 1"
            @change="(v) => onCheck(item, v)"
          />
          <div class="col-product product-cell" @click="$router.push(`/product/${item.productId}`)">
            <img :src="imgUrl(item.product?.mainImage)" />
            <div>
              <div class="pname">{{ item.product?.name }}</div>
              <div class="text-gray" v-if="item.product?.status !== 1">已下架</div>
              <div class="text-gray" v-else-if="item.product?.stock < item.quantity" style="color:#f56c6c">
                库存不足（仅剩{{ item.product?.stock }}件）
              </div>
            </div>
          </div>
          <span class="col-price price">{{ item.product?.price }}</span>
          <span class="col-qty">
            <el-input-number
              :model-value="item.quantity" :min="1" :max="item.product?.stock || 999"
              size="small" @change="(v) => onQty(item, v)"
            />
          </span>
          <span class="col-total price">{{ subtotal(item) }}</span>
          <span class="col-op">
            <el-button link type="danger" @click="onDelete(item)">删除</el-button>
          </span>
        </div>

        <div class="cart-footer">
          <el-checkbox :model-value="allChecked" @change="onCheckAll">全选</el-checkbox>
          <div class="summary">
            <span>已选 <b style="color:#ff5000">{{ checkedCount }}</b> 件，</span>
            <span>合计：<span class="price total-price">{{ checkedAmount }}</span></span>
            <el-button type="danger" size="large" round :disabled="checkedCount === 0" @click="checkout">
              去结算
            </el-button>
          </div>
        </div>
      </template>

      <el-empty v-else description="购物车还是空的，快去挑选商品吧">
        <el-button type="primary" round @click="$router.push('/products')">去逛逛</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { apiCartList, apiCartUpdate, apiCartCheckAll, apiCartDelete } from '../api'
import { imgUrl } from '../api/request'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()
const list = ref([])

const allChecked = computed(() => list.value.length > 0 && list.value.every(i => i.checked === 1))
const checkedItems = computed(() => list.value.filter(i => i.checked === 1))
const checkedCount = computed(() => checkedItems.value.reduce((s, i) => s + i.quantity, 0))
const checkedAmount = computed(() =>
  checkedItems.value.reduce((s, i) => s + (i.product?.price || 0) * i.quantity, 0).toFixed(2)
)

function subtotal(item) {
  return ((item.product?.price || 0) * item.quantity).toFixed(2)
}

async function load() {
  const res = await apiCartList()
  list.value = res.data
  userStore.cartCount = res.data.reduce((s, i) => s + i.quantity, 0)
}

async function onCheck(item, v) {
  await apiCartUpdate(item.id, { checked: v ? 1 : 0 })
  item.checked = v ? 1 : 0
}

async function onCheckAll(v) {
  await apiCartCheckAll(v ? 1 : 0)
  list.value.forEach(i => (i.checked = v ? 1 : 0))
}

async function onQty(item, v) {
  await apiCartUpdate(item.id, { quantity: v })
  item.quantity = v
  userStore.cartCount = list.value.reduce((s, i) => s + i.quantity, 0)
}

async function onDelete(item) {
  await ElMessageBox.confirm('确定从购物车删除该商品吗？', '提示', { type: 'warning' })
  await apiCartDelete(item.id)
  ElMessage.success('已删除')
  load()
}

function checkout() {
  const invalid = checkedItems.value.find(i => i.product?.status !== 1)
  if (invalid) return ElMessage.error(`商品【${invalid.product?.name}】已下架，请取消勾选`)
  const lack = checkedItems.value.find(i => i.product?.stock < i.quantity)
  if (lack) return ElMessage.error(`商品【${lack.product?.name}】库存不足，请调整数量`)
  router.push('/order/confirm')
}

onMounted(load)
</script>

<style scoped>
.cart-row {
  display: grid;
  grid-template-columns: 40px 1fr 120px 160px 120px 80px;
  align-items: center;
  padding: 14px 0;
  border-bottom: 1px solid #f2f2f2;
}

.cart-head {
  color: #999;
  font-size: 13px;
  border-bottom: 1px solid #eee;
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding-right: 12px;
}

.product-cell img {
  width: 72px;
  height: 72px;
  border-radius: 8px;
  object-fit: cover;
}

.pname {
  font-size: 14px;
  line-height: 1.5;
}

.col-price,
.col-qty,
.col-total,
.col-op {
  text-align: center;
}

.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 18px;
}

.summary {
  display: flex;
  align-items: center;
  gap: 14px;
}

.total-price {
  font-size: 24px;
}
</style>
