<!--
  【文件职责】管理员订单管理
  【路由】/admin/orders
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <div>
    <div class="toolbar card">
      <el-input v-model="orderNo" placeholder="订单号" clearable class="kw" @keyup.enter="load(1)" />
      <el-select v-model="status" placeholder="全部状态" clearable class="sel">
        <el-option label="待收货" :value="10" />
        <el-option label="已完成" :value="20" />
        <el-option label="退货中" :value="30" />
        <el-option label="已退货" :value="40" />
      </el-select>
      <el-button type="primary" @click="load(1)">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="card table-card">
      <el-table :data="rows" v-loading="loading">
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="buyerName" label="买家" width="100" />
        <el-table-column prop="merchantName" label="商家" width="120" />
        <el-table-column label="商品总额" width="110">
          <template #default="{ row }">¥{{ money(row.totalAmount) }}</template>
        </el-table-column>
        <el-table-column label="实付" width="100">
          <template #default="{ row }">¥{{ money(row.payAmount) }}</template>
        </el-table-column>
        <el-table-column label="平台服务费" width="120">
          <template #default="{ row }">¥{{ money(row.feeAmount) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="orderStatus(row.status).type">{{ orderStatus(row.status).text }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="170" />
        <el-table-column label="操作" width="90">
          <template #default="{ row }">
            <el-button text type="primary" @click="$router.push(`/orders/${row.id}`)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination background layout="prev, pager, next" :total="total" :page-size="size"
                       :current-page="page" @current-change="load" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getAdminOrders } from '../../api'
import { money, orderStatus } from '../../utils/format'

const rows = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const orderNo = ref('')
const status = ref(null)
const loading = ref(false)

async function load(currentPage = page.value) {
  page.value = currentPage
  loading.value = true
  try {
    const data = await getAdminOrders({
      orderNo: orderNo.value || undefined,
      status: status.value ?? undefined,
      page: page.value,
      size
    })
    rows.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function reset() {
  orderNo.value = ''
  status.value = null
  load(1)
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 10px;
  align-items: center;
  padding: 14px 18px;
  margin-bottom: 16px;
}

.kw {
  width: 220px;
}

.sel {
  width: 140px;
}

.table-card {
  padding: 10px 18px 18px;
}
</style>
