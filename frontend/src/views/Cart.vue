<!--
  【文件职责】购物车
  【路由】/cart
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <div v-loading="loading">
    <div class="section-title">
      <h2>我的购物车</h2>
      <el-button v-if="items.length" text type="danger" @click="clearAll">清空购物车</el-button>
    </div>

    <div v-if="items.length" class="card cart-card">
      <el-table :data="items" row-key="id" @selection-change="onSelection">
        <el-table-column type="selection" width="46" :selectable="(row) => row.status === 1" />
        <el-table-column label="商品" min-width="340">
          <template #default="{ row }">
            <div class="p-cell">
              <img :src="row.coverImage || fallbackImage" />
              <div>
                <div class="p-name">{{ row.productName }}</div>
                <div class="p-shop">{{ row.shopName }}</div>
                <el-tag v-if="row.status !== 1" type="danger" size="small">已失效</el-tag>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="单价" width="120">
          <template #default="{ row }">¥{{ money(row.price) }}</template>
        </el-table-column>
        <el-table-column label="数量" width="160">
          <template #default="{ row }">
            <el-input-number v-model="row.quantity" :min="1" :max="row.stock" size="small"
                             @change="(value) => changeQty(row, value)" />
          </template>
        </el-table-column>
        <el-table-column label="小计" width="120">
          <template #default="{ row }">
            <span class="price">¥{{ money(row.price * row.quantity) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90">
          <template #default="{ row }">
            <el-button text type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="cart-foot">
        <div>已选 <b>{{ selected.length }}</b> 件</div>
        <div class="total">合计：<span class="price">¥{{ money(total) }}</span></div>
        <el-button type="primary" size="large" :disabled="!selected.length" @click="checkout">
          去结算
        </el-button>
      </div>
    </div>

    <div v-else-if="!loading" class="empty-box card">
      <el-empty description="购物车还是空的">
        <el-button type="primary" @click="$router.push('/products')">去逛逛</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { clearCart, getCart, removeCart, updateCart } from '../api'
import { fallbackImage, money } from '../utils/format'
import { useCartStore } from '../stores/cart'

const router = useRouter()
const cartStore = useCartStore()
const items = ref([])
const selected = ref([])
const loading = ref(false)

const total = computed(() => selected.value.reduce((sum, row) => sum + row.price * row.quantity, 0))

async function load() {
  loading.value = true
  try {
    items.value = await getCart()
  } finally {
    loading.value = false
  }
}

function onSelection(rows) {
  selected.value = rows
}

async function changeQty(row, value) {
  if (!value) return
  await updateCart(row.id, value)
  cartStore.refresh()
}

async function remove(row) {
  await removeCart(row.id)
  ElMessage.success('已删除')
  load()
  cartStore.refresh()
}

async function clearAll() {
  await ElMessageBox.confirm('确定清空购物车吗？', '提示', { type: 'warning' })
  await clearCart()
  load()
  cartStore.refresh()
}

function checkout() {
  if (!selected.value.length) return
  router.push({ path: '/checkout', query: { ids: selected.value.map((i) => i.id).join(',') } })
}

onMounted(load)
</script>

<style scoped>
.cart-card {
  padding: 10px 18px 18px;
}

.p-cell {
  display: flex;
  gap: 12px;
  align-items: center;
}

.p-cell img {
  width: 72px;
  height: 54px;
  object-fit: cover;
  border-radius: 8px;
}

.p-name {
  font-weight: 600;
  margin-bottom: 4px;
}

.p-shop {
  color: #94a3b8;
  font-size: 12px;
}

.cart-foot {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 24px;
  padding: 18px 4px 0;
}

.cart-foot b {
  color: var(--brand);
}

.total {
  font-size: 15px;
}

.total .price {
  font-size: 24px;
}
</style>
