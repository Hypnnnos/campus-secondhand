<!--
  【文件职责】管理员审核中心
  【路由】/admin/audits
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <div>
    <div class="card tabs-card">
      <el-tabs v-model="tab" @tab-change="loadAll">
        <el-tab-pane label="用户审核" name="users" />
        <el-tab-pane label="商家入驻" name="applies" />
        <el-tab-pane label="商品审核" name="products" />
      </el-tabs>

      <template v-if="tab === 'users'">
        <el-table :data="users" v-loading="loading">
          <el-table-column prop="username" label="账号" width="130" />
          <el-table-column prop="realName" label="姓名" width="110" />
          <el-table-column label="角色" width="110">
            <template #default="{ row }">{{ roleText(row.role) }}</template>
          </el-table-column>
          <el-table-column prop="phone" label="手机号" width="140" />
          <el-table-column prop="city" label="城市" width="100" />
          <el-table-column prop="createTime" label="注册时间" width="170" />
          <el-table-column label="操作" width="180">
            <template #default="{ row }">
              <el-button text type="success" @click="approveUser(row)">通过</el-button>
              <el-button text type="danger" @click="rejectUser(row)">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>

      <template v-else-if="tab === 'applies'">
        <el-table :data="applies" v-loading="loading">
          <el-table-column prop="shopName" label="店铺名称" width="150" />
          <el-table-column prop="username" label="申请人" width="120" />
          <el-table-column prop="realName" label="姓名" width="110" />
          <el-table-column label="营业执照" width="120">
            <template #default="{ row }">
              <el-image :src="row.businessLicense" :preview-src-list="[row.businessLicense]" fit="cover" class="thumb" />
            </template>
          </el-table-column>
          <el-table-column label="身份证" width="120">
            <template #default="{ row }">
              <el-image :src="row.idCard" :preview-src-list="[row.idCard]" fit="cover" class="thumb" />
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="申请时间" width="170" />
          <el-table-column label="操作" width="150">
            <template #default="{ row }">
              <el-button text type="success" @click="approveApply(row)">通过</el-button>
              <el-button text type="danger" @click="rejectApply(row)">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>

      <template v-else>
        <el-table :data="products" v-loading="loading">
          <el-table-column label="商品" min-width="280">
            <template #default="{ row }">
              <div class="p-cell">
                <img :src="row.coverImage || fallbackImage" />
                <div>
                  <div class="p-name">{{ row.name }}</div>
                  <div class="muted">{{ row.shopName }} · {{ row.categoryName }}</div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="售价" width="100">
            <template #default="{ row }">¥{{ money(row.price) }}</template>
          </el-table-column>
          <el-table-column prop="stock" label="库存" width="80" />
          <el-table-column prop="createTime" label="发布时间" width="170" />
          <el-table-column label="操作" width="150">
            <template #default="{ row }">
              <el-button text type="success" @click="approveProduct(row)">通过</el-button>
              <el-button text type="danger" @click="rejectProduct(row)">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>

      <el-empty v-if="!loading && !currentList.length" description="暂无待审核数据" />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  auditApply, auditProduct, auditUser, getAdminProducts, getApplies, getUsers
} from '../../api'
import { fallbackImage, money, roleText } from '../../utils/format'

const route = useRoute()
const router = useRouter()
const tab = ref(route.query.tab || 'users')
const users = ref([])
const applies = ref([])
const products = ref([])
const loading = ref(false)

const currentList = computed(() => ({ users: users.value, applies: applies.value, products: products.value }[tab.value] || []))

async function loadAll() {
  loading.value = true
  try {
    if (tab.value === 'users') {
      const data = await getUsers({ status: 0, page: 1, size: 50 })
      users.value = data.records || []
    } else if (tab.value === 'applies') {
      applies.value = await getApplies({ status: 0 })
    } else {
      const data = await getAdminProducts({ status: 0, page: 1, size: 50 })
      products.value = data.records || []
    }
  } finally {
    loading.value = false
  }
}

async function approveUser(row) {
  await ElMessageBox.confirm(`通过用户「${row.username}」的审核？`, '审核', { type: 'info' })
  await auditUser(row.id, { pass: true })
  ElMessage.success('已通过')
  loadAll()
}

async function rejectUser(row) {
  const { value } = await ElMessageBox.prompt('请输入驳回原因', '驳回', {
    inputPattern: /\S+/, inputErrorMessage: '请填写原因'
  })
  await auditUser(row.id, { pass: false, remark: value })
  ElMessage.success('已驳回')
  loadAll()
}

async function approveApply(row) {
  await ElMessageBox.confirm(`通过「${row.shopName}」的入驻申请？`, '审核', { type: 'info' })
  await auditApply(row.id, { pass: true })
  ElMessage.success('已通过')
  loadAll()
}

async function rejectApply(row) {
  const { value } = await ElMessageBox.prompt('请输入驳回原因', '驳回', {
    inputPattern: /\S+/, inputErrorMessage: '请填写原因'
  })
  await auditApply(row.id, { pass: false, remark: value })
  ElMessage.success('已驳回')
  loadAll()
}

async function approveProduct(row) {
  await auditProduct(row.id, { pass: true })
  ElMessage.success('商品已上架')
  loadAll()
}

async function rejectProduct(row) {
  const { value } = await ElMessageBox.prompt('请输入驳回原因', '驳回商品', {
    inputPattern: /\S+/, inputErrorMessage: '请填写原因'
  })
  await auditProduct(row.id, { pass: false, remark: value })
  ElMessage.success('已驳回')
  loadAll()
}

onMounted(loadAll)
</script>

<style scoped>
.tabs-card {
  padding: 10px 20px 20px;
}

.thumb {
  width: 70px;
  height: 46px;
  border-radius: 6px;
}

.p-cell {
  display: flex;
  gap: 12px;
  align-items: center;
}

.p-cell img {
  width: 64px;
  height: 48px;
  object-fit: cover;
  border-radius: 8px;
}

.p-name {
  font-weight: 600;
}

.muted {
  color: #94a3b8;
  font-size: 12px;
}
</style>
