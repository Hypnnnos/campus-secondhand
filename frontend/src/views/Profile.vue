<!--
  【文件职责】个人中心
  【路由】/profile
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <div class="profile-grid">
    <div class="card block">
      <div class="user-head">
        <el-avatar :size="64" class="avatar">{{ (user.realName || user.username || 'U').slice(0, 1) }}</el-avatar>
        <div>
          <h2>{{ user.realName || user.username }}</h2>
          <div class="muted">
            @{{ user.username }} · {{ roleText(user.role) }}
            <el-tag v-if="user.role === 'MERCHANT'" size="small" type="success">Lv.{{ user.merchantLevel }}</el-tag>
          </div>
        </div>
      </div>

      <el-form label-width="90px" class="form">
        <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" maxlength="11" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="城市"><el-input v-model="form.city" /></el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio :value="1">男</el-radio>
            <el-radio :value="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="银行账号"><el-input v-model="form.bankAccount" maxlength="16" /></el-form-item>
        <el-form-item>
          <el-button type="primary" @click="saveProfile">保存资料</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="right">
      <div v-if="user.role === 'MERCHANT'" class="card block">
        <h3>店铺信息</h3>
        <div class="kv"><span>店铺名称</span><b>{{ user.shopName }}</b></div>
        <div class="kv"><span>商家等级</span><b>Lv.{{ user.merchantLevel }}</b></div>
        <div class="kv"><span>服务好评率</span><b>{{ Number(user.satisfaction || 0).toFixed(1) }}%</b></div>
        <div class="kv"><span>累计成交额</span><b>¥{{ money(user.totalSales) }}</b></div>
        <el-button class="mt" type="primary" plain @click="$router.push('/merchant/products')">进入商家中心</el-button>
      </div>

      <div class="card block">
        <h3>修改密码</h3>
        <el-form label-width="80px">
          <el-form-item label="原密码">
            <el-input v-model="pwd.oldPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="新密码">
            <el-input v-model="pwd.newPassword" type="password" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="savePassword">修改密码</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { changePassword, updateProfile } from '../api'
import { money, roleText } from '../utils/format'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const user = ref(userStore.user || {})
const form = reactive({
  realName: '', phone: '', email: '', city: '', gender: 1, bankAccount: ''
})
const pwd = reactive({ oldPassword: '', newPassword: '' })

function fill() {
  const u = userStore.user || {}
  user.value = u
  form.realName = u.realName || ''
  form.phone = u.phone || ''
  form.email = u.email || ''
  form.city = u.city || ''
  form.gender = u.gender || 1
  form.bankAccount = u.bankAccount || ''
}

async function saveProfile() {
  await updateProfile(form)
  await userStore.loadProfile()
  fill()
  ElMessage.success('资料已更新')
}

async function savePassword() {
  if (!pwd.oldPassword || !pwd.newPassword) {
    ElMessage.warning('请填写完整')
    return
  }
  await changePassword(pwd)
  pwd.oldPassword = ''
  pwd.newPassword = ''
  ElMessage.success('密码修改成功')
}

onMounted(async () => {
  await userStore.loadProfile()
  fill()
})
</script>

<style scoped>
.profile-grid {
  display: grid;
  grid-template-columns: 1.2fr 1fr;
  gap: 20px;
  align-items: start;
}

.block {
  padding: 22px 24px;
  margin-bottom: 18px;
}

.user-head {
  display: flex;
  align-items: center;
  gap: 16px;
  padding-bottom: 18px;
  border-bottom: 1px dashed #eef2f1;
  margin-bottom: 18px;
}

.avatar {
  background: linear-gradient(135deg, #0f766e, #2dd4bf);
  font-size: 24px;
}

.user-head h2 {
  margin: 0 0 6px;
}

.kv {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  font-size: 13px;
  color: #64748b;
}

.kv b {
  color: #1f2937;
}

.mt {
  margin-top: 14px;
}

@media (max-width: 900px) {
  .profile-grid {
    grid-template-columns: 1fr;
  }
}
</style>
