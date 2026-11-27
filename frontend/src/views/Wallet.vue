<!--
  【文件职责】钱包与积分
  【路由】/wallet
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <div v-loading="loading">
    <div class="section-title">
      <h2>我的钱包</h2>
      <span class="sub">积分规则：消费 1 元 = 1 积分，100 积分可抵 1 元</span>
    </div>

    <div class="cards">
      <div class="balance-card">
        <span class="label">钱包余额（元）</span>
        <div class="num">{{ money(wallet.balance) }}</div>
        <div class="tip">充值请联系管理员（后台代充）</div>
      </div>
      <div class="points-card">
        <span class="label">我的积分</span>
        <div class="num">{{ userStore.user?.points || 0 }}</div>
        <div class="tip">约可抵扣 ¥{{ money((userStore.user?.points || 0) / 100) }}</div>
      </div>
    </div>

    <div class="card block">
      <el-tabs v-model="tab" @tab-change="loadLogs(1)">
        <el-tab-pane label="钱包流水" name="wallet" />
        <el-tab-pane label="积分流水" name="points" />
      </el-tabs>

      <el-table v-if="tab === 'wallet'" :data="walletLogs">
        <el-table-column prop="createTime" label="时间" width="170" />
        <el-table-column prop="type" label="类型" width="110">
          <template #default="{ row }">
            <el-tag size="small" :type="row.amount >= 0 ? 'success' : 'info'">{{ typeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="130">
          <template #default="{ row }">
            <span :class="row.amount >= 0 ? 'green' : 'red'">
              {{ row.amount >= 0 ? '+' : '' }}{{ money(row.amount) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="balanceAfter" label="余额" width="120" />
        <el-table-column prop="remark" label="备注" min-width="220" />
      </el-table>

      <el-table v-else :data="pointsLogs">
        <el-table-column prop="createTime" label="时间" width="170" />
        <el-table-column prop="type" label="类型" width="110">
          <template #default="{ row }">
            <el-tag size="small" :type="row.points >= 0 ? 'success' : 'info'">{{ pointsTypeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="积分" width="120">
          <template #default="{ row }">
            <span :class="row.points >= 0 ? 'green' : 'red'">
              {{ row.points >= 0 ? '+' : '' }}{{ row.points }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="balanceAfter" label="余额" width="120" />
        <el-table-column prop="remark" label="备注" min-width="220" />
      </el-table>

      <div class="pager">
        <el-pagination background layout="prev, pager, next" :total="logTotal" :page-size="logSize"
                       :current-page="logPage" @current-change="loadLogs" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getPointsLogs, getWallet, getWalletLogs } from '../api'
import { money } from '../utils/format'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const wallet = ref({ balance: 0 })
const tab = ref('wallet')
const walletLogs = ref([])
const pointsLogs = ref([])
const logTotal = ref(0)
const logPage = ref(1)
const logSize = 10
const loading = ref(false)

function typeText(type) {
  return { RECHARGE: '充值', PAY: '支付', REFUND: '退款', SETTLE: '结算', FEE: '服务费' }[type] || type
}

function pointsTypeText(type) {
  return { EARN: '获得', DEDUCT: '扣减', REFUND: '退回' }[type] || type
}

async function loadLogs(page = 1) {
  logPage.value = page
  if (tab.value === 'wallet') {
    const data = await getWalletLogs({ page, size: logSize })
    walletLogs.value = data.records || []
    logTotal.value = data.total || 0
  } else {
    const data = await getPointsLogs({ page, size: logSize })
    pointsLogs.value = data.records || []
    logTotal.value = data.total || 0
  }
}

onMounted(async () => {
  loading.value = true
  try {
    wallet.value = await getWallet()
    await userStore.loadProfile()
    await loadLogs(1)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.cards {
  display: grid;
  grid-template-columns: 1.4fr 1fr;
  gap: 18px;
  margin-bottom: 18px;
}

.balance-card,
.points-card {
  border-radius: 18px;
  padding: 26px 28px;
  color: #fff;
  position: relative;
  overflow: hidden;
}

.balance-card {
  background: linear-gradient(120deg, #0f766e, #0d9488 60%, #14b8a6);
}

.points-card {
  background: linear-gradient(120deg, #9a3412, #ea580c);
}

.balance-card .label,
.points-card .label {
  font-size: 13px;
  opacity: 0.85;
}

.num {
  font-size: 42px;
  font-weight: 700;
  margin: 10px 0 6px;
  letter-spacing: 1px;
}

.tip {
  font-size: 12px;
  opacity: 0.8;
}

.block {
  padding: 14px 22px 22px;
}

.green {
  color: #16a34a;
}

.red {
  color: #dc2626;
}

@media (max-width: 900px) {
  .cards {
    grid-template-columns: 1fr;
  }
}
</style>
