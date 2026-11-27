<!--
  【文件职责】商品列表/搜索
  【路由】/products
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <div>
    <div class="filter card">
      <div class="filter-head">
        <el-input v-model="query.keyword" placeholder="搜索商品名称、描述" clearable class="kw"
                  :prefix-icon="Search" @keyup.enter="load(1)" />
        <el-select v-model="query.categoryId" placeholder="全部分类" clearable class="sel">
          <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
        </el-select>
        <div class="price-range">
          <el-input v-model="query.minPrice" placeholder="最低价" type="number" />
          <span>—</span>
          <el-input v-model="query.maxPrice" placeholder="最高价" type="number" />
        </div>
        <el-select v-model="query.sortBy" placeholder="排序方式" class="sel">
          <el-option label="最新发布" value="" />
          <el-option label="价格从低到高" value="priceAsc" />
          <el-option label="价格从高到低" value="priceDesc" />
          <el-option label="销量优先" value="salesDesc" />
          <el-option label="好评优先" value="rateDesc" />
        </el-select>
        <el-button type="primary" @click="load(1)">筛选</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
      <div class="filter-foot">
        <span>共 <b>{{ total }}</b> 件商品</span>
        <span v-if="query.keyword">关键词：{{ query.keyword }}</span>
      </div>
    </div>

    <div v-loading="loading" class="product-grid list-grid">
      <ProductCard v-for="item in products" :key="item.id" :product="item" />
    </div>
    <div v-if="!loading && !products.length" class="empty-box">
      <el-empty description="没有找到符合条件的商品" />
    </div>

    <div v-if="total > query.size" class="pager">
      <el-pagination background layout="prev, pager, next, jumper" :total="total"
                     :page-size="query.size" :current-page="query.page" @current-change="load" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import ProductCard from '../components/ProductCard.vue'
import { getCategories, getProducts } from '../api'

const route = useRoute()
const products = ref([])
const categories = ref([])
const total = ref(0)
const loading = ref(false)

// 搜索条件：关键词、分类、价格区间、排序、分页
const query = reactive({
  keyword: '',
  categoryId: null,
  minPrice: null,
  maxPrice: null,
  sortBy: '',
  page: 1,
  size: 12
})

// 调后端商品搜索接口，结果放进 products，total 用于分页
async function load(page = query.page) {
  query.page = page
  loading.value = true
  try {
    const data = await getProducts({
      keyword: query.keyword || undefined,
      categoryId: query.categoryId || undefined,
      minPrice: query.minPrice || undefined,
      maxPrice: query.maxPrice || undefined,
      sortBy: query.sortBy || undefined,
      page: query.page,
      size: query.size
    })
    products.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function reset() {
  query.keyword = ''
  query.categoryId = null
  query.minPrice = null
  query.maxPrice = null
  query.sortBy = ''
  load(1)
}

// 从地址栏参数同步搜索条件，比如首页点分类跳过来
function applyRoute() {
  query.keyword = route.query.keyword || ''
  query.categoryId = route.query.categoryId ? Number(route.query.categoryId) : null
  query.sortBy = route.query.sortBy || ''
  load(1)
}

watch(() => route.query, applyRoute, { deep: true })

onMounted(async () => {
  categories.value = await getCategories()
  applyRoute()
})
</script>

<style scoped>
.filter {
  padding: 18px 20px;
  margin-bottom: 22px;
}

.filter-head {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
}

.kw {
  width: 260px;
}

.sel {
  width: 150px;
}

.price-range {
  display: flex;
  align-items: center;
  gap: 6px;
}

.price-range :deep(.el-input) {
  width: 100px;
}

.price-range span {
  color: #94a3b8;
}

.filter-foot {
  display: flex;
  gap: 18px;
  color: #94a3b8;
  font-size: 13px;
  margin-top: 12px;
}

.filter-foot b {
  color: var(--brand);
}

.list-grid {
  margin-top: 4px;
}

@media (max-width: 900px) {
  .kw,
  .sel {
    width: 100%;
  }
}
</style>
