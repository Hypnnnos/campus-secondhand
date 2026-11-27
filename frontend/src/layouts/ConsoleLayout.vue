<!--
  【文件职责】控制台布局：商家/管理后台侧边栏
  【路由】全局
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <el-container class="console">
    <el-aside width="228px" class="aside">
      <div class="brand">
        <span class="logo">淘</span>
        <div>
          <b>{{ userStore.isAdmin ? '管理后台' : '商家中心' }}</b>
          <small>淘学集市</small>
        </div>
      </div>
      <el-menu :default-active="route.path" router class="menu" background-color="transparent"
               text-color="#cbd5e1" active-text-color="#5eead4">
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-menu>
      <div class="aside-foot">软件开发实践 · 2026</div>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="title">{{ route.meta.title || '控制台' }}</div>
        <div class="right">
          <el-button text @click="router.push('/')">
            <el-icon><HomeFilled /></el-icon> 返回商城
          </el-button>
          <el-dropdown @command="onCommand">
            <span class="user-entry">
              <el-avatar :size="30">{{ (userStore.user?.realName || 'U').slice(0, 1) }}</el-avatar>
              <span>{{ userStore.user?.realName || userStore.user?.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowDown, HomeFilled } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const adminMenus = [
  { path: '/admin/dashboard', title: '数据看板', icon: 'DataLine' },
  { path: '/admin/users', title: '用户管理', icon: 'User' },
  { path: '/admin/audits', title: '审核中心', icon: 'Checked' },
  { path: '/admin/orders', title: '订单管理', icon: 'List' },
  { path: '/admin/settings', title: '基础配置', icon: 'Setting' },
  { path: '/admin/blacklist', title: '黑名单', icon: 'CircleClose' },
  { path: '/admin/logs', title: '操作日志', icon: 'Document' }
]

const merchantMenus = [
  { path: '/merchant/products', title: '商品管理', icon: 'Goods' },
  { path: '/merchant/orders', title: '订单管理', icon: 'List' },
  { path: '/merchant/reviews', title: '评价管理', icon: 'Star' },
  { path: '/wallet', title: '我的钱包', icon: 'Wallet' },
  { path: '/merchant/blacklist', title: '黑名单', icon: 'CircleClose' }
]

const menus = computed(() => (userStore.isAdmin ? adminMenus : merchantMenus))

function onCommand(command) {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  } else {
    router.push('/profile')
  }
}
</script>

<style scoped>
.console {
  min-height: 100vh;
}

.aside {
  background: #0f172a;
  color: #e2e8f0;
  display: flex;
  flex-direction: column;
  padding: 18px 12px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 10px 22px;
}

.logo {
  width: 38px;
  height: 38px;
  border-radius: 11px;
  background: linear-gradient(135deg, #0f766e, #2dd4bf);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 19px;
  color: #fff;
}

.brand b {
  display: block;
  font-size: 15px;
}

.brand small {
  color: #64748b;
  font-size: 11px;
}

.menu {
  border-right: none;
  flex: 1;
}

.menu :deep(.el-menu-item) {
  border-radius: 10px;
  margin: 4px 0;
}

.menu :deep(.el-menu-item.is-active) {
  background: rgba(45, 212, 191, 0.14);
}

.aside-foot {
  color: #475569;
  font-size: 11px;
  text-align: center;
  padding-top: 16px;
}

.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #e5ebe9;
  height: 64px;
}

.title {
  font-size: 18px;
  font-weight: 600;
}

.right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-entry {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.main {
  background: #f6f8f7;
  padding: 22px;
}
</style>
