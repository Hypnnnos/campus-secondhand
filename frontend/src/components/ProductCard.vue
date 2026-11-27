<!--
  【文件职责】商品卡片组件
  【路由】多个页面复用
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <router-link :to="`/products/${product.id}`" class="pcard">
    <div class="img-wrap">
      <img :src="product.coverImage || fallbackImage" :alt="product.name" />
      <span class="cond">{{ product.conditionLevel || '九成新' }}</span>
      <span v-if="product.status !== 1" class="mask">{{ productStatus(product.status).text }}</span>
    </div>
    <div class="body">
      <div class="name">{{ product.name }}</div>
      <div class="meta">
        <span class="shop">{{ product.shopName || '校园卖家' }}</span>
        <span>已售 {{ product.sales || 0 }}</span>
      </div>
      <div class="foot">
        <span class="price">¥{{ money(product.price) }}</span>
        <span class="price-origin">¥{{ money(product.originalPrice) }}</span>
      </div>
    </div>
  </router-link>
</template>

<script setup>
import { fallbackImage, money, productStatus } from '../utils/format'

defineProps({
  product: {
    type: Object,
    required: true
  }
})
</script>

<style scoped>
.pcard {
  display: block;
  background: #fff;
  border-radius: 14px;
  overflow: hidden;
  box-shadow: 0 6px 18px rgba(15, 118, 110, 0.07);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.pcard:hover {
  transform: translateY(-4px);
  box-shadow: 0 14px 30px rgba(15, 118, 110, 0.16);
}

.img-wrap {
  position: relative;
  aspect-ratio: 3 / 2;
  background: #e2e8f0;
}

.img-wrap img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.cond {
  position: absolute;
  left: 10px;
  top: 10px;
  background: rgba(15, 118, 110, 0.9);
  color: #fff;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 999px;
}

.mask {
  position: absolute;
  inset: 0;
  background: rgba(15, 23, 42, 0.5);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  letter-spacing: 2px;
}

.body {
  padding: 12px 14px 14px;
}

.name {
  font-size: 15px;
  font-weight: 600;
  line-height: 1.45;
  height: 44px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #94a3b8;
  margin: 6px 0 8px;
}

.shop {
  max-width: 60%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.foot {
  display: flex;
  align-items: baseline;
}
</style>
