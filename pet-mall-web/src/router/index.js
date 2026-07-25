import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    component: () => import('../layout/MainLayout.vue'),
    children: [
      { path: '', name: 'Home', component: () => import('../views/Home.vue'), meta: { title: '首页' } },
      { path: 'products', name: 'ProductList', component: () => import('../views/ProductList.vue'), meta: { title: '全部商品' } },
      { path: 'product/:id', name: 'ProductDetail', component: () => import('../views/ProductDetail.vue'), meta: { title: '商品详情' } },
      { path: 'coupon', name: 'CouponCenter', component: () => import('../views/CouponCenter.vue'), meta: { title: '领券中心' } },
      { path: 'cart', name: 'Cart', component: () => import('../views/Cart.vue'), meta: { title: '购物车', auth: true } },
      { path: 'order/confirm', name: 'OrderConfirm', component: () => import('../views/OrderConfirm.vue'), meta: { title: '确认订单', auth: true } },
      { path: 'order/pay/:orderNo', name: 'OrderPay', component: () => import('../views/OrderPay.vue'), meta: { title: '订单支付', auth: true } },
      { path: 'my', name: 'UserCenter', component: () => import('../views/UserCenter.vue'), meta: { title: '个人中心', auth: true } },
      { path: 'my/orders', name: 'MyOrders', component: () => import('../views/MyOrders.vue'), meta: { title: '我的订单', auth: true } },
      { path: 'my/favorites', name: 'MyFavorites', component: () => import('../views/MyFavorites.vue'), meta: { title: '我的收藏', auth: true } }
    ]
  },
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue'), meta: { title: '登录' } },
  { path: '/register', name: 'Register', component: () => import('../views/Register.vue'), meta: { title: '注册' } }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to) => {
  document.title = (to.meta.title ? to.meta.title + ' - ' : '') + 'PetMall 宠物商城'
  if (to.meta.auth && !localStorage.getItem('pet_token')) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
})

export default router
