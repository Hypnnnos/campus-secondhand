<!--
  【文件职责】管理员黑名单
  【路由】/admin/blacklist
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <div>
    <div class="toolbar card">
      <div class="muted">平台级黑名单对所有商家生效；商家也可自行拉黑买家。</div>
      <el-button type="primary" :icon="Plus" @click="visible = true">平台拉黑</el-button>
    </div>

    <div class="card table-card">
      <el-table :data="rows" v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="范围" width="140">
          <template #default="{ row }">
            <el-tag size="small" :type="row.merchantId === 0 ? 'danger' : 'warning'">
              {{ row.merchantId === 0 ? '平台级' : (row.shopName || '商家') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="userId" label="买家ID" width="100" />
        <el-table-column prop="username" label="买家账号" width="140" />
        <el-table-column prop="reason" label="原因" min-width="240" />
        <el-table-column prop="createTime" label="时间" width="170" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button text type="danger" @click="remove(row)">解除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="visible" title="平台拉黑买家" width="420px">
      <el-form label-width="80px">
        <el-form-item label="买家ID"><el-input-number v-model="form.userId" :min="1" /></el-form-item>
        <el-form-item label="原因"><el-input v-model="form.reason" type="textarea" :rows="3" /></el-form-item>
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
import { addAdminBlacklist, deleteBlacklist, getAdminBlacklist } from '../../api'

const rows = ref([])
const loading = ref(false)
const visible = ref(false)
const form = reactive({ userId: null, reason: '' })

async function load() {
  loading.value = true
  try {
    rows.value = await getAdminBlacklist()
  } finally {
    loading.value = false
  }
}

async function submit() {
  if (!form.userId) {
    ElMessage.warning('请输入买家ID')
    return
  }
  await addAdminBlacklist({ userId: form.userId, reason: form.reason })
  ElMessage.success('已加入平台黑名单')
  visible.value = false
  form.userId = null
  form.reason = ''
  load()
}

async function remove(row) {
  await deleteBlacklist(row.id)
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
</style>
