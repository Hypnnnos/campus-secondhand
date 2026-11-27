<!--
  【文件职责】商城布局：顶部导航、搜索、用户菜单、页脚
  【路由】全局
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <div class="layout">
    <header class="topbar">
      <div class="container bar">
        <router-link to="/" class="brand">
          <span class="logo">淘</span>
          <span class="brand-text">
            <b>淘学集市</b>
            <small>校园二手交易平台</small>
          </span>
        </router-link>

        <div class="search">
          <el-input
            v-model="keyword"
            placeholder="搜索教材、数码、运动装备..."
            clearable
            @keyup.enter="doSearch"
          >
            <template #append>
              <el-button :icon="Search" @click="doSearch" />
            </template>
          </el-input>
        </div>

        <nav class="nav">
          <router-link to="/" :class="{ active: route.path === '/' }">首页</router-link>
          <router-link to="/products" :class="{ active: route.path.startsWith('/products') }">全部商品</router-link>
        </nav>

        <div class="actions">
          <router-link to="/cart" class="cart-link">
            <el-badge :value="cartStore.count" :hidden="!cartStore.count">
              <el-icon :size="22"><ShoppingCart /></el-icon>
            </el-badge>
            <span>购物车</span>
          </router-link>

          <el-dropdown v-if="userStore.isLogin && userStore.user" @command="onCommand">
            <span class="user-entry">
              <el-avatar :size="30" :src="userStore.user.avatar">
                {{ (userStore.user.realName || userStore.user.username || 'U').slice(0, 1) }}
              </el-avatar>
              <span class="uname">{{ userStore.user.realName || userStore.user.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="orders">我的订单</el-dropdown-item>
                <el-dropdown-item command="wallet">我的钱包</el-dropdown-item>
                <el-dropdown-item v-if="userStore.isMerchant" command="merchant" divided>商家中心</el-dropdown-item>
                <el-dropdown-item v-if="userStore.isAdmin" command="admin" divided>管理后台</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>

          <el-button v-else type="primary" round @click="router.push('/login')">登录 / 注册</el-button>
        </div>
      </div>
    </header>

    <main class="container page">
      <router-view />
    </main>

    <footer class="footer">
      <div class="container footer-inner">
        <div>
          <b>淘学集市</b> · 让闲置在校园里流动起来
        </div>
        <div>软件开发实践课程项目 · Spring Boot + Vue3 + MyBatis-Plus + MySQL</div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowDown, Search, ShoppingCart } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { useCartStore } from '../stores/cart'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()
const keyword = ref(route.query.keyword || '')

function doSearch() {
  router.push({ path: '/products', query: { keyword: keyword.value || undefined } })
}

function onCommand(command) {
  if (command === 'logout') {
    userStore.logout()
    cartStore.clear()
    router.push('/')
    return
  }
  if (command === 'merchant') {
    router.push('/merchant/products')
    return
  }
  if (command === 'admin') {
    router.push('/admin/dashboard')
    return
  }
  router.push('/' + command)
}

onMounted(async () => {
  if (userStore.isLogin) {
    await userStore.loadProfile().catch(() => {})
    cartStore.refresh()
  }
})
</script>

<style scoped>
.layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.topbar {
  position: sticky;
  top: 0;
  z-index: 30;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid #e5ebe9;
}

.bar {
  height: 72px;
  display: flex;
  align-items: center;
  gap: 22px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.logo {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: linear-gradient(135deg, #0f766e, #14b8a6);
  color: #fff;
  font-weight: 700;
  font-size: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 6px 14px rgba(15, 118, 110, 0.28);
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.15;
}

.brand-text b {
  font-size: 18px;
  letter-spacing: 1px;
}

.brand-text small {
  color: #94a3b8;
  font-size: 11px;
}

.search {
  flex: 1;
  max-width: 420px;
}

.nav {
  display: flex;
  gap: 20px;
  font-size: 15px;
  color: #475569;
}

.nav a {
  padding: 6px 0;
  border-bottom: 2px solid transparent;
}

.nav a.active {
  color: var(--brand);
  border-color: var(--brand);
  font-weight: 600;
}

.actions {
  display: flex;
  align-items: center;
  gap: 18px;
  margin-left: auto;
}

.cart-link {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #475569;
}

.cart-link:hover {
  color: var(--brand);
}

.user-entry {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #334155;
}

.uname {
  max-width: 90px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.footer {
  background: #0f172a;
  color: #94a3b8;
  font-size: 13px;
  padding: 26px 0;
}

.footer-inner {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}

@media (max-width: 860px) {
  .nav,
  .brand-text small,
  .uname {
    display: none;
  }
  .search {
    max-width: none;
  }
}
</style>
