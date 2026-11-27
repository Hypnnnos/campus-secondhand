<!--
  【文件职责】商家订单管理
  【路由】/merchant/orders
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <div>
    <div class="toolbar card">
      <el-select v-model="status" placeholder="全部状态" class="sel" @change="load(1)">
        <el-option label="全部状态" :value="undefined" />
        <el-option label="待收货（托管中）" :value="10" />
        <el-option label="已完成" :value="20" />
        <el-option label="退货申请中" :value="30" />
        <el-option label="已退货" :value="40" />
      </el-select>
      <el-button :icon="Refresh" @click="load(1)">刷新</el-button>
    </div>

    <div class="card table-card">
      <el-table :data="rows" v-loading="loading">
        <el-table-column prop="orderNo" label="订单号" width="190" />
        <el-table-column prop="buyerName" label="买家" width="110" />
        <el-table-column prop="buyerId" label="买家ID" width="90" />
        <el-table-column label="商品" min-width="220">
          <template #default="{ row }">
            <span v-if="row.items && row.items.length">
              {{ row.items[0].productName }}
              <span v-if="row.items.length > 1" class="muted">等 {{ row.items.length }} 件</span>
            </span>
          </template>
        </el-table-column>
        <el-table-column label="实付" width="110">
          <template #default="{ row }"><span class="price">¥{{ money(row.payAmount) }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="orderStatus(row.status).type" size="small">{{ orderStatus(row.status).text }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="170" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" @click="$router.push(`/orders/${row.id}`)">详情</el-button>
            <el-button v-if="row.status === 30" text type="danger" @click="openAudit(row)">处理退货</el-button>
            <el-button text type="warning" @click="blacklist(row)">拉黑</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination background layout="prev, pager, next" :total="total" :page-size="size"
                       :current-page="page" @current-change="load" />
      </div>
    </div>

    <el-dialog v-model="auditVisible" title="处理退货申请" width="460px">
      <div class="audit-info">
        <p>订单号：{{ current.orderNo }}</p>
        <p>退货原因：{{ current.returnReason || '未填写' }}</p>
        <p>退款金额：<span class="price">¥{{ money(current.payAmount) }}</span></p>
      </div>
      <el-radio-group v-model="auditPass">
        <el-radio :value="true">同意退货并退款</el-radio>
        <el-radio :value="false">拒绝退货</el-radio>
      </el-radio-group>
      <el-input v-model="auditRemark" type="textarea" :rows="3" placeholder="审核备注（选填）" class="remark" />
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAudit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { addMerchantBlacklist, auditReturn, getMerchantOrders } from '../../api'
import { money, orderStatus } from '../../utils/format'

const rows = ref([])
const total = ref(0)
const page = ref(1)
const size = 8
const status = ref(undefined)
const loading = ref(false)
const auditVisible = ref(false)
const current = ref({})
const auditPass = ref(true)
const auditRemark = ref('')

async function load(currentPage = page.value) {
  page.value = currentPage
  loading.value = true
  try {
    const data = await getMerchantOrders({ status: status.value, page: page.value, size })
    rows.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function openAudit(row) {
  current.value = row
  auditPass.value = true
  auditRemark.value = ''
  auditVisible.value = true
}

// 商家拉黑买家：表格行里直接操作
async function blacklist(row) {
  await ElMessageBox.confirm(`确定拉黑买家 ${row.buyerName}（ID ${row.buyerId}）？`, '拉黑买家', { type: 'warning' })
  await addMerchantBlacklist({ userId: row.buyerId, reason: '订单纠纷' })
  ElMessage.success('已拉黑该买家')
}

async function submitAudit() {
  await auditReturn(current.value.id, { pass: auditPass.value, remark: auditRemark.value })
  ElMessage.success('处理完成')
  auditVisible.value = false
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 18px;
  margin-bottom: 16px;
}

.sel {
  width: 180px;
}

.table-card {
  padding: 10px 18px 18px;
}

.muted {
  color: #94a3b8;
  font-size: 12px;
}

.audit-info {
  background: #f8fafc;
  border-radius: 10px;
  padding: 12px 14px;
  margin-bottom: 14px;
  font-size: 13px;
  color: #475569;
}

.audit-info p {
  margin: 4px 0;
}

.remark {
  margin-top: 14px;
}
</style>
