<!--
  【文件职责】首页
  【路由】/
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <div>
    <el-carousel v-if="banners.length" height="330px" class="banner" :interval="5000" arrow="hover">
      <el-carousel-item v-for="banner in banners" :key="banner.id">
        <div class="banner-item" @click="openBanner(banner)">
          <img :src="banner.imageUrl" :alt="banner.title" />
        </div>
      </el-carousel-item>
    </el-carousel>

    <div class="category-strip card">
      <div v-for="(cat, index) in categories" :key="cat.id" class="cat-item"
           @click="$router.push({ path: '/products', query: { categoryId: cat.id } })">
        <div class="cat-icon" :style="{ background: catColors[index % catColors.length] }">
          <el-icon :size="22"><component :is="catIcons[index % catIcons.length]" /></el-icon>
        </div>
        <span>{{ cat.name }}</span>
      </div>
    </div>

    <div class="section-title">
      <h2>新鲜上架</h2>
      <router-link class="sub" to="/products">查看更多 →</router-link>
    </div>
    <div v-loading="loadingNew" class="product-grid">
      <ProductCard v-for="item in fresh" :key="item.id" :product="item" />
    </div>
    <div v-if="!loadingNew && !fresh.length" class="empty-box">暂无商品</div>

    <div class="feature-band">
      <div class="feature">
        <el-icon :size="26"><CircleCheckFilled /></el-icon>
        <div><b>实名审核</b><span>用户与商家均需管理员审核</span></div>
      </div>
      <div class="feature">
        <el-icon :size="26"><Wallet /></el-icon>
        <div><b>资金托管</b><span>确认收货后货款才结算给商家</span></div>
      </div>
      <div class="feature">
        <el-icon :size="26"><Timer /></el-icon>
        <div><b>7 天自动确认</b><span>超时未确认，系统自动完成交易</span></div>
      </div>
      <div class="feature">
        <el-icon :size="26"><Star /></el-icon>
        <div><b>信用评价</b><span>商品、商家、买家三方互评</span></div>
      </div>
    </div>

    <div class="section-title">
      <h2>热销好物</h2>
      <router-link class="sub" to="/products?sortBy=salesDesc">按销量排序 →</router-link>
    </div>
    <div v-loading="loadingHot" class="product-grid">
      <ProductCard v-for="item in hot" :key="item.id" :product="item" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import ProductCard from '../components/ProductCard.vue'
import { getBanners, getCategories, getProducts } from '../api'

const router = useRouter()
const banners = ref([])
const categories = ref([])
const fresh = ref([])
const hot = ref([])
const loadingNew = ref(false)
const loadingHot = ref(false)

const catIcons = ['Monitor', 'Reading', 'ShoppingBag', 'Basketball', 'House', 'MoreFilled']
const catColors = [
  'linear-gradient(135deg,#0f766e,#2dd4bf)',
  'linear-gradient(135deg,#b45309,#fbbf24)',
  'linear-gradient(135deg,#7c3aed,#c084fc)',
  'linear-gradient(135deg,#1d4ed8,#60a5fa)',
  'linear-gradient(135deg,#be123c,#fb7185)',
  'linear-gradient(135deg,#334155,#94a3b8)'
]

function openBanner(banner) {
  if (banner.linkUrl) {
    router.push(banner.linkUrl)
  }
}

async function loadFresh() {
  loadingNew.value = true
  try {
    const data = await getProducts({ page: 1, size: 8 })
    fresh.value = data.records || []
  } finally {
    loadingNew.value = false
  }
}

async function loadHot() {
  loadingHot.value = true
  try {
    const data = await getProducts({ page: 1, size: 4, sortBy: 'salesDesc' })
    hot.value = data.records || []
  } finally {
    loadingHot.value = false
  }
}

onMounted(async () => {
  const [b, c] = await Promise.all([getBanners(), getCategories()])
  banners.value = b
  categories.value = c
  loadFresh()
  loadHot()
})
</script>

<style scoped>
.banner {
  border-radius: 18px;
  overflow: hidden;
  box-shadow: 0 18px 40px rgba(15, 118, 110, 0.15);
}

.banner-item {
  height: 100%;
  position: relative;
  cursor: pointer;
}

.banner-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.banner-text {
  position: absolute;
  left: 46px;
  bottom: 44px;
  color: #fff;
}

.banner-text h2 {
  font-size: 32px;
  margin: 0 0 8px;
  letter-spacing: 2px;
  text-shadow: 0 2px 12px rgba(0, 0, 0, 0.25);
}

.banner-text span {
  font-size: 14px;
  opacity: 0.9;
  letter-spacing: 1px;
}

.category-strip {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  padding: 18px 10px;
  margin-top: 20px;
}

.cat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 8px 0;
  border-radius: 12px;
  transition: background 0.2s ease;
}

.cat-item:hover {
  background: #f0fdfa;
}

.cat-icon {
  width: 46px;
  height: 46px;
  border-radius: 14px;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cat-item span {
  font-size: 13px;
  color: #475569;
}

.feature-band {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin: 34px 0 6px;
}

.feature {
  display: flex;
  align-items: center;
  gap: 12px;
  background: #fff;
  border-radius: 14px;
  padding: 18px;
  color: var(--brand);
  box-shadow: var(--shadow);
}

.feature b {
  display: block;
  color: #1f2937;
  font-size: 14px;
}

.feature span {
  display: block;
  color: #94a3b8;
  font-size: 12px;
  margin-top: 4px;
}

@media (max-width: 900px) {
  .category-strip {
    grid-template-columns: repeat(3, 1fr);
  }
  .feature-band {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
