<!--
  【文件职责】管理员数据看板
  【路由】/admin/dashboard
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <div v-loading="loading">
    <div class="stat-grid">
      <div class="stat card" v-for="item in cards" :key="item.label">
        <div class="stat-icon" :style="{ background: item.color }">
          <el-icon :size="22"><component :is="item.icon" /></el-icon>
        </div>
        <div>
          <div class="stat-value">{{ item.value }}</div>
          <div class="stat-label">{{ item.label }}</div>
        </div>
      </div>
    </div>

    <div class="two-col">
      <div class="card block">
        <h3>待办事项</h3>
        <div class="todo" @click="$router.push('/admin/audits?tab=users')">
          <span>待审核用户</span><b>{{ stats.pendingUsers || 0 }}</b>
        </div>
        <div class="todo" @click="$router.push('/admin/audits?tab=applies')">
          <span>待审核商家入驻</span><b>{{ stats.pendingApplies || 0 }}</b>
        </div>
        <div class="todo" @click="$router.push('/admin/audits?tab=products')">
          <span>待审核商品</span><b>{{ stats.pendingProducts || 0 }}</b>
        </div>
        <div class="money-row">
          <div><span>累计成交额</span><b>¥{{ money(stats.gmv) }}</b></div>
          <div><span>平台服务费</span><b>¥{{ money(stats.platformFee) }}</b></div>
        </div>
      </div>

      <div class="card block">
        <div class="block-head">
          <h3>最近订单</h3>
          <el-button text type="primary" @click="$router.push('/admin/orders')">全部订单</el-button>
        </div>
        <el-table :data="orders" size="small">
          <el-table-column prop="orderNo" label="订单号" width="160" />
          <el-table-column prop="buyerName" label="买家" width="90" />
          <el-table-column label="金额" width="90">
            <template #default="{ row }">¥{{ money(row.payAmount) }}</template>
          </el-table-column>
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag size="small" :type="orderStatus(row.status).type">{{ orderStatus(row.status).text }}</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { getAdminOrders, getStats } from '../../api'
import { money, orderStatus } from '../../utils/format'

const stats = ref({})
const orders = ref([])
const loading = ref(false)

const cards = computed(() => [
  { label: '普通用户', value: stats.value.userCount || 0, icon: 'User', color: 'linear-gradient(135deg,#0f766e,#2dd4bf)' },
  { label: '入驻商家', value: stats.value.merchantCount || 0, icon: 'Shop', color: 'linear-gradient(135deg,#1d4ed8,#60a5fa)' },
  { label: '商品总数', value: stats.value.productCount || 0, icon: 'Goods', color: 'linear-gradient(135deg,#b45309,#fbbf24)' },
  { label: '订单总数', value: stats.value.orderCount || 0, icon: 'List', color: 'linear-gradient(135deg,#7c3aed,#c084fc)' },
  { label: '今日订单', value: stats.value.todayOrders || 0, icon: 'Timer', color: 'linear-gradient(135deg,#be123c,#fb7185)' }
])

onMounted(async () => {
  loading.value = true
  try {
    stats.value = await getStats()
    const data = await getAdminOrders({ page: 1, size: 5 })
    orders.value = data.records || []
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.stat-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 14px;
}

.stat {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 18px;
}

.stat-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
}

.stat-label {
  color: #94a3b8;
  font-size: 12px;
}

.two-col {
  display: grid;
  grid-template-columns: 1fr 1.4fr;
  gap: 16px;
  margin-top: 16px;
}

.block {
  padding: 20px 22px;
}

.block h3 {
  margin: 0 0 14px;
  font-size: 16px;
}

.block-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.todo {
  display: flex;
  justify-content: space-between;
  padding: 12px 14px;
  border-radius: 10px;
  background: #f8fafc;
  margin-bottom: 8px;
  cursor: pointer;
  font-size: 13px;
  color: #475569;
}

.todo:hover {
  background: #f0fdfa;
}

.todo b {
  color: var(--brand);
}

.money-row {
  display: flex;
  gap: 30px;
  margin-top: 18px;
  padding-top: 16px;
  border-top: 1px dashed #e2e8f0;
}

.money-row span {
  display: block;
  color: #94a3b8;
  font-size: 12px;
}

.money-row b {
  font-size: 19px;
  color: #0f172a;
}

@media (max-width: 1100px) {
  .stat-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .two-col {
    grid-template-columns: 1fr;
  }
}
</style>
