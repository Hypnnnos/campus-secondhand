<!--
  【文件职责】商家黑名单
  【路由】/merchant/blacklist
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <div>
    <div class="toolbar card">
      <div class="muted">被拉黑的买家将无法在本店下单（平台级黑名单由管理员设置）</div>
      <el-button type="primary" :icon="Plus" @click="visible = true">拉黑买家</el-button>
    </div>

    <div class="card table-card">
      <el-table :data="rows" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userId" label="买家ID" width="110" />
        <el-table-column prop="username" label="买家账号" width="150" />
        <el-table-column prop="reason" label="拉黑原因" min-width="240" />
        <el-table-column prop="createTime" label="时间" width="170" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button text type="danger" @click="remove(row)">解除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && !rows.length" description="暂无黑名单" />
    </div>

    <el-dialog v-model="visible" title="拉黑买家" width="420px">
      <el-form label-width="80px">
        <el-form-item label="买家ID">
          <el-input-number v-model="form.userId" :min="1" />
          <div class="hint">可在订单详情中查看买家ID</div>
        </el-form-item>
        <el-form-item label="原因">
          <el-input v-model="form.reason" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="submit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { addMerchantBlacklist, deleteMerchantBlacklist, getMerchantBlacklist } from '../../api'

const rows = ref([])
const loading = ref(false)
const visible = ref(false)
const form = reactive({ userId: null, reason: '' })

async function load() {
  loading.value = true
  try {
    rows.value = await getMerchantBlacklist()
  } finally {
    loading.value = false
  }
}

async function submit() {
  if (!form.userId) {
    ElMessage.warning('请输入买家ID')
    return
  }
  await addMerchantBlacklist({ userId: form.userId, reason: form.reason })
  ElMessage.success('已拉黑')
  visible.value = false
  form.userId = null
  form.reason = ''
  load()
}

async function remove(row) {
  await deleteMerchantBlacklist(row.id)
  ElMessage.success('已解除')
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

.table-card {
  padding: 10px 18px 18px;
}

.muted {
  color: #64748b;
  font-size: 13px;
}

.hint {
  color: #94a3b8;
  font-size: 12px;
  margin-left: 8px;
}
</style>
