import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue'), meta: { title: '管理员登录' } },
  {
    path: '/',
    component: () => import('../layout/AdminLayout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '数据看板', icon: 'DataAnalysis' } },
      { path: 'product', component: () => import('../views/ProductManage.vue'), meta: { title: '商品管理', icon: 'Goods' } },
      { path: 'category', component: () => import('../views/CategoryManage.vue'), meta: { title: '分类管理', icon: 'Menu' } },
      { path: 'order', component: () => import('../views/OrderManage.vue'), meta: { title: '订单管理', icon: 'List' } },
      { path: 'user', component: () => import('../views/UserManage.vue'), meta: { title: '用户管理', icon: 'User' } },
      { path: 'comment', component: () => import('../views/CommentManage.vue'), meta: { title: '评价管理', icon: 'ChatDotSquare' } },
      { path: 'coupon', component: () => import('../views/CouponManage.vue'), meta: { title: '优惠券管理', icon: 'Ticket' } },
      { path: 'banner', component: () => import('../views/BannerManage.vue'), meta: { title: '轮播图管理', icon: 'Picture' } },
      { path: 'notice', component: () => import('../views/NoticeManage.vue'), meta: { title: '公告管理', icon: 'Bell' } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  document.title = (to.meta.title ? to.meta.title + ' - ' : '') + 'PetMall 后台管理'
  if (to.path !== '/login' && !localStorage.getItem('admin_token')) {
    return { path: '/login' }
  }
})

export default router
