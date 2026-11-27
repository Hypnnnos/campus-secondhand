<!--
  【文件职责】管理员操作日志
  【路由】/admin/logs
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <div class="card table-card">
    <el-table :data="rows" v-loading="loading">
      <el-table-column prop="createTime" label="时间" width="170" />
      <el-table-column prop="username" label="操作人" width="110" />
      <el-table-column prop="module" label="模块" width="110" />
      <el-table-column prop="operation" label="操作" width="140" />
      <el-table-column prop="method" label="方法" min-width="260" show-overflow-tooltip />
      <el-table-column prop="ip" label="IP" width="130" />
      <el-table-column label="耗时" width="90">
        <template #default="{ row }">{{ row.costTime }} ms</template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination background layout="prev, pager, next" :total="total" :page-size="size"
                     :current-page="page" @current-change="load" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getLogs } from '../../api'

const rows = ref([])
const total = ref(0)
const page = ref(1)
const size = 12
const loading = ref(false)

async function load(currentPage = page.value) {
  page.value = currentPage
  loading.value = true
  try {
    const data = await getLogs({ page: page.value, size })
    rows.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.table-card {
  padding: 10px 18px 18px;
}
</style>
