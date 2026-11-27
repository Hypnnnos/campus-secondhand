<!--
  【文件职责】商品详情
  【路由】/products/:id
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <div v-loading="loading" class="detail-page">
    <template v-if="product.id">
      <div class="main card">
        <div class="gallery">
          <el-image :src="mainImage || fallbackImage" fit="cover" class="main-img" :preview-src-list="gallery" />
          <div class="thumbs">
            <img v-for="(img, index) in gallery" :key="index" :src="img"
                 :class="{ active: mainImage === img }" @click="mainImage = img" />
          </div>
        </div>

        <div class="info">
          <div class="tags">
            <el-tag type="success" effect="plain">{{ product.conditionLevel }}</el-tag>
            <el-tag v-if="product.negotiable" type="warning" effect="plain">可议价</el-tag>
            <el-tag effect="plain">{{ product.categoryName }}</el-tag>
            <el-tag v-if="product.status !== 1" type="danger">{{ productStatus(product.status).text }}</el-tag>
          </div>
          <h1>{{ product.name }}</h1>
          <div class="price-box">
            <span class="now">¥{{ money(product.price) }}</span>
            <span class="origin">原价 ¥{{ money(product.originalPrice) }}</span>
          </div>
          <div class="stats">
            <span>库存 <b>{{ product.stock }}</b></span>
            <span>已售 <b>{{ product.sales }}</b></span>
            <span>好评率 <b>{{ Number(product.goodRate || 0).toFixed(1) }}%</b></span>
            <span>{{ product.size || '—' }}</span>
          </div>

          <div class="buy-row">
            <span class="label">数量</span>
            <el-input-number v-model="quantity" :min="1" :max="Math.max(product.stock, 1)" />
            <span class="hint">库存 {{ product.stock }} 件</span>
          </div>

          <div class="actions">
            <el-button size="large" :icon="ShoppingCart" :disabled="product.status !== 1" @click="addToCart">
              加入购物车
            </el-button>
            <el-button size="large" type="primary" :disabled="product.status !== 1" @click="buyNow">
              立即购买
            </el-button>
          </div>

          <div class="shop-card" @click="$router.push(`/shops/${product.merchantId}`)">
            <el-avatar :size="44">{{ (product.shopName || '店').slice(0, 1) }}</el-avatar>
            <div class="shop-info">
              <b>{{ product.shopName }}</b>
              <span>
                商家等级 Lv.{{ product.merchantLevel }} · 好评率 {{ shopRate }}%
              </span>
            </div>
            <el-button text type="primary">进入店铺 →</el-button>
          </div>
        </div>
      </div>

      <div class="grid-2">
        <div class="card block">
          <h3>商品描述</h3>
          <p class="desc">{{ product.description || '卖家很懒，没有填写描述。' }}</p>
        </div>
        <div class="card block">
          <h3>交易说明</h3>
          <ul class="tips">
            <li>下单后货款进入平台托管，确认收货后结算给商家。</li>
            <li>请在约定时间、地点完成线下交易。</li>
            <li>收货后 24 小时内可申请退货，逾期不可退。</li>
          </ul>
        </div>
      </div>

      <div class="card block">
        <div class="review-head">
          <h3>商品评价（{{ reviews.length }}）</h3>
          <el-rate :model-value="avgRating" disabled show-score score-template="{value} 分" />
        </div>
        <div v-if="reviews.length" class="review-list">
          <div v-for="review in reviews" :key="review.id" class="review-item">
            <el-avatar :size="34">{{ (review.fromUsername || 'U').slice(0, 1) }}</el-avatar>
            <div class="review-body">
              <div class="review-top">
                <b>{{ review.fromUsername }}</b>
                <el-rate :model-value="review.rating" disabled size="small" />
                <span class="time">{{ review.createTime }}</span>
              </div>
              <p>{{ review.content || '默认好评' }}</p>
            </div>
          </div>
        </div>
        <el-empty v-else description="还没有评价" />
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ShoppingCart } from '@element-plus/icons-vue'
import { addCart, getProduct, getProductReviews, getShop } from '../api'
import { fallbackImage, money, productStatus } from '../utils/format'
import { useUserStore } from '../stores/user'
import { useCartStore } from '../stores/cart'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const product = ref({})
const reviews = ref([])
const shopRate = ref(100)
const mainImage = ref('')
const quantity = ref(1)
const loading = ref(false)

const gallery = computed(() => {
  const images = product.value.images || []
  const all = images.length ? images : [product.value.coverImage || fallbackImage]
  return all
})

const avgRating = computed(() => {
  if (!reviews.value.length) return 0
  return reviews.value.reduce((sum, r) => sum + r.rating, 0) / reviews.value.length
})

// 加载商品详情、评价、店铺好评率
async function load() {
  loading.value = true
  try {
    product.value = await getProduct(route.params.id)
    mainImage.value = gallery.value[0]
    reviews.value = await getProductReviews(route.params.id)
    const shop = await getShop(product.value.merchantId)
    shopRate.value = Number(shop.merchant?.satisfaction || 100).toFixed(1)
  } finally {
    loading.value = false
  }
}

function requireLogin() {
  if (!userStore.isLogin) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return false
  }
  return true
}

// 加购物车：未登录先跳登录；成功后刷新顶部购物车角标
async function addToCart() {
  if (!requireLogin()) return
  await addCart({ productId: product.value.id, quantity: quantity.value })
  ElMessage.success('已加入购物车')
  cartStore.refresh()
}

// 立即购买：带 productId 和数量跳到结算页
function buyNow() {
  if (!requireLogin()) return
  router.push({ path: '/checkout', query: { productId: product.value.id, quantity: quantity.value } })
}

onMounted(load)
</script>

<style scoped>
.main {
  display: grid;
  grid-template-columns: 480px 1fr;
  gap: 34px;
  padding: 24px;
}

.main-img {
  width: 100%;
  aspect-ratio: 3 / 2;
  border-radius: 12px;
  background: #e2e8f0;
}

.thumbs {
  display: flex;
  gap: 10px;
  margin-top: 12px;
}

.thumbs img {
  width: 66px;
  height: 50px;
  object-fit: cover;
  border-radius: 8px;
  cursor: pointer;
  border: 2px solid transparent;
}

.thumbs img.active {
  border-color: var(--brand);
}

.tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.info h1 {
  font-size: 26px;
  margin: 14px 0;
  line-height: 1.4;
}

.price-box {
  background: linear-gradient(90deg, #fff7ed, #ffffff);
  border-left: 4px solid var(--accent);
  padding: 14px 16px;
  border-radius: 8px;
}

.now {
  color: #dc2626;
  font-size: 32px;
  font-weight: 700;
}

.origin {
  color: #94a3b8;
  text-decoration: line-through;
  margin-left: 12px;
}

.stats {
  display: flex;
  gap: 26px;
  color: #64748b;
  font-size: 13px;
  padding: 18px 0;
  border-bottom: 1px dashed #e2e8f0;
}

.stats b {
  color: #0f172a;
}

.buy-row {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 20px 0;
}

.buy-row .label {
  color: #64748b;
}

.hint {
  color: #94a3b8;
  font-size: 12px;
}

.actions {
  display: flex;
  gap: 14px;
}

.actions .el-button {
  padding: 0 30px;
}

.shop-card {
  margin-top: 24px;
  display: flex;
  align-items: center;
  gap: 12px;
  background: #f8fafc;
  border-radius: 12px;
  padding: 14px 16px;
  cursor: pointer;
}

.shop-info {
  flex: 1;
}

.shop-info b {
  display: block;
}

.shop-info span {
  color: #94a3b8;
  font-size: 12px;
}

.grid-2 {
  display: grid;
  grid-template-columns: 1.4fr 1fr;
  gap: 18px;
  margin-top: 18px;
}

.block {
  padding: 20px 22px;
}

.block h3 {
  margin: 0 0 14px;
  font-size: 17px;
}

.desc {
  color: #475569;
  line-height: 2;
  white-space: pre-wrap;
}

.tips {
  margin: 0;
  padding-left: 18px;
  color: #64748b;
  line-height: 2;
  font-size: 13px;
}

.review-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.review-item {
  display: flex;
  gap: 12px;
  padding: 16px 0;
  border-bottom: 1px dashed #eef2f1;
}

.review-body {
  flex: 1;
}

.review-top {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
}

.review-top .time {
  margin-left: auto;
  color: #cbd5e1;
  font-size: 12px;
}

.review-body p {
  margin: 8px 0 0;
  color: #475569;
  line-height: 1.8;
}

@media (max-width: 900px) {
  .main {
    grid-template-columns: 1fr;
  }
  .grid-2 {
    grid-template-columns: 1fr;
  }
}
</style>
