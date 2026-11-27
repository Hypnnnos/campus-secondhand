<!--
  【文件职责】订单详情
  【路由】/orders/:id
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <div v-loading="loading">
    <div v-if="order.id" class="card detail">
      <div class="detail-head">
        <div>
          <el-tag :type="orderStatus(order.status).type" effect="dark" size="large">
            {{ orderStatus(order.status).text }}
          </el-tag>
          <h2>{{ statusTitle }}</h2>
          <div class="muted">订单号：{{ order.orderNo }}</div>
        </div>
        <div class="head-actions">
          <el-button v-if="isBuyer && order.status === 10" type="primary" @click="confirm">确认收货</el-button>
          <el-button v-if="isBuyer && canReturn" type="danger" plain @click="askReturn">申请退货</el-button>
          <el-button v-if="(isBuyer || isMerchant) && order.status === 20" type="warning" plain @click="openReview">
            评价本单
          </el-button>
          <el-button v-if="isMerchant" type="danger" plain @click="blacklistBuyer">拉黑买家</el-button>
        </div>
      </div>

      <el-alert v-if="order.status === 10" type="info" :closable="false" class="alert"
                :title="`货款由平台托管，${order.autoConfirmTime} 将自动确认收货`" />
      <el-alert v-if="order.status === 30" type="warning" :closable="false" class="alert"
                :title="`退货申请：${order.returnReason || '未填写原因'}，等待商家审核`" />
      <el-alert v-if="order.status === 40" type="success" :closable="false" class="alert"
                title="退货已完成，货款已退回买家钱包" />

      <div class="block">
        <h3>商品信息</h3>
        <div v-for="item in order.items" :key="item.id" class="item-line">
          <img :src="item.productCover || fallbackImage" />
          <div class="item-info">
            <div class="name">{{ item.productName }}</div>
            <div class="muted">单价 ¥{{ money(item.price) }}</div>
          </div>
          <div class="qty">× {{ item.quantity }}</div>
          <div class="subtotal">¥{{ money(item.subtotal) }}</div>
        </div>
      </div>

      <div class="block grid">
        <div>
          <h3>交易信息</h3>
          <div class="kv"><span>买家</span><b>{{ order.buyerName }}</b></div>
          <div class="kv"><span>买家ID</span><b>{{ order.buyerId }}</b></div>
          <div class="kv"><span>商家</span><b>{{ order.merchantName }}</b></div>
          <div class="kv"><span>交易时间</span><b>{{ order.tradeTime || '未约定' }}</b></div>
          <div class="kv"><span>交易地点</span><b>{{ order.tradePlace || '未约定' }}</b></div>
          <div class="kv"><span>下单时间</span><b>{{ order.createTime }}</b></div>
          <div v-if="order.confirmTime" class="kv"><span>确认收货</span><b>{{ order.confirmTime }}</b></div>
        </div>
        <div>
          <h3>金额明细</h3>
          <div class="kv"><span>商品总额</span><b>¥{{ money(order.totalAmount) }}</b></div>
          <div class="kv"><span>积分抵扣</span><b class="green">- ¥{{ money(order.pointsDeduct) }}</b></div>
          <div class="kv"><span>实付金额</span><b class="price">¥{{ money(order.payAmount) }}</b></div>
          <div v-if="isMerchant || isAdmin" class="kv"><span>平台费率</span><b>{{ (Number(order.feeRate) * 100).toFixed(2) }}%</b></div>
          <div v-if="isMerchant || isAdmin" class="kv"><span>平台服务费</span><b>¥{{ money(order.feeAmount) }}</b></div>
          <div v-if="isMerchant || isAdmin" class="kv"><span>预计结算</span><b class="price">¥{{ money(order.settleAmount) }}</b></div>
        </div>
      </div>
    </div>

    <el-dialog v-model="reviewVisible" title="评价本单" width="460px">
      <el-form label-width="70px">
        <el-form-item label="类型">
          <el-radio-group v-model="reviewForm.type">
            <el-radio v-if="isBuyer" value="PRODUCT">商品评价</el-radio>
            <el-radio v-if="isBuyer" value="MERCHANT">商家服务</el-radio>
            <el-radio v-if="isMerchant" value="BUYER">买家评价</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="星级">
          <el-rate v-model="reviewForm.rating" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="reviewForm.content" type="textarea" :rows="4" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReview">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addMerchantBlacklist, confirmOrder, createReview, getOrder, requestReturn } from '../api'
import { fallbackImage, money, orderStatus } from '../utils/format'
import { useUserStore } from '../stores/user'

const route = useRoute()
const userStore = useUserStore()
const order = ref({})
const loading = ref(false)
const reviewVisible = ref(false)
const reviewForm = reactive({ type: 'PRODUCT', rating: 5, content: '' })

// 判断当前登录人在这笔订单里的身份，决定显示“确认收货/退货/评价”哪些按钮
const isBuyer = computed(() => order.value.buyerId === userStore.user?.id)
const isMerchant = computed(() => order.value.merchantId === userStore.user?.id)
const isAdmin = computed(() => userStore.user?.role === 'ADMIN')
// 只有状态20（已确认收货）且没超过 returnDeadline（24小时）才能退货
const canReturn = computed(() => {
  if (order.value.status !== 20 || !order.value.returnDeadline) return false
  return new Date(String(order.value.returnDeadline).replace(/-/g, '/')) > new Date()
})
// 订单状态对应的中文标题
const statusTitle = computed(() => ({
  10: '等待确认收货',
  20: '交易已完成',
  30: '退货审核中',
  40: '已退货退款',
  50: '订单已取消'
}[order.value.status] || ''))

// 查订单详情；商家登录时，默认评价类型是 BUYER（商家评买家）
async function load() {
  loading.value = true
  try {
    order.value = await getOrder(route.params.id)
    reviewForm.type = isMerchant.value ? 'BUYER' : 'PRODUCT'
  } finally {
    loading.value = false
  }
}

// 买家确认收货：二次确认后调接口，订单状态变20
async function confirm() {
  await ElMessageBox.confirm('确认已经收到商品？确认后货款将结算给商家。', '确认收货', { type: 'warning' })
  await confirmOrder(order.value.id)
  ElMessage.success('已确认收货')
  load()
}

// 买家申请退货：弹框输入原因，调退货接口
async function askReturn() {
  const { value } = await ElMessageBox.prompt('请输入退货原因', '申请退货', {
    inputPattern: /\S+/,
    inputErrorMessage: '请填写退货原因'
  })
  await requestReturn(order.value.id, value)
  ElMessage.success('退货申请已提交')
  load()
}

function openReview() {
  reviewVisible.value = true
}

// 提交评价：商品评价/商家服务/买家评价由 type 区分
// 商家拉黑买家：订单详情里直接操作，不用手动抄买家ID
async function blacklistBuyer() {
  await ElMessageBox.confirm(
    `确定拉黑买家 ${order.value.buyerName}（ID ${order.value.buyerId}）？`,
    '拉黑买家',
    { type: 'warning' }
  )
  await addMerchantBlacklist({ userId: order.value.buyerId, reason: '订单纠纷' })
  ElMessage.success('已拉黑该买家')
}

async function submitReview() {
  await createReview({
    orderId: order.value.id,
    type: reviewForm.type,
    rating: reviewForm.rating,
    content: reviewForm.content
  })
  ElMessage.success('评价成功')
  reviewVisible.value = false
  load()
}

onMounted(load)
</script>

<style scoped>
.detail {
  padding: 26px 30px;
}

.detail-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 20px;
}

.detail-head h2 {
  margin: 14px 0 6px;
}

.head-actions {
  display: flex;
  gap: 10px;
}

.alert {
  margin: 18px 0;
}

.block {
  border-top: 1px dashed #e2e8f0;
  padding-top: 18px;
  margin-top: 18px;
}

.block h3 {
  margin: 0 0 14px;
  font-size: 16px;
}

.item-line {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
}

.item-line img {
  width: 72px;
  height: 54px;
  object-fit: cover;
  border-radius: 8px;
}

.item-info {
  flex: 1;
}

.item-info .name {
  font-weight: 600;
}

.qty {
  color: #64748b;
}

.subtotal {
  width: 100px;
  text-align: right;
  font-weight: 600;
}

.grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 40px;
}

.kv {
  display: flex;
  justify-content: space-between;
  padding: 7px 0;
  font-size: 13px;
  color: #64748b;
}

.kv b {
  color: #1f2937;
}

.green {
  color: #16a34a !important;
}

.price {
  color: #dc2626;
  font-size: 16px;
}

@media (max-width: 900px) {
  .grid {
    grid-template-columns: 1fr;
    gap: 10px;
  }
  .detail-head {
    flex-direction: column;
  }
}
</style>
