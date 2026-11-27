<!--
  【文件职责】确认订单/结算
  【路由】/checkout
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <div v-loading="loading">
    <div class="section-title">
      <h2>确认订单</h2>
      <span class="sub">线下交易 · 资金托管 · 确认收货后结算</span>
    </div>

    <div class="checkout-grid">
      <div class="left">
        <div class="card block">
          <h3>商品清单</h3>
          <div v-for="item in items" :key="item.key" class="line">
            <img :src="item.coverImage || fallbackImage" />
            <div class="line-info">
              <div class="name">{{ item.name }}</div>
              <div class="shop">{{ item.shopName }}</div>
            </div>
            <div class="qty">× {{ item.quantity }}</div>
            <div class="subtotal">¥{{ money(item.price * item.quantity) }}</div>
          </div>
        </div>

        <div class="card block">
          <h3>交易信息</h3>
          <el-form label-width="90px">
            <el-form-item label="交易地点">
              <el-input v-model="tradePlace" placeholder="例如：图书馆一楼大厅" />
            </el-form-item>
            <el-form-item label="交易时间">
              <el-date-picker v-model="tradeTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss"
                              placeholder="选择约定时间" style="width: 100%" />
            </el-form-item>
            <el-form-item label="积分抵扣">
              <el-input-number v-model="usePoints" :min="0" :max="maxPoints" :step="100" />
              <span class="hint">可用 {{ maxPoints }} 积分，100 积分抵 1 元</span>
            </el-form-item>
          </el-form>
        </div>
      </div>

      <div class="right">
        <div class="card block summary">
          <h3>订单金额</h3>
          <div class="row"><span>商品总额</span><span>¥{{ money(total) }}</span></div>
          <div class="row"><span>积分抵扣</span><span class="deduct">- ¥{{ money(pointsDeduct) }}</span></div>
          <div class="row total"><span>实付金额</span><span class="price">¥{{ money(payAmount) }}</span></div>
          <div class="wallet-tip">
            钱包余额 ¥{{ money(wallet.balance) }}，积分 {{ walletPoints }}
            <el-button text type="primary" @click="$router.push('/wallet')">充值 / 明细</el-button>
          </div>
          <el-button type="primary" size="large" class="pay-btn" :loading="submitting" @click="submit">
            提交订单并支付
          </el-button>
          <div class="notice">提交后货款将由平台托管，确认收货后结算给商家。</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createOrder, getCart, getProduct, getWallet } from '../api'
import { fallbackImage, money } from '../utils/format'
import { useUserStore } from '../stores/user'
import { useCartStore } from '../stores/cart'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const items = ref([])
const wallet = ref({ balance: 0 })
const usePoints = ref(0)
const tradePlace = ref('图书馆一楼大厅')
const tradeTime = ref('')
const loading = ref(false)
const submitting = ref(false)

// 商品总额：单价 × 数量 累加
const total = computed(() => items.value.reduce((sum, item) => sum + item.price * item.quantity, 0))
const walletPoints = computed(() => userStore.user?.points || 0)
// 最多可用积分：不能超过订单金额×100，也不能超过用户积分，且按100取整
const maxPoints = computed(() => {
  const byAmount = Math.floor(total.value * 100)
  return Math.floor(Math.min(byAmount, walletPoints.value) / 100) * 100
})
// 积分抵扣金额：100积分=1元
const pointsDeduct = computed(() => usePoints.value / 100)
// 实付金额 = 商品总额 - 积分抵扣，最低0
const payAmount = computed(() => Math.max(total.value - pointsDeduct.value, 0))

function defaultTime() {
  const d = new Date(Date.now() + 86400000)
  d.setHours(12, 0, 0, 0)
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} 12:00:00`
}

// 准备结算商品：路由带 productId 是直接购买，带 ids 是购物车结算
async function load() {
  loading.value = true
  try {
    wallet.value = await getWallet()
    if (route.query.productId) {
      const product = await getProduct(route.query.productId)
      items.value = [{
        key: 'p' + product.id,
        productId: product.id,
        name: product.name,
        coverImage: product.coverImage,
        price: Number(product.price),
        quantity: Number(route.query.quantity || 1),
        shopName: product.shopName
      }]
    } else {
      const ids = String(route.query.ids || '').split(',').filter(Boolean).map(Number)
      const cart = await getCart()
      items.value = cart.filter((row) => ids.includes(row.id)).map((row) => ({
        key: 'c' + row.id,
        cartId: row.id,
        productId: row.productId,
        name: row.productName,
        coverImage: row.coverImage,
        price: Number(row.price),
        quantity: row.quantity,
        shopName: row.shopName
      }))
    }
    if (!items.value.length) {
      ElMessage.warning('没有可结算的商品')
      router.replace('/cart')
    }
  } finally {
    loading.value = false
  }
}

// 提交订单：拼参数→调用下单接口→刷新购物车角标→跳到订单页
async function submit() {
  if (!tradePlace.value.trim()) {
    ElMessage.warning('请填写交易地点')
    return
  }
  submitting.value = true
  try {
    const payload = {
      // 交易地点、时间、积分是后端需要的三个关键参数
      tradePlace: tradePlace.value,
      tradeTime: tradeTime.value || undefined,
      usePoints: usePoints.value
    }
    if (route.query.productId) {
      payload.productId = Number(route.query.productId)
      payload.quantity = Number(route.query.quantity || 1)
    } else {
      payload.cartItemIds = items.value.map((item) => item.cartId)
    }
    await createOrder(payload)
    ElMessage.success('下单成功，货款已进入平台托管')
    cartStore.refresh()
    router.replace('/orders')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  tradeTime.value = defaultTime()
  load()
})
</script>

<style scoped>
.checkout-grid {
  display: grid;
  grid-template-columns: 1.5fr 1fr;
  gap: 20px;
  align-items: start;
}

.block {
  padding: 20px 22px;
  margin-bottom: 18px;
}

.block h3 {
  margin: 0 0 16px;
  font-size: 17px;
}

.line {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px dashed #eef2f1;
}

.line img {
  width: 66px;
  height: 50px;
  object-fit: cover;
  border-radius: 8px;
}

.line-info {
  flex: 1;
}

.line-info .name {
  font-weight: 600;
}

.line-info .shop {
  color: #94a3b8;
  font-size: 12px;
}

.qty {
  color: #64748b;
}

.subtotal {
  width: 90px;
  text-align: right;
  font-weight: 600;
}

.hint {
  color: #94a3b8;
  font-size: 12px;
  margin-left: 10px;
}

.summary {
  position: sticky;
  top: 92px;
}

.row {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  color: #475569;
}

.deduct {
  color: #16a34a;
}

.row.total {
  border-top: 1px dashed #e2e8f0;
  margin-top: 8px;
  padding-top: 16px;
  font-size: 16px;
}

.row.total .price {
  font-size: 28px;
}

.wallet-tip {
  background: #f0fdfa;
  border-radius: 10px;
  padding: 10px 12px;
  font-size: 12px;
  color: #0f766e;
  margin-top: 10px;
}

.pay-btn {
  width: 100%;
  margin-top: 16px;
}

.notice {
  color: #94a3b8;
  font-size: 12px;
  margin-top: 10px;
  line-height: 1.7;
}

@media (max-width: 900px) {
  .checkout-grid {
    grid-template-columns: 1fr;
  }
}
</style>
