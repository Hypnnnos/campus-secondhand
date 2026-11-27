<!--
  【文件职责】登录/注册
  【路由】/login
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <div class="login-page">
    <section class="hero">
      <div class="hero-inner">
        <div class="logo">淘</div>
        <h1>让闲置在校园里<br />继续发光</h1>
        <p>教材、数码、运动装备——同校交易，见面自提，省心又环保。</p>
        <ul>
          <li><el-icon><CircleCheck /></el-icon> 实名审核，交易更安心</li>
          <li><el-icon><CircleCheck /></el-icon> 资金托管，确认收货再打款</li>
          <li><el-icon><CircleCheck /></el-icon> 信用评价，好商家看得见</li>
        </ul>
        <div class="hero-foot">淘学集市 · Campus Secondhand</div>
      </div>
    </section>

    <section class="panel">
      <div class="panel-inner">
        <div class="panel-brand">
          <span class="mini-logo">淘</span>
          <b>淘学集市</b>
          <router-link to="/" class="back">返回首页</router-link>
        </div>

        <el-tabs v-model="mode" stretch class="tabs">
          <el-tab-pane label="登录" name="login">
            <el-form ref="loginRef" :model="loginForm" :rules="loginRules" label-position="top" @keyup.enter="doLogin">
              <el-form-item label="账号" prop="username">
                <el-input v-model="loginForm.username" placeholder="请输入账号" size="large" :prefix-icon="User" />
              </el-form-item>
              <el-form-item label="密码" prop="password">
                <el-input v-model="loginForm.password" type="password" show-password placeholder="请输入密码" size="large" :prefix-icon="Lock" />
              </el-form-item>
              <el-button type="primary" size="large" class="submit" :loading="loading" @click="doLogin">登 录</el-button>
              <div class="demo-tip">
                演示账号：admin / buyer1 / merchant1，密码均为 123456
              </div>
            </el-form>
          </el-tab-pane>

          <el-tab-pane label="注册" name="register">
            <el-radio-group v-model="registerType" class="type-switch" @change="onTypeChange">
              <el-radio-button value="USER">普通用户</el-radio-button>
              <el-radio-button value="MERCHANT">商家入驻</el-radio-button>
            </el-radio-group>

            <el-form ref="registerRef" :model="registerForm" :rules="registerRules" label-position="top" class="reg-form">
              <div class="grid-2">
                <el-form-item label="账号" prop="username">
                  <el-input v-model="registerForm.username" placeholder="登录账号" />
                </el-form-item>
                <el-form-item label="密码" prop="password">
                  <el-input v-model="registerForm.password" type="password" show-password placeholder="至少6位" />
                </el-form-item>
                <el-form-item label="姓名" prop="realName">
                  <el-input v-model="registerForm.realName" placeholder="真实姓名" />
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="registerForm.phone" placeholder="11位手机号" maxlength="11" />
                </el-form-item>
                <el-form-item label="城市">
                  <el-input v-model="registerForm.city" placeholder="所在城市" />
                </el-form-item>
                <el-form-item label="性别">
                  <el-radio-group v-model="registerForm.gender">
                    <el-radio :value="1">男</el-radio>
                    <el-radio :value="2">女</el-radio>
                  </el-radio-group>
                </el-form-item>
                <el-form-item label="邮箱">
                  <el-input v-model="registerForm.email" placeholder="选填" />
                </el-form-item>
                <el-form-item label="银行账号">
                  <el-input v-model="registerForm.bankAccount" placeholder="16位数字" maxlength="16" />
                </el-form-item>
              </div>

              <template v-if="registerType === 'MERCHANT'">
                <el-divider content-position="left">商家资质</el-divider>
                <el-form-item label="店铺名称" prop="shopName">
                  <el-input v-model="registerForm.shopName" placeholder="例如：数码小铺" />
                </el-form-item>
                <div class="grid-2">
                  <el-form-item label="营业执照" prop="businessLicense">
                    <div class="upload-box">
                      <el-upload :show-file-list="false" :http-request="uploadLicense" accept="image/*">
                        <el-button :icon="Upload">上传营业执照</el-button>
                      </el-upload>
                      <img v-if="registerForm.businessLicense" :src="registerForm.businessLicense" class="thumb" />
                    </div>
                  </el-form-item>
                  <el-form-item label="身份证" prop="idCard">
                    <div class="upload-box">
                      <el-upload :show-file-list="false" :http-request="uploadIdCard" accept="image/*">
                        <el-button :icon="Upload">上传身份证</el-button>
                      </el-upload>
                      <img v-if="registerForm.idCard" :src="registerForm.idCard" class="thumb" />
                    </div>
                  </el-form-item>
                </div>
              </template>

              <el-form-item label="验证码" prop="captchaCode">
                <div class="captcha-row">
                  <el-input v-model="registerForm.captchaCode" placeholder="请输入图中字符" maxlength="6" />
                  <img v-if="captcha.image" :src="captcha.image" class="captcha" title="点击刷新" @click="refreshCaptcha" />
                  <el-button text @click="refreshCaptcha">换一张</el-button>
                </div>
              </el-form-item>

              <el-button type="primary" size="large" class="submit" :loading="loading" @click="doRegister">
                提交注册
              </el-button>
              <div class="demo-tip">注册后需管理员审核通过，方可登录使用。</div>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </div>
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { CircleCheck, Lock, Upload, User } from '@element-plus/icons-vue'
import { getCaptcha, registerApi, registerMerchantApi, uploadFile } from '../api'
import { useUserStore } from '../stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 登录/注册两个 Tab，默认登录
const mode = ref('login')
const registerType = ref('USER')
const loading = ref(false)
const loginRef = ref()
const registerRef = ref()
const captcha = ref({ key: '', image: '' })

const loginForm = reactive({ username: '', password: '' })
const loginRules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const registerForm = reactive({
  username: '',
  password: '',
  realName: '',
  phone: '',
  email: '',
  city: '杭州',
  gender: 1,
  bankAccount: '',
  captchaCode: '',
  captchaKey: '',
  shopName: '',
  businessLicense: '',
  idCard: ''
})

const registerRules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度需为6-20位', trigger: 'blur' }
  ],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1\d{10}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  captchaCode: [{ required: true, message: '请输入验证码', trigger: 'blur' }],
  shopName: [{ required: true, message: '请输入店铺名称', trigger: 'blur' }]
}

// 刷新验证码：后端返回 { key, image(base64) }，key 要随注册一起提交
async function refreshCaptcha() {
  const data = await getCaptcha()
  captcha.value = data
  registerForm.captchaKey = data.key
}

function onTypeChange() {
  registerRef.value?.clearValidate(['shopName', 'businessLicense', 'idCard'])
}

// 营业执照上传：调 /files/upload，返回 URL 存进表单
async function uploadLicense(options) {
  const data = await uploadFile(options.file)
  registerForm.businessLicense = data.url
  options.onSuccess(data)
}

// 身份证上传：同上
async function uploadIdCard(options) {
  const data = await uploadFile(options.file)
  registerForm.idCard = data.url
  options.onSuccess(data)
}

// 登录：校验表单→调 userStore.login→按角色跳转（管理员/商家/普通用户）
async function doLogin() {
  await loginRef.value.validate()
  loading.value = true
  try {
    const user = await userStore.login(loginForm)
    ElMessage.success('欢迎回来，' + (user.realName || user.username))
    const redirect = route.query.redirect
    if (redirect) {
      router.replace(redirect)
    } else if (user.role === 'ADMIN') {
      router.replace('/admin/dashboard')
    } else if (user.role === 'MERCHANT') {
      router.replace('/merchant/products')
    } else {
      router.replace('/')
    }
  } finally {
    loading.value = false
  }
}

// 注册：普通用户和商家共用这个表单，商家多传营业执照/身份证
async function doRegister() {
  await registerRef.value.validate()
  if (registerType.value === 'MERCHANT' && !registerForm.businessLicense) {
    ElMessage.warning('请上传营业执照')
    return
  }
  if (registerType.value === 'MERCHANT' && !registerForm.idCard) {
    ElMessage.warning('请上传身份证')
    return
  }
  loading.value = true
  try {
    if (registerType.value === 'MERCHANT') {
      await registerMerchantApi(registerForm)
    } else {
      await registerApi(registerForm)
    }
    ElMessage.success('注册成功，请等待管理员审核')
    mode.value = 'login'
    loginForm.username = registerForm.username
  } finally {
    loading.value = false
    refreshCaptcha()
  }
}

onMounted(refreshCaptcha)
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1.05fr 1fr;
}

.hero {
  background: radial-gradient(circle at 20% 20%, #14b8a6 0, #0f766e 42%, #0b3b39 100%);
  color: #fff;
  display: flex;
  align-items: center;
  padding: 60px 8vw;
  position: relative;
  overflow: hidden;
}

.hero::after {
  content: '';
  position: absolute;
  width: 420px;
  height: 420px;
  border-radius: 50%;
  border: 60px solid rgba(255, 255, 255, 0.06);
  right: -160px;
  bottom: -160px;
}

.hero-inner {
  max-width: 480px;
  position: relative;
  z-index: 1;
}

.logo {
  width: 58px;
  height: 58px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.16);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 30px;
}

.hero h1 {
  font-size: 42px;
  line-height: 1.25;
  margin: 0 0 18px;
  letter-spacing: 2px;
}

.hero p {
  color: rgba(255, 255, 255, 0.86);
  line-height: 1.9;
  font-size: 15px;
}

.hero ul {
  list-style: none;
  padding: 10px 0 0;
  margin: 0;
}

.hero li {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 7px 0;
  color: rgba(255, 255, 255, 0.92);
  font-size: 14px;
}

.hero-foot {
  margin-top: 44px;
  color: rgba(255, 255, 255, 0.5);
  font-size: 12px;
  letter-spacing: 2px;
}

.panel {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 24px;
  background: #f6f8f7;
}

.panel-inner {
  width: min(460px, 100%);
  background: #fff;
  border-radius: 20px;
  padding: 30px 34px 34px;
  box-shadow: 0 24px 60px rgba(15, 118, 110, 0.12);
}

.panel-brand {
  display: flex;
  align-items: center;
  gap: 9px;
  margin-bottom: 18px;
  font-size: 17px;
}

.mini-logo {
  width: 30px;
  height: 30px;
  border-radius: 9px;
  background: linear-gradient(135deg, #0f766e, #2dd4bf);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
}

.back {
  margin-left: auto;
  font-size: 13px;
  color: #64748b;
}

.back:hover {
  color: var(--brand);
}

.tabs :deep(.el-tabs__item) {
  font-size: 16px;
}

.submit {
  width: 100%;
  margin-top: 6px;
}

.demo-tip {
  margin-top: 16px;
  font-size: 12px;
  color: #94a3b8;
  text-align: center;
  line-height: 1.7;
}

.type-switch {
  margin-bottom: 14px;
}

.reg-form {
  max-height: 56vh;
  overflow-y: auto;
  padding-right: 6px;
}

.grid-2 {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 14px;
}

.captcha-row {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
}

.captcha {
  height: 40px;
  border-radius: 8px;
  cursor: pointer;
  border: 1px solid #e2e8f0;
}

.upload-box {
  display: flex;
  align-items: center;
  gap: 10px;
}

.thumb {
  width: 70px;
  height: 46px;
  object-fit: cover;
  border-radius: 6px;
}

@media (max-width: 900px) {
  .login-page {
    grid-template-columns: 1fr;
  }
  .hero {
    display: none;
  }
}
</style>
