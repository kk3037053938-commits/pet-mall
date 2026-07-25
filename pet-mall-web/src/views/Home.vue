<template>
  <div class="container">
    <!-- 顶部：分类导航 + 轮播 + 公告 -->
    <div class="top-area">
      <div class="category-panel">
        <div class="panel-title">全部商品分类</div>
        <div
          v-for="c in categories"
          :key="c.id"
          class="cat-item"
          @click="goCategory(c.id)"
        >
          <span class="cat-icon">{{ c.icon }}</span>
          <span>{{ c.name }}</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
      </div>

      <div class="banner-area">
        <el-carousel height="340px" indicator-position="outside">
          <el-carousel-item v-for="b in banners" :key="b.id">
            <img :src="imgUrl(b.image)" class="banner-img" @click="onBannerClick(b)" />
          </el-carousel-item>
        </el-carousel>
      </div>

      <div class="notice-panel">
        <div class="panel-title">
          <el-icon><Bell /></el-icon> 商城公告
        </div>
        <div v-for="n in notices" :key="n.id" class="notice-item" @click="showNotice(n)">
          <span class="notice-title">{{ n.title }}</span>
        </div>
        <div class="quick-entry">
          <router-link to="/coupon" class="entry-btn">
            <div class="entry-icon">🎟️</div>
            <span>领券中心</span>
          </router-link>
          <router-link to="/my/orders" class="entry-btn">
            <div class="entry-icon">📦</div>
            <span>我的订单</span>
          </router-link>
        </div>
      </div>
    </div>

    <!-- 热销推荐 -->
    <div class="section-title">🔥 热销推荐</div>
    <div class="product-grid">
      <div
        v-for="p in hotProducts"
        :key="p.id"
        class="product-card"
        @click="goDetail(p.id)"
      >
        <div class="img-wrap"><img :src="imgUrl(p.mainImage)" :alt="p.name" /></div>
        <div class="info">
          <div class="name">{{ p.name }}</div>
          <div class="bottom">
            <span class="price">{{ p.price }}</span>
            <span class="sales">已售{{ p.sales }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 各分类楼层 -->
    <template v-for="floor in floors" :key="floor.category.id">
      <div class="section-title">
        {{ floor.category.icon }} {{ floor.category.name }}
        <router-link :to="{ path: '/products', query: { categoryId: floor.category.id } }" class="more">
          查看更多 <el-icon><ArrowRight /></el-icon>
        </router-link>
      </div>
      <div class="product-grid">
        <div
          v-for="p in floor.products"
          :key="p.id"
          class="product-card"
          @click="goDetail(p.id)"
        >
          <div class="img-wrap"><img :src="imgUrl(p.mainImage)" :alt="p.name" /></div>
          <div class="info">
            <div class="name">{{ p.name }}</div>
            <div class="bottom">
              <span class="price">{{ p.price }}</span>
              <span class="sales">已售{{ p.sales }}</span>
            </div>
          </div>
        </div>
      </div>
    </template>

    <el-dialog v-model="noticeDialog" :title="currentNotice?.title" width="500px">
      <p style="line-height: 1.8; white-space: pre-wrap">{{ currentNotice?.content }}</p>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { apiBanners, apiCategories, apiProductHot, apiProductPage, apiNotices } from '../api'
import { imgUrl } from '../api/request'

const router = useRouter()
const banners = ref([])
const categories = ref([])
const hotProducts = ref([])
const notices = ref([])
const floors = ref([])
const noticeDialog = ref(false)
const currentNotice = ref(null)

function goCategory(id) {
  router.push({ path: '/products', query: { categoryId: id } })
}

function goDetail(id) {
  router.push(`/product/${id}`)
}

function onBannerClick(b) {
  if (b.productId) router.push(`/product/${b.productId}`)
}

function showNotice(n) {
  currentNotice.value = n
  noticeDialog.value = true
}

onMounted(async () => {
  const [b, c, hot, n] = await Promise.all([
    apiBanners(), apiCategories(), apiProductHot(), apiNotices()
  ])
  banners.value = b.data
  categories.value = c.data
  hotProducts.value = hot.data
  notices.value = n.data

  // 每个分类取4个商品组成楼层
  const floorList = []
  for (const cat of c.data.slice(0, 4)) {
    const res = await apiProductPage({ categoryId: cat.id, size: 4, sort: 'sales' })
    if (res.data.records.length) {
      floorList.push({ category: cat, products: res.data.records })
    }
  }
  floors.value = floorList
})
</script>

<style scoped>
.top-area {
  display: grid;
  grid-template-columns: 220px 1fr 260px;
  gap: 16px;
  margin-top: 16px;
}

.category-panel,
.notice-panel {
  background: #fff;
  border-radius: 12px;
  padding: 14px;
  height: 380px;
  overflow: auto;
}

.panel-title {
  font-weight: 600;
  font-size: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.cat-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 11px 8px;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
}

.cat-item:hover {
  background: #fff3e8;
  color: #ff5000;
}

.cat-icon {
  font-size: 18px;
}

.arrow {
  margin-left: auto;
  font-size: 12px;
  color: #ccc;
}

.banner-area {
  background: #fff;
  border-radius: 12px;
  padding: 8px 8px 0;
  height: 380px;
}

.banner-img {
  width: 100%;
  height: 340px;
  object-fit: cover;
  border-radius: 10px;
  cursor: pointer;
}

.notice-item {
  padding: 9px 6px;
  font-size: 13px;
  cursor: pointer;
  border-radius: 6px;
}

.notice-item:hover {
  background: #f6f7f9;
}

.notice-title {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  display: block;
}

.quick-entry {
  display: flex;
  gap: 10px;
  margin-top: 14px;
  padding-top: 14px;
  border-top: 1px solid #f0f0f0;
}

.entry-btn {
  flex: 1;
  text-align: center;
  padding: 10px 0;
  border-radius: 10px;
  background: #f6f7f9;
  font-size: 13px;
}

.entry-btn:hover {
  background: #fff3e8;
  color: #ff5000;
}

.entry-icon {
  font-size: 24px;
  margin-bottom: 4px;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.more {
  margin-left: auto;
  font-size: 13px;
  color: #999;
  display: flex;
  align-items: center;
  font-weight: normal;
}

.more:hover {
  color: #ff5000;
}
</style>
