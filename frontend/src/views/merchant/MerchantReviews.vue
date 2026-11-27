<!--
  【文件职责】商家评价管理
  【路由】/merchant/reviews
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <div v-loading="loading">
    <div class="section-title">
      <h2>商家服务评价</h2>
      <span class="sub">共 {{ reviews.length }} 条</span>
    </div>

    <div v-if="reviews.length" class="review-list">
      <div v-for="review in reviews" :key="review.id" class="card review-item">
        <el-avatar :size="40">{{ (review.fromUsername || 'U').slice(0, 1) }}</el-avatar>
        <div class="body">
          <div class="top">
            <b>{{ review.fromUsername }}</b>
            <el-rate :model-value="review.rating" disabled size="small" />
            <span class="time">{{ review.createTime }}</span>
          </div>
          <p>{{ review.content || '默认好评' }}</p>
        </div>
      </div>
    </div>
    <el-empty v-else-if="!loading" description="还没有收到服务评价" />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getMerchantReviews } from '../../api'

const reviews = ref([])
const loading = ref(false)

onMounted(async () => {
  loading.value = true
  try {
    reviews.value = await getMerchantReviews()
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.review-item {
  display: flex;
  gap: 14px;
  padding: 18px 20px;
  margin-bottom: 12px;
}

.body {
  flex: 1;
}

.top {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
}

.time {
  margin-left: auto;
  color: #cbd5e1;
  font-size: 12px;
}

.body p {
  margin: 10px 0 0;
  color: #475569;
  line-height: 1.8;
}
</style>
