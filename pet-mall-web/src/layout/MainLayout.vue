<template>
  <div class="layout">
    <header class="header">
      <div class="container header-inner">
        <router-link to="/" class="logo">
          <span class="logo-icon">🐾</span>
          <span class="logo-text">PetMall 宠物商城</span>
        </router-link>

        <div class="search-box">
          <el-input
            v-model="keyword"
            placeholder="搜索商品，如：猫粮 / 冻干"
            size="large"
            @keyup.enter="doSearch"
          >
            <template #append>
              <el-button @click="doSearch"><el-icon><Search /></el-icon></el-button>
            </template>
          </el-input>
        </div>

        <div class="actions">
          <router-link to="/coupon" class="action-item">
            <el-icon :size="20"><Ticket /></el-icon>
            <span>领券中心</span>
          </router-link>
          <router-link to="/cart" class="action-item">
            <el-badge :value="userStore.cartCount" :hidden="!userStore.cartCount" :max="99">
              <el-icon :size="20"><ShoppingCart /></el-icon>
            </el-badge>
            <span>购物车</span>
          </router-link>
          <template v-if="userStore.isLogin">
            <el-dropdown @command="onCommand">
              <span class="action-item user-entry">
                <el-avatar :size="28" :src="imgUrl(userStore.user?.avatar)" />
                <span>{{ userStore.user?.nickname }}</span>
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="my">个人中心</el-dropdown-item>
                  <el-dropdown-item command="orders">我的订单</el-dropdown-item>
                  <el-dropdown-item command="favorites">我的收藏</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <router-link to="/login" class="action-item"><span>登录</span></router-link>
            <router-link to="/register" class="reg-link">注册</router-link>
          </template>
        </div>
      </div>
    </header>

    <main class="main">
      <router-view />
    </main>

    <footer class="footer">
      <div class="container">
        <p>🐾 PetMall 宠物商城 · 用心呵护每一位毛孩子</p>
        <p class="text-gray">基于 Spring Boot 3 + Vue 3 构建 · 仅供学习交流使用</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '../stores/user'
import { apiCartList } from '../api'
import { imgUrl } from '../api/request'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const keyword = ref(route.query.keyword || '')

function doSearch() {
  router.push({ path: '/products', query: keyword.value ? { keyword: keyword.value } : {} })
}

async function refreshCartCount() {
  if (!userStore.isLogin) return
  try {
    const res = await apiCartList()
    userStore.cartCount = res.data.reduce((sum, i) => sum + i.quantity, 0)
  } catch (e) { /* ignore */ }
}

function onCommand(cmd) {
  if (cmd === 'logout') {
    ElMessageBox.confirm('确定退出登录吗？', '提示', { type: 'warning' }).then(() => {
      userStore.logout()
      router.push('/')
    }).catch(() => {})
  } else if (cmd === 'my') {
    router.push('/my')
  } else if (cmd === 'orders') {
    router.push('/my/orders')
  } else if (cmd === 'favorites') {
    router.push('/my/favorites')
  }
}

onMounted(refreshCartCount)
</script>

<style scoped>
.layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: #fff;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.06);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-inner {
  height: 68px;
  display: flex;
  align-items: center;
  gap: 30px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.logo-icon {
  font-size: 30px;
}

.logo-text {
  font-size: 20px;
  font-weight: 700;
  background: linear-gradient(90deg, #ff9f43, #ff6b81);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.search-box {
  flex: 1;
  max-width: 480px;
}

.actions {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 22px;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 14px;
  color: #555;
  cursor: pointer;
}

.action-item:hover {
  color: #ff5000;
}

.reg-link {
  font-size: 14px;
  color: #ff5000;
}

.user-entry {
  outline: none;
}

.main {
  flex: 1;
  padding-bottom: 40px;
}

.footer {
  background: #fff;
  border-top: 1px solid #eee;
  padding: 28px 0;
  text-align: center;
  font-size: 14px;
  color: #666;
}

.footer p {
  margin: 4px 0;
}
</style>
