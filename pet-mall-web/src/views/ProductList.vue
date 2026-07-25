<template>
  <div class="container">
    <div class="filter-bar page-card">
      <div class="filter-row">
        <span class="label">分类：</span>
        <el-check-tag
          :checked="!query.categoryId"
          @change="selectCategory(null)"
        >全部</el-check-tag>
        <el-check-tag
          v-for="c in categories"
          :key="c.id"
          :checked="query.categoryId === c.id"
          @change="selectCategory(c.id)"
          style="margin-left: 10px"
        >{{ c.icon }} {{ c.name }}</el-check-tag>
      </div>
      <div class="filter-row">
        <span class="label">排序：</span>
        <el-radio-group v-model="query.sort" @change="load(1)">
          <el-radio-button value="default">综合</el-radio-button>
          <el-radio-button value="sales">销量</el-radio-button>
          <el-radio-button value="priceAsc">价格从低到高</el-radio-button>
          <el-radio-button value="priceDesc">价格从高到低</el-radio-button>
        </el-radio-group>
        <span v-if="query.keyword" class="keyword-tip">
          搜索“{{ query.keyword }}”的结果
          <el-icon style="cursor:pointer" @click="clearKeyword"><Close /></el-icon>
        </span>
      </div>
    </div>

    <div v-if="list.length" class="product-grid">
      <div v-for="p in list" :key="p.id" class="product-card" @click="$router.push(`/product/${p.id}`)">
        <div class="img-wrap"><img :src="imgUrl(p.mainImage)" :alt="p.name" /></div>
        <div class="info">
          <div class="name">{{ p.name }}</div>
          <div class="subtitle">{{ p.subtitle }}</div>
          <div class="bottom">
            <span class="price">{{ p.price }}</span>
            <span class="sales">已售{{ p.sales }}</span>
          </div>
        </div>
      </div>
    </div>
    <el-empty v-else description="暂无相关商品" style="margin-top: 40px" />

    <div class="pager" v-if="total > 0">
      <el-pagination
        background
        layout="prev, pager, next, total"
        :total="total"
        :page-size="query.size"
        :current-page="query.page"
        @current-change="load"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { apiCategories, apiProductPage } from '../api'
import { imgUrl } from '../api/request'

const route = useRoute()
const router = useRouter()
const categories = ref([])
const list = ref([])
const total = ref(0)

const query = reactive({
  page: 1,
  size: 12,
  categoryId: route.query.categoryId ? Number(route.query.categoryId) : null,
  keyword: route.query.keyword || null,
  sort: 'default'
})

async function load(page) {
  if (page) query.page = page
  const res = await apiProductPage(query)
  list.value = res.data.records
  total.value = res.data.total
}

function selectCategory(id) {
  query.categoryId = id
  load(1)
}

function clearKeyword() {
  query.keyword = null
  router.replace({ query: {} })
  load(1)
}

watch(() => route.query, (q) => {
  query.categoryId = q.categoryId ? Number(q.categoryId) : null
  query.keyword = q.keyword || null
  load(1)
})

onMounted(async () => {
  const res = await apiCategories()
  categories.value = res.data
  load()
})
</script>

<style scoped>
.filter-bar {
  margin-top: 16px;
}

.filter-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  padding: 8px 0;
}

.filter-row + .filter-row {
  border-top: 1px dashed #eee;
}

.label {
  color: #888;
  font-size: 14px;
  margin-right: 6px;
}

.keyword-tip {
  margin-left: 20px;
  font-size: 13px;
  color: #ff5000;
  display: flex;
  align-items: center;
  gap: 4px;
}

.product-grid {
  margin-top: 16px;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.subtitle {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.pager {
  margin: 28px 0;
  display: flex;
  justify-content: center;
}
</style>
