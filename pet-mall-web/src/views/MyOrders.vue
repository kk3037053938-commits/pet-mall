<template>
  <div class="container">
    <div class="page-card" style="margin-top: 16px">
      <h2 style="margin-bottom: 14px">📦 我的订单</h2>
      <el-tabs v-model="statusTab" @tab-change="load(1)">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="待付款" name="0" />
        <el-tab-pane label="待发货" name="1" />
        <el-tab-pane label="待收货" name="2" />
        <el-tab-pane label="已完成" name="3" />
        <el-tab-pane label="已取消" name="4" />
      </el-tabs>

      <div v-if="orders.length">
        <div v-for="order in orders" :key="order.id" class="order-card">
          <div class="order-head">
            <span class="text-gray">{{ order.createTime }}</span>
            <span class="order-no">订单号：{{ order.orderNo }}</span>
            <el-tag :type="statusMap[order.status].type" size="small">
              {{ statusMap[order.status].text }}
            </el-tag>
          </div>
          <div class="order-body">
            <div class="items">
              <div v-for="item in order.items" :key="item.id" class="item-row">
                <img :src="imgUrl(item.productImage)" />
                <span class="item-name">{{ item.productName }}</span>
                <span class="text-gray">× {{ item.quantity }}</span>
                <el-button
                  v-if="order.status === 3 && item.commented === 0"
                  link type="primary" size="small"
                  @click="openComment(order, item)"
                >去评价</el-button>
                <el-tag v-else-if="item.commented === 1" size="small" type="info">已评价</el-tag>
              </div>
            </div>
            <div class="order-side">
              <div>
                <span class="text-gray">实付：</span>
                <span class="price" style="font-size: 18px">{{ order.payAmount }}</span>
              </div>
              <div class="op-btns">
                <el-button v-if="order.status === 0" type="danger" size="small" round @click="pay(order)">去支付</el-button>
                <el-button v-if="order.status === 0" size="small" round @click="cancel(order)">取消订单</el-button>
                <el-button v-if="order.status === 2" type="primary" size="small" round @click="confirm(order)">确认收货</el-button>
                <el-button size="small" round @click="showDetail(order)">订单详情</el-button>
              </div>
            </div>
          </div>
        </div>
        <div class="pager">
          <el-pagination background layout="prev, pager, next, total" :total="total"
            :page-size="10" :current-page="page" @current-change="load" />
        </div>
      </div>
      <el-empty v-else description="暂无相关订单" />
    </div>

    <!-- 订单详情 -->
    <el-dialog v-model="detailDialog" title="订单详情" width="560px">
      <div v-if="current" class="detail-box">
        <p><b>订单号：</b>{{ current.orderNo }}</p>
        <p><b>下单时间：</b>{{ current.createTime }}</p>
        <p><b>订单状态：</b>{{ statusMap[current.status].text }}</p>
        <p><b>收货信息：</b>{{ current.receiverName }} {{ current.receiverPhone }}</p>
        <p><b>收货地址：</b>{{ current.receiverAddress }}</p>
        <p v-if="current.remark"><b>备注：</b>{{ current.remark }}</p>
        <p v-if="current.payTime"><b>支付时间：</b>{{ current.payTime }}</p>
        <el-divider />
        <p><b>商品金额：</b>¥{{ current.totalAmount }}</p>
        <p><b>优惠金额：</b>- ¥{{ current.discountAmount }}</p>
        <p><b>实付金额：</b><span class="price">{{ current.payAmount }}</span></p>
      </div>
    </el-dialog>

    <!-- 评价弹窗 -->
    <el-dialog v-model="commentDialog" title="评价商品" width="480px">
      <div v-if="commentTarget" style="margin-bottom: 14px; display:flex; gap:12px; align-items:center">
        <img :src="imgUrl(commentTarget.productImage)" style="width:56px;height:56px;border-radius:8px" />
        <span>{{ commentTarget.productName }}</span>
      </div>
      <el-rate v-model="commentForm.score" style="margin-bottom: 14px" />
      <el-input v-model="commentForm.content" type="textarea" :rows="4" maxlength="500" show-word-limit
        placeholder="分享你的使用体验~" />
      <template #footer>
        <el-button @click="commentDialog = false">取消</el-button>
        <el-button type="primary" :loading="commenting" @click="submitComment">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { apiOrderPage, apiOrderCancel, apiOrderConfirm, apiCommentAdd } from '../api'
import { imgUrl } from '../api/request'

const router = useRouter()
const statusTab = ref('all')
const orders = ref([])
const total = ref(0)
const page = ref(1)
const detailDialog = ref(false)
const current = ref(null)
const commentDialog = ref(false)
const commentTarget = ref(null)
const commenting = ref(false)
const commentForm = reactive({ score: 5, content: '', orderItemId: null })

const statusMap = {
  0: { text: '待付款', type: 'warning' },
  1: { text: '待发货', type: 'primary' },
  2: { text: '待收货', type: 'success' },
  3: { text: '已完成', type: 'info' },
  4: { text: '已取消', type: 'danger' }
}

async function load(p) {
  if (p) page.value = p
  const params = { page: page.value, size: 10 }
  if (statusTab.value !== 'all') params.status = Number(statusTab.value)
  const res = await apiOrderPage(params)
  orders.value = res.data.records
  total.value = res.data.total
}

function pay(order) {
  router.push(`/order/pay/${order.orderNo}`)
}

async function cancel(order) {
  await ElMessageBox.confirm('确定取消该订单吗？', '提示', { type: 'warning' })
  await apiOrderCancel(order.orderNo)
  ElMessage.success('订单已取消')
  load()
}

async function confirm(order) {
  await ElMessageBox.confirm('确认已收到商品吗？', '确认收货', { type: 'info' })
  await apiOrderConfirm(order.orderNo)
  ElMessage.success('已确认收货，欢迎评价商品')
  load()
}

function showDetail(order) {
  current.value = order
  detailDialog.value = true
}

function openComment(order, item) {
  commentTarget.value = item
  commentForm.orderItemId = item.id
  commentForm.score = 5
  commentForm.content = ''
  commentDialog.value = true
}

async function submitComment() {
  if (!commentForm.content.trim()) return ElMessage.warning('请填写评价内容')
  commenting.value = true
  try {
    await apiCommentAdd({ ...commentForm })
    ElMessage.success('评价成功')
    commentDialog.value = false
    load()
  } finally {
    commenting.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.order-card {
  border: 1px solid #f0f0f0;
  border-radius: 10px;
  margin-bottom: 16px;
  overflow: hidden;
}

.order-head {
  background: #fafafa;
  padding: 10px 16px;
  display: flex;
  align-items: center;
  gap: 18px;
  font-size: 13px;
}

.order-no {
  color: #666;
}

.order-head .el-tag {
  margin-left: auto;
}

.order-body {
  display: flex;
  padding: 14px 16px;
  gap: 20px;
}

.items {
  flex: 1;
}

.item-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 6px 0;
  font-size: 14px;
}

.item-row img {
  width: 52px;
  height: 52px;
  border-radius: 8px;
  object-fit: cover;
}

.item-name {
  flex: 1;
}

.order-side {
  width: 150px;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 12px;
  border-left: 1px solid #f5f5f5;
  padding-left: 16px;
}

.op-btns {
  display: flex;
  flex-direction: column;
  gap: 8px;
  align-items: flex-end;
}

.op-btns .el-button + .el-button {
  margin-left: 0;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 18px;
}

.detail-box p {
  padding: 4px 0;
  font-size: 14px;
}
</style>
