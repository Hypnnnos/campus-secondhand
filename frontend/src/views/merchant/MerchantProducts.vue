<!--
  【文件职责】商家商品管理
  【路由】/merchant/products
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <div>
    <div class="toolbar card">
      <div class="left">
        <el-select v-model="status" placeholder="全部状态" class="sel" @change="load(1)">
          <el-option label="全部状态" :value="-1" />
          <el-option label="待审核" :value="0" />
          <el-option label="在售" :value="1" />
          <el-option label="交易中" :value="2" />
          <el-option label="已售" :value="3" />
          <el-option label="已下架" :value="4" />
          <el-option label="审核驳回" :value="5" />
        </el-select>
        <el-button :icon="Refresh" @click="load(1)">刷新</el-button>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">发布商品</el-button>
    </div>

    <div class="card table-card">
      <el-table :data="rows" v-loading="loading">
        <el-table-column label="商品" min-width="300">
          <template #default="{ row }">
            <div class="p-cell">
              <img :src="row.coverImage || fallbackImage" />
              <div>
                <div class="p-name">{{ row.name }}</div>
                <div class="muted">{{ row.categoryName }} · {{ row.conditionLevel }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="价格" width="120">
          <template #default="{ row }">
            <span class="price">¥{{ money(row.price) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="sales" label="销量" width="80" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="productStatus(row.status).type" size="small">{{ productStatus(row.status).text }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="170" />
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="row.status === 1" text type="warning" @click="changeStatus(row, 'off')">下架</el-button>
            <el-button v-if="row.status === 4" text type="success" @click="changeStatus(row, 'on')">上架</el-button>
            <el-button text type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination background layout="prev, pager, next" :total="total" :page-size="size"
                       :current-page="page" @current-change="load" />
      </div>
    </div>

    <el-dialog v-model="visible" :title="form.id ? '编辑商品' : '发布商品'" width="640px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="商品名称">
          <el-input v-model="form.name" maxlength="120" />
        </el-form-item>
        <div class="grid-2">
          <el-form-item label="分类">
            <el-select v-model="form.categoryId" placeholder="请选择">
              <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="新旧程度">
            <el-select v-model="form.conditionLevel">
              <el-option v-for="c in conditions" :key="c" :label="c" :value="c" />
            </el-select>
          </el-form-item>
          <el-form-item label="原价">
            <el-input-number v-model="form.originalPrice" :min="0.01" :precision="2" :step="10" />
          </el-form-item>
          <el-form-item label="售价">
            <el-input-number v-model="form.price" :min="0.01" :precision="2" :step="10" />
          </el-form-item>
          <el-form-item label="库存">
            <el-input-number v-model="form.stock" :min="1" />
          </el-form-item>
          <el-form-item label="尺寸规格">
            <el-input v-model="form.size" placeholder="选填" />
          </el-form-item>
        </div>
        <el-form-item label="允许议价">
          <el-switch v-model="form.negotiable" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="使用说明">
          <el-input v-model="form.description" type="textarea" :rows="4" maxlength="1000" show-word-limit />
        </el-form-item>
        <el-form-item label="商品图片">
          <div class="upload-area">
            <el-button :icon="Upload" @click="fileInput.click()">上传图片</el-button>
            <input ref="fileInput" type="file" accept="image/*" multiple hidden @change="onFiles" />
            <div class="img-list">
              <div v-for="(url, index) in form.images" :key="index" class="img-item">
                <img :src="url" />
                <span class="del" @click="removeImage(index)">×</span>
              </div>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存并提交审核</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Upload } from '@element-plus/icons-vue'
import {
  createProduct, deleteProduct, getCategories, getMerchantProducts, offShelf, onShelf,
  updateProduct, uploadFile
} from '../../api'
import { fallbackImage, money, productStatus } from '../../utils/format'

const rows = ref([])
const categories = ref([])
const total = ref(0)
const page = ref(1)
const size = 8
const status = ref(-1)
const loading = ref(false)
const saving = ref(false)
const visible = ref(false)
const fileInput = ref()
const conditions = ['全新', '九成新', '八成新', '七成新', '六成新及以下']

const form = reactive({
  id: null,
  categoryId: null,
  name: '',
  description: '',
  originalPrice: null,
  price: null,
  size: '',
  conditionLevel: '九成新',
  negotiable: 0,
  stock: 1,
  coverImage: '',
  images: []
})

async function load(current = page.value) {
  page.value = current
  loading.value = true
  try {
    const data = await getMerchantProducts({ status: status.value, page: page.value, size })
    rows.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function resetForm() {
  Object.assign(form, {
    id: null, categoryId: null, name: '', description: '', originalPrice: null,
    price: null, size: '', conditionLevel: '九成新', negotiable: 0, stock: 1,
    coverImage: '', images: []
  })
}

function openCreate() {
  resetForm()
  visible.value = true
}

function openEdit(row) {
  Object.assign(form, {
    id: row.id,
    categoryId: row.categoryId,
    name: row.name,
    description: row.description,
    originalPrice: Number(row.originalPrice),
    price: Number(row.price),
    size: row.size,
    conditionLevel: row.conditionLevel,
    negotiable: row.negotiable,
    stock: row.stock,
    coverImage: row.coverImage,
    images: [...(row.images || [])]
  })
  visible.value = true
}

async function onFiles(event) {
  const files = Array.from(event.target.files || [])
  for (const file of files) {
    const data = await uploadFile(file)
    form.images.push(data.url)
    if (!form.coverImage) form.coverImage = data.url
  }
  event.target.value = ''
}

function removeImage(index) {
  form.images.splice(index, 1)
  if (!form.images.length) form.coverImage = ''
}

async function save() {
  if (!form.name || !form.categoryId || !form.price || !form.originalPrice) {
    ElMessage.warning('请填写商品名称、分类、价格')
    return
  }
  saving.value = true
  try {
    const payload = {
      ...form,
      coverImage: form.coverImage || form.images[0],
      images: form.images
    }
    if (form.id) {
      await updateProduct(payload)
      ElMessage.success('修改成功，已重新提交审核')
    } else {
      await createProduct(payload)
      ElMessage.success('发布成功，等待管理员审核')
    }
    visible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function changeStatus(row, type) {
  if (type === 'off') {
    await offShelf(row.id)
    ElMessage.success('已下架')
  } else {
    await onShelf(row.id)
    ElMessage.success('已上架')
  }
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除商品「${row.name}」？`, '提示', { type: 'warning' })
  await deleteProduct(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(async () => {
  categories.value = await getCategories()
  load()
})
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 18px;
  margin-bottom: 16px;
}

.toolbar .left {
  display: flex;
  gap: 10px;
  align-items: center;
}

.sel {
  width: 150px;
}

.table-card {
  padding: 10px 18px 18px;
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

.grid-2 {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 16px;
}

.upload-area {
  width: 100%;
}

.img-list {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 10px;
}

.img-item {
  position: relative;
}

.img-item img {
  width: 84px;
  height: 64px;
  object-fit: cover;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
}

.img-item .del {
  position: absolute;
  right: -6px;
  top: -6px;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: #ef4444;
  color: #fff;
  font-size: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}
</style>
