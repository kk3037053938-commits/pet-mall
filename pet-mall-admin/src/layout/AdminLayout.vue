<template>
  <el-container class="admin-layout">
    <el-aside width="220px" class="aside">
      <div class="logo-box">
        <span class="logo-icon">🐾</span>
        <span class="logo-text">PetMall 后台</span>
      </div>
      <el-menu
        :default-active="$route.path"
        router
        background-color="#001529"
        text-color="#a6adb4"
        active-text-color="#fff"
        class="side-menu"
      >
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item>首页</el-breadcrumb-item>
          <el-breadcrumb-item>{{ $route.meta.title }}</el-breadcrumb-item>
        </el-breadcrumb>
        <div class="right">
          <el-avatar :size="30" :src="adminStore.user?.avatar" />
          <span class="nickname">{{ adminStore.user?.nickname }}</span>
          <el-button link type="danger" @click="logout">退出登录</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useAdminStore } from '../stores/admin'

const router = useRouter()
const adminStore = useAdminStore()

const menus = [
  { path: '/dashboard', title: '数据看板', icon: 'DataAnalysis' },
  { path: '/product', title: '商品管理', icon: 'Goods' },
  { path: '/category', title: '分类管理', icon: 'Menu' },
  { path: '/order', title: '订单管理', icon: 'List' },
  { path: '/user', title: '用户管理', icon: 'User' },
  { path: '/comment', title: '评价管理', icon: 'ChatDotSquare' },
  { path: '/coupon', title: '优惠券管理', icon: 'Ticket' },
  { path: '/banner', title: '轮播图管理', icon: 'Picture' },
  { path: '/notice', title: '公告管理', icon: 'Bell' }
]

function logout() {
  ElMessageBox.confirm('确定退出登录吗？', '提示', { type: 'warning' }).then(() => {
    adminStore.logout()
    router.push('/login')
  }).catch(() => {})
}
</script>

<style scoped>
.admin-layout {
  min-height: 100vh;
}

.aside {
  background: #001529;
}

.logo-box {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.logo-icon {
  font-size: 24px;
}

.logo-text {
  color: #fff;
  font-weight: 700;
  font-size: 16px;
}

.side-menu {
  border-right: none;
}

.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
}

.right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.nickname {
  font-size: 14px;
}

.main {
  padding: 16px;
}
</style>
