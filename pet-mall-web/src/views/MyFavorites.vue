<template>
  <div class="container">
    <div class="page-card" style="margin-top: 16px">
      <h2 style="margin-bottom: 16px">⭐ 我的收藏</h2>
      <div v-if="list.length" class="product-grid">
        <div v-for="f in list" :key="f.id" class="product-card" @click="$router.push(`/product/${f.productId}`)">
          <div class="img-wrap"><img :src="imgUrl(f.product?.mainImage)" /></div>
          <div class="info">
            <div class="name">{{ f.product?.name }}</div>
            <div class="bottom">
              <span class="price">{{ f.product?.price }}</span>
              <el-button link type="danger" size="small" @click.stop="remove(f)">取消收藏</el-button>
            </div>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无收藏商品">
        <el-button type="primary" round @click="$router.push('/products')">去逛逛</el-button>
      </el-empty>
      <div class="pager" v-if="total > 12">
        <el-pagination background layout="prev, pager, next, total" :total="total"
          :page-size="12" @current-change="load" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { apiFavPage, apiFavDelete } from '../api'
import { imgUrl } from '../api/request'

const list = ref([])
const total = ref(0)

async function load(page = 1) {
  const res = await apiFavPage({ page, size: 12 })
  list.value = res.data.records
  total.value = res.data.total
}

async function remove(f) {
  await apiFavDelete(f.id)
  ElMessage.success('已取消收藏')
  load()
}

onMounted(load)
</script>

<style scoped>
.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.pager {
  margin-top: 22px;
  display: flex;
  justify-content: center;
}
</style>
