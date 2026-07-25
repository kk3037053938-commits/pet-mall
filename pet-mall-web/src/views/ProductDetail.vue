<template>
  <div class="container" v-if="product">
    <div class="detail-card page-card">
      <div class="gallery">
        <img :src="imgUrl(product.mainImage)" class="main-img" />
      </div>
      <div class="meta">
        <h1 class="name">{{ product.name }}</h1>
        <p class="subtitle">{{ product.subtitle }}</p>
        <div class="price-row">
          <span class="price big">{{ product.price }}</span>
          <span class="text-gray">已售 {{ product.sales }} 件</span>
        </div>
        <div class="info-row">
          <span class="label">分类</span>
          <span>{{ product.categoryName }}</span>
        </div>
        <div class="info-row">
          <span class="label">库存</span>
          <span :style="{ color: product.stock > 0 ? '#67c23a' : '#f56c6c' }">
            {{ product.stock > 0 ? product.stock + ' 件' : '暂时缺货' }}
          </span>
        </div>
        <div class="info-row">
          <span class="label">数量</span>
          <el-input-number v-model="quantity" :min="1" :max="Math.max(product.stock, 1)" />
        </div>
        <div class="btn-row">
          <el-button size="large" :icon="ShoppingCart" :disabled="product.stock === 0" @click="addCart">
            加入购物车
          </el-button>
          <el-button size="large" type="danger" :disabled="product.stock === 0" @click="buyNow">
            立即购买
          </el-button>
          <el-button size="large" :type="favored ? 'warning' : 'default'" :icon="Star" circle @click="toggleFav" />
        </div>
      </div>
    </div>

    <div class="page-card" style="margin-top: 16px">
      <el-tabs v-model="tab">
        <el-tab-pane label="商品详情" name="detail">
          <p class="detail-text">{{ product.detail }}</p>
        </el-tab-pane>
        <el-tab-pane :label="`用户评价(${commentTotal})`" name="comments">
          <div v-if="comments.length">
            <div v-for="c in comments" :key="c.id" class="comment-item">
              <el-avatar :size="36" :src="imgUrl(c.avatar)" />
              <div class="comment-body">
                <div class="comment-head">
                  <span class="nickname">{{ c.nickname || '匿名用户' }}</span>
                  <el-rate :model-value="c.score" disabled size="small" />
                  <span class="text-gray">{{ c.createTime }}</span>
                </div>
                <p class="content">{{ c.content }}</p>
              </div>
            </div>
            <div class="pager">
              <el-pagination
                background layout="prev, pager, next"
                :total="commentTotal" :page-size="10"
                @current-change="loadComments"
              />
            </div>
          </div>
          <el-empty v-else description="暂无评价" />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ShoppingCart, Star } from '@element-plus/icons-vue'
import { apiProductDetail, apiCommentProduct, apiCartAdd, apiFavCheck, apiFavToggle } from '../api'
import { imgUrl } from '../api/request'
import { useUserStore } from '../stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const product = ref(null)
const quantity = ref(1)
const tab = ref('detail')
const comments = ref([])
const commentTotal = ref(0)
const favored = ref(false)
const productId = route.params.id

async function loadComments(page = 1) {
  const res = await apiCommentProduct(productId, { page, size: 10 })
  comments.value = res.data.records
  commentTotal.value = res.data.total
}

async function addCart() {
  if (!userStore.isLogin) return router.push({ path: '/login', query: { redirect: route.fullPath } })
  await apiCartAdd({ productId: Number(productId), quantity: quantity.value })
  userStore.cartCount += quantity.value
  ElMessage.success('已加入购物车')
}

async function buyNow() {
  if (!userStore.isLogin) return router.push({ path: '/login', query: { redirect: route.fullPath } })
  await apiCartAdd({ productId: Number(productId), quantity: quantity.value })
  router.push('/cart')
}

async function toggleFav() {
  if (!userStore.isLogin) return router.push({ path: '/login', query: { redirect: route.fullPath } })
  const res = await apiFavToggle(productId)
  favored.value = res.data
  ElMessage.success(res.data ? '已收藏' : '已取消收藏')
}

onMounted(async () => {
  const res = await apiProductDetail(productId)
  product.value = res.data
  loadComments()
  if (userStore.isLogin) {
    const f = await apiFavCheck(productId)
    favored.value = f.data
  }
})
</script>

<style scoped>
.detail-card {
  margin-top: 16px;
  display: grid;
  grid-template-columns: 420px 1fr;
  gap: 36px;
}

.main-img {
  width: 420px;
  height: 420px;
  object-fit: cover;
  border-radius: 12px;
}

.name {
  font-size: 22px;
  line-height: 1.4;
}

.subtitle {
  color: #999;
  margin-top: 8px;
}

.price-row {
  margin: 18px 0;
  background: #fff5f0;
  border-radius: 10px;
  padding: 16px;
  display: flex;
  align-items: baseline;
  gap: 16px;
}

.price.big {
  font-size: 30px;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 9px 0;
  font-size: 14px;
}

.label {
  color: #999;
  width: 60px;
}

.btn-row {
  margin-top: 22px;
  display: flex;
  gap: 12px;
}

.detail-text {
  line-height: 2;
  white-space: pre-wrap;
  color: #555;
  padding: 8px 4px;
}

.comment-item {
  display: flex;
  gap: 14px;
  padding: 16px 4px;
  border-bottom: 1px solid #f2f2f2;
}

.comment-body {
  flex: 1;
}

.comment-head {
  display: flex;
  align-items: center;
  gap: 12px;
}

.nickname {
  font-weight: 600;
  font-size: 14px;
}

.content {
  margin-top: 8px;
  line-height: 1.7;
  color: #444;
}

.pager {
  margin-top: 18px;
  display: flex;
  justify-content: center;
}
</style>
