<template>
  <div>
    <!-- 概览卡片 -->
    <div class="stat-cards" v-if="overview">
      <div v-for="card in cards" :key="card.label" class="stat-card" :style="{ background: card.bg }">
        <div class="stat-info">
          <span class="stat-label">{{ card.label }}</span>
          <span class="stat-value">{{ card.value }}</span>
        </div>
        <span class="stat-icon">{{ card.icon }}</span>
      </div>
    </div>

    <!-- 图表区 -->
    <div class="chart-row">
      <div class="page-card chart-card">
        <div class="chart-head">
          <h3>销售额趋势</h3>
          <el-radio-group v-model="trendDays" size="small" @change="loadTrend">
            <el-radio-button :value="7">近7天</el-radio-button>
            <el-radio-button :value="30">近30天</el-radio-button>
          </el-radio-group>
        </div>
        <div ref="trendRef" class="chart"></div>
      </div>
      <div class="page-card chart-card small">
        <h3>分类销量占比</h3>
        <div ref="pieRef" class="chart"></div>
      </div>
    </div>

    <!-- 热销商品 -->
    <div class="page-card" style="margin-top: 16px">
      <h3 style="margin-bottom: 14px">热销商品 TOP5</h3>
      <el-table :data="hotProducts">
        <el-table-column label="商品" min-width="280">
          <template #default="{ row }">
            <div style="display: flex; align-items: center; gap: 10px">
              <img :src="imgUrl(row.mainImage)" style="width: 44px; height: 44px; border-radius: 6px; object-fit: cover" />
              <span>{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="价格" width="120">
          <template #default="{ row }">
            <span class="price-text">¥{{ row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="sales" label="销量" width="120" sortable />
        <el-table-column prop="stock" label="库存" width="120" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '在售' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { apiStatsOverview, apiSalesTrend, apiHotProducts, apiCategoryRatio } from '../api'
import { imgUrl } from '../api/request'

const overview = ref(null)
const hotProducts = ref([])
const trendDays = ref(7)
const trendRef = ref()
const pieRef = ref()
let trendChart = null
let pieChart = null

const cards = computed(() => {
  const o = overview.value || {}
  return [
    { label: '总销售额', value: `¥${Number(o.totalSales || 0).toFixed(2)}`, icon: '💰', bg: 'linear-gradient(135deg,#ff9f43,#ff6b81)' },
    { label: '今日销售额', value: `¥${Number(o.todaySales || 0).toFixed(2)}`, icon: '📈', bg: 'linear-gradient(135deg,#4b7bec,#45aaf2)' },
    { label: '订单总数', value: o.totalOrders ?? 0, icon: '📦', bg: 'linear-gradient(135deg,#20bf6b,#26de81)' },
    { label: '今日订单', value: o.todayOrders ?? 0, icon: '🛒', bg: 'linear-gradient(135deg,#a55eea,#8854d0)' },
    { label: '注册用户', value: o.userCount ?? 0, icon: '👥', bg: 'linear-gradient(135deg,#f7b731,#e1a937)' },
    { label: '待发货订单', value: o.pendingShip ?? 0, icon: '🚚', bg: 'linear-gradient(135deg,#eb3b5a,#fc5c65)' }
  ]
})

async function loadTrend() {
  const res = await apiSalesTrend(trendDays.value)
  const { dates, amounts } = res.data
  trendChart?.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 60, right: 20, top: 30, bottom: 30 },
    xAxis: { type: 'category', data: dates, boundaryGap: false },
    yAxis: { type: 'value', name: '销售额(元)' },
    series: [{
      type: 'line',
      data: amounts,
      smooth: true,
      areaStyle: { opacity: 0.25 },
      itemStyle: { color: '#ff6b81' },
      lineStyle: { width: 3 }
    }]
  })
}

async function loadPie() {
  const res = await apiCategoryRatio()
  pieChart?.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c}件 ({d}%)' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['42%', '68%'],
      center: ['50%', '44%'],
      data: res.data,
      label: { formatter: '{b}\n{d}%' }
    }]
  })
}

onMounted(async () => {
  trendChart = echarts.init(trendRef.value)
  pieChart = echarts.init(pieRef.value)
  const [o, hot] = await Promise.all([apiStatsOverview(), apiHotProducts()])
  overview.value = o.data
  hotProducts.value = hot.data
  loadTrend()
  loadPie()
  window.addEventListener('resize', resize)
})

function resize() {
  trendChart?.resize()
  pieChart?.resize()
}

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  trendChart?.dispose()
  pieChart?.dispose()
})
</script>

<style scoped>
.stat-cards {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 14px;
}

.stat-card {
  border-radius: 12px;
  padding: 18px;
  color: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.stat-label {
  font-size: 13px;
  opacity: 0.9;
}

.stat-value {
  font-size: 20px;
  font-weight: 700;
}

.stat-icon {
  font-size: 30px;
  opacity: 0.85;
}

.chart-row {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 16px;
  margin-top: 16px;
}

.chart-card .chart {
  height: 320px;
}

.chart-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}
</style>
