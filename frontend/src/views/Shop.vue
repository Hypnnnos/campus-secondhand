<!--
  【文件职责】店铺主页
  【路由】/shops/:id
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <div v-loading="loading">
    <div v-if="merchant.id" class="shop-hero card">
      <div class="shop-left">
        <el-avatar :size="72" class="shop-avatar">{{ (merchant.shopName || '店').slice(0, 1) }}</el-avatar>
        <div>
          <h1>{{ merchant.shopName }}</h1>
          <div class="badges">
            <el-tag type="success" effect="dark">Lv.{{ merchant.merchantLevel }} 商家</el-tag>
            <el-tag effect="plain">好评率 {{ Number(merchant.satisfaction || 0).toFixed(1) }}%</el-tag>
            <el-tag effect="plain">累计成交 ¥{{ money(merchant.totalSales) }}</el-tag>
          </div>
        </div>
      </div>
      <div class="shop-stats">
        <div><b>{{ products.length }}</b><span>在售商品</span></div>
        <div><b>{{ reviews.length }}</b><span>服务评价</span></div>
      </div>
    </div>

    <div class="section-title">
      <h2>店铺商品</h2>
      <span class="sub">共 {{ products.length }} 件</span>
    </div>
    <div class="product-grid">
      <ProductCard v-for="item in products" :key="item.id" :product="item" />
    </div>
    <el-empty v-if="!loading && !products.length" description="店铺暂无在售商品" />

    <div class="card reviews-block">
      <h3>商家服务评价</h3>
      <div v-if="reviews.length">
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
      <el-empty v-else description="暂无服务评价" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import ProductCard from '../components/ProductCard.vue'
import { getShop } from '../api'
import { money } from '../utils/format'

const route = useRoute()
const merchant = ref({})
const products = ref([])
const reviews = ref([])
const loading = ref(false)

onMounted(async () => {
  loading.value = true
  try {
    const data = await getShop(route.params.id)
    merchant.value = data.merchant || {}
    products.value = data.products || []
    reviews.value = data.reviews || []
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.shop-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 26px 30px;
  background: linear-gradient(120deg, #ffffff 40%, #ecfdf5);
}

.shop-left {
  display: flex;
  align-items: center;
  gap: 18px;
}

.shop-avatar {
  background: linear-gradient(135deg, #0f766e, #2dd4bf);
  font-size: 26px;
}

.shop-left h1 {
  margin: 0 0 10px;
  font-size: 24px;
}

.badges {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.shop-stats {
  display: flex;
  gap: 40px;
  text-align: center;
}

.shop-stats b {
  font-size: 26px;
  color: var(--brand);
}

.shop-stats span {
  display: block;
  color: #94a3b8;
  font-size: 12px;
  margin-top: 4px;
}

.reviews-block {
  margin-top: 24px;
  padding: 22px 24px;
}

.reviews-block h3 {
  margin: 0 0 12px;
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
}
</style>
