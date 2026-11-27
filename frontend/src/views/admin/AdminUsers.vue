<!--
  【文件职责】管理员用户管理
  【路由】/admin/users
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <div>
    <div class="toolbar card">
      <el-input v-model="keyword" placeholder="账号 / 姓名 / 手机号" clearable class="kw"
                :prefix-icon="Search" @keyup.enter="load(1)" />
      <el-select v-model="role" placeholder="全部角色" clearable class="sel">
        <el-option label="普通用户" value="USER" />
        <el-option label="商家" value="MERCHANT" />
        <el-option label="管理员" value="ADMIN" />
      </el-select>
      <el-select v-model="status" placeholder="全部状态" clearable class="sel">
        <el-option label="待审核" :value="0" />
        <el-option label="正常" :value="1" />
        <el-option label="已驳回" :value="2" />
        <el-option label="已封禁" :value="3" />
      </el-select>
      <el-button type="primary" @click="load(1)">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <div class="card table-card">
      <el-table :data="rows" v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="账号" width="120" />
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="row.role === 'ADMIN' ? 'danger' : row.role === 'MERCHANT' ? 'warning' : 'info'">
              {{ roleText(row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="userStatus(row.status).type">{{ userStatus(row.status).text }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="商家等级" width="90">
          <template #default="{ row }">
            <span v-if="row.role === 'MERCHANT'">Lv.{{ row.merchantLevel }}</span>
            <span v-else class="muted">—</span>
          </template>
        </el-table-column>
        <el-table-column prop="points" label="积分" width="80" />
        <el-table-column prop="createTime" label="注册时间" width="170" />
        <el-table-column label="操作" width="380" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" text type="primary" @click="openAudit(row)">审核</el-button>
            <el-button text type="success" @click="doRecharge(row)">充值</el-button>
            <el-button v-if="row.role === 'MERCHANT'" text type="warning" @click="openLevel(row)">等级</el-button>
            <el-button v-if="row.role === 'MERCHANT'" text type="danger" @click="doBan(row)">封禁</el-button>
            <el-button v-if="row.role === 'MERCHANT'" text type="danger" @click="doCloseShop(row)">关店</el-button>
            <el-button text type="danger" @click="doDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination background layout="prev, pager, next" :total="total" :page-size="size"
                       :current-page="page" @current-change="load" />
      </div>
    </div>

    <el-dialog v-model="auditVisible" title="审核用户" width="420px">
      <div class="audit-user">{{ current.username }} · {{ current.realName }} · {{ roleText(current.role) }}</div>
      <el-radio-group v-model="auditPass">
        <el-radio :value="true">通过</el-radio>
        <el-radio :value="false">驳回</el-radio>
      </el-radio-group>
      <el-input v-if="!auditPass" v-model="auditRemark" type="textarea" :rows="3" placeholder="驳回原因" class="remark" />
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAudit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="levelVisible" title="设置商家等级" width="380px">
      <el-select v-model="levelValue">
        <el-option v-for="l in levels" :key="l.level" :label="`Lv.${l.level} ${l.name}（费率 ${(l.feeRate * 100).toFixed(2)}%）`" :value="l.level" />
      </el-select>
      <template #footer>
        <el-button @click="levelVisible = false">取消</el-button>
        <el-button type="primary" @click="submitLevel">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import {
  auditUser, banUser, closeShop, deleteUser, getLevels, getUsers, recharge, setMerchantLevel
} from '../../api'
import { roleText, userStatus } from '../../utils/format'

const rows = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const keyword = ref('')
const role = ref('')
const status = ref(null)
const loading = ref(false)
const levels = ref([])

const auditVisible = ref(false)
const auditPass = ref(true)
const auditRemark = ref('')
const current = ref({})
const levelVisible = ref(false)
const levelValue = ref(1)

async function load(currentPage = page.value) {
  page.value = currentPage
  loading.value = true
  try {
    const data = await getUsers({
      keyword: keyword.value || undefined,
      role: role.value || undefined,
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
  keyword.value = ''
  role.value = ''
  status.value = null
  load(1)
}

function openAudit(row) {
  current.value = row
  auditPass.value = true
  auditRemark.value = ''
  auditVisible.value = true
}

async function submitAudit() {
  await auditUser(current.value.id, { pass: auditPass.value, remark: auditRemark.value })
  ElMessage.success('审核完成')
  auditVisible.value = false
  load()
}

async function doRecharge(row) {
  const { value } = await ElMessageBox.prompt('请输入充值金额（元）', `为 ${row.username} 充值`, {
    inputPattern: /^\d+(\.\d{1,2})?$/,
    inputErrorMessage: '请输入正确金额'
  })
  await recharge(row.id, { amount: Number(value) })
  ElMessage.success('充值成功')
  load()
}

function openLevel(row) {
  current.value = row
  levelValue.value = row.merchantLevel || 1
  levelVisible.value = true
}

async function submitLevel() {
  await setMerchantLevel(current.value.id, levelValue.value)
  ElMessage.success('等级已更新')
  levelVisible.value = false
  load()
}

async function doBan(row) {
  const { value } = await ElMessageBox.prompt('限制发布商品的天数', `封禁商家 ${row.shopName || row.username}`, {
    inputValue: '3',
    inputPattern: /^\d+$/,
    inputErrorMessage: '请输入天数'
  })
  await banUser(row.id, { days: Number(value), reason: '违规经营' })
  ElMessage.success('已限制发布商品')
  load()
}

async function doCloseShop(row) {
  await ElMessageBox.confirm(`关闭「${row.shopName || row.username}」的店铺？关店后全部商品下架。`, '关店确认', { type: 'warning' })
  await closeShop(row.id)
  ElMessage.success('店铺已关闭，商品已下架')
  load()
}

async function doDelete(row) {
  await ElMessageBox.confirm(`确定删除用户「${row.username}」？`, '提示', { type: 'warning' })
  await deleteUser(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(async () => {
  levels.value = await getLevels()
  load()
})
</script>

<style scoped>
.toolbar {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
  padding: 14px 18px;
  margin-bottom: 16px;
}

.kw {
  width: 230px;
}

.sel {
  width: 140px;
}

.table-card {
  padding: 10px 18px 18px;
}

.muted {
  color: #cbd5e1;
}

.audit-user {
  background: #f8fafc;
  padding: 10px 12px;
  border-radius: 8px;
  margin-bottom: 14px;
  color: #475569;
}

.remark {
  margin-top: 12px;
}
</style>
