<!--
  【文件职责】我的订单
  【路由】/orders
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <div v-loading="loading">
    <div class="section-title">
      <h2>我的订单</h2>
      <span class="sub">共 {{ total }} 笔</span>
    </div>

    <el-tabs v-model="active" @tab-change="onTab">
      <el-tab-pane label="全部" name="all" />
      <el-tab-pane label="待收货" name="10" />
      <el-tab-pane label="已完成" name="20" />
      <el-tab-pane label="退货中" name="30" />
      <el-tab-pane label="已退货" name="40" />
    </el-tabs>

    <div v-if="orders.length" class="order-list">
      <div v-for="order in orders" :key="order.id" class="card order-card">
        <div class="order-head">
          <div class="left">
            <span class="no">订单号 {{ order.orderNo }}</span>
            <span class="time">{{ order.createTime }}</span>
          </div>
          <el-tag :type="orderStatus(order.status).type" effect="plain">{{ orderStatus(order.status).text }}</el-tag>
        </div>

        <div class="order-body" @click="$router.push(`/orders/${order.id}`)">
          <div v-for="item in order.items" :key="item.id" class="item-line">
            <img :src="item.productCover || fallbackImage" />
            <div class="item-info">
              <div class="name">{{ item.productName }}</div>
              <div class="shop">{{ order.merchantName }}</div>
            </div>
            <div class="qty">× {{ item.quantity }}</div>
            <div class="price-cell">¥{{ money(item.subtotal) }}</div>
          </div>
        </div>

        <div class="order-foot">
          <div class="amount">
            实付 <span class="price">¥{{ money(order.payAmount) }}</span>
            <span v-if="Number(order.pointsDeduct) > 0" class="points">积分抵扣 ¥{{ money(order.pointsDeduct) }}</span>
          </div>
          <div class="btns">
            <el-button size="small" @click="$router.push(`/orders/${order.id}`)">查看详情</el-button>
            <el-button v-if="order.status === 10" size="small" type="primary" @click="confirm(order)">
              确认收货
            </el-button>
            <el-button v-if="canReturn(order)" size="small" type="danger" plain @click="askReturn(order)">
              申请退货
            </el-button>
            <el-button v-if="order.status === 20" size="small" type="warning" plain
                       @click="$router.push(`/orders/${order.id}`)">
              去评价
            </el-button>
          </div>
        </div>
      </div>

      <div class="pager">
        <el-pagination background layout="prev, pager, next" :total="total" :page-size="size"
                       :current-page="page" @current-change="load" />
      </div>
    </div>

    <el-empty v-else-if="!loading" description="暂无订单" />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { confirmOrder, getOrders, requestReturn } from '../api'
import { fallbackImage, money, orderStatus } from '../utils/format'

const active = ref('all')
const orders = ref([])
const total = ref(0)
const page = ref(1)
const size = 6
const loading = ref(false)

// 按当前 Tab（全部/待收货/已完成/退货中）加载订单列表
async function load(current = page.value) {
  page.value = current
  loading.value = true
  try {
    const data = await getOrders({
      status: active.value === 'all' ? undefined : Number(active.value),
      page: page.value,
      size
    })
    orders.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function onTab() {
  load(1)
}

// 只有状态20且没超过 returnDeadline 才显示“申请退货”
function canReturn(order) {
  if (order.status !== 20 || !order.returnDeadline) return false
  return new Date(order.returnDeadline.replace(/-/g, '/')) > new Date()
}

// 确认收货：二次确认→调接口→刷新列表
async function confirm(order) {
  await ElMessageBox.confirm('确认已经收到商品？确认后货款将结算给商家。', '确认收货', { type: 'warning' })
  await confirmOrder(order.id)
  ElMessage.success('已确认收货，感谢使用淘学集市')
  load()
}

// 申请退货：弹框输入原因→调接口
async function askReturn(order) {
  const { value } = await ElMessageBox.prompt('请输入退货原因', '申请退货', {
    inputPattern: /\S+/,
    inputErrorMessage: '请填写退货原因'
  })
  await requestReturn(order.id, value)
  ElMessage.success('退货申请已提交，等待商家审核')
  load()
}

onMounted(load)
</script>

<style scoped>
.order-card {
  padding: 0;
  margin-bottom: 16px;
  overflow: hidden;
}

.order-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 20px;
  background: #f8fafc;
  border-bottom: 1px solid #eef2f1;
  font-size: 13px;
  color: #64748b;
}

.order-head .no {
  font-weight: 600;
  color: #334155;
  margin-right: 16px;
}

.order-body {
  padding: 6px 20px;
  cursor: pointer;
}

.item-line {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
}

.item-line img {
  width: 66px;
  height: 50px;
  object-fit: cover;
  border-radius: 8px;
}

.item-info {
  flex: 1;
}

.item-info .name {
  font-weight: 600;
}

.item-info .shop {
  color: #94a3b8;
  font-size: 12px;
  margin-top: 3px;
}

.qty {
  color: #64748b;
}

.price-cell {
  width: 90px;
  text-align: right;
  font-weight: 600;
}

.order-foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 20px;
  border-top: 1px dashed #eef2f1;
}

.amount {
  color: #64748b;
}

.amount .price {
  font-size: 20px;
  margin-left: 4px;
}

.points {
  margin-left: 10px;
  color: #16a34a;
  font-size: 12px;
}

.btns {
  display: flex;
  gap: 8px;
}
</style>
