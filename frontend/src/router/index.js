/**
 * 【文件职责】路由表与权限守卫：页面路径、角色入口、登录校验
 * 【学习提示】重点看导出的函数、请求参数和错误处理。
 */
import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

// 路由表：/ 是商城布局，/merchant 和 /admin 是控制台布局
const routes = [
  {
    path: '/',
    component: () => import('../layouts/Layout.vue'),
    children: [
      { path: '', name: 'home', component: () => import('../views/Home.vue') },
      { path: 'products', name: 'products', component: () => import('../views/ProductList.vue') },
      { path: 'products/:id', name: 'productDetail', component: () => import('../views/ProductDetail.vue') },
      { path: 'shops/:id', name: 'shop', component: () => import('../views/Shop.vue') },
      { path: 'cart', name: 'cart', component: () => import('../views/Cart.vue'), meta: { auth: true } },
      { path: 'checkout', name: 'checkout', component: () => import('../views/Checkout.vue'), meta: { auth: true } },
      { path: 'orders', name: 'orders', component: () => import('../views/Orders.vue'), meta: { auth: true } },
      { path: 'orders/:id', name: 'orderDetail', component: () => import('../views/OrderDetail.vue'), meta: { auth: true } },
      { path: 'wallet', name: 'wallet', component: () => import('../views/Wallet.vue'), meta: { auth: true } },
      { path: 'profile', name: 'profile', component: () => import('../views/Profile.vue'), meta: { auth: true } }
    ]
  },
  { path: '/login', name: 'login', component: () => import('../views/Login.vue') },
  {
    path: '/merchant',
    component: () => import('../layouts/ConsoleLayout.vue'),
    // meta.auth 要求登录，meta.role 要求商家角色
    meta: { auth: true, role: 'MERCHANT' },
    children: [
      { path: '', redirect: '/merchant/products' },
      { path: 'products', name: 'merchantProducts', component: () => import('../views/merchant/MerchantProducts.vue'), meta: { title: '商品管理' } },
      { path: 'orders', name: 'merchantOrders', component: () => import('../views/merchant/MerchantOrders.vue'), meta: { title: '订单管理' } },
      { path: 'reviews', name: 'merchantReviews', component: () => import('../views/merchant/MerchantReviews.vue'), meta: { title: '评价管理' } },
      { path: 'blacklist', name: 'merchantBlacklist', component: () => import('../views/merchant/MerchantBlacklist.vue'), meta: { title: '黑名单' } }
    ]
  },
  {
    path: '/admin',
    component: () => import('../layouts/ConsoleLayout.vue'),
    // 管理员后台，普通用户进不来
    meta: { auth: true, role: 'ADMIN' },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', name: 'adminDashboard', component: () => import('../views/admin/AdminDashboard.vue'), meta: { title: '数据看板' } },
      { path: 'users', name: 'adminUsers', component: () => import('../views/admin/AdminUsers.vue'), meta: { title: '用户管理' } },
      { path: 'audits', name: 'adminAudits', component: () => import('../views/admin/AdminAudits.vue'), meta: { title: '审核中心' } },
      { path: 'orders', name: 'adminOrders', component: () => import('../views/admin/AdminOrders.vue'), meta: { title: '订单管理' } },
      { path: 'settings', name: 'adminSettings', component: () => import('../views/admin/AdminSettings.vue'), meta: { title: '基础配置' } },
      { path: 'blacklist', name: 'adminBlacklist', component: () => import('../views/admin/AdminBlacklist.vue'), meta: { title: '黑名单' } },
      { path: 'logs', name: 'adminLogs', component: () => import('../views/admin/AdminLogs.vue'), meta: { title: '操作日志' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

// 全局前置守卫：没登录跳登录页；角色不对回首页
router.beforeEach((to) => {
  const store = useUserStore()
  if (to.meta.auth && !store.isLogin) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.role && store.role !== to.meta.role) {
    return '/'
  }
  return true
})

export default router
