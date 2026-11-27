<!--
  【文件职责】管理员基础配置
  【路由】/admin/settings
  【学习提示】重点看 <script setup> 里的 ref/reactive、接口调用和事件函数。
-->
<template>
  <div class="card settings-card">
    <el-tabs v-model="tab">
      <el-tab-pane label="商家等级与费率" name="levels">
        <el-table :data="levels">
          <el-table-column prop="level" label="等级" width="80">
            <template #default="{ row }">Lv.{{ row.level }}</template>
          </el-table-column>
          <el-table-column prop="name" label="名称" width="140" />
          <el-table-column label="平台费率" width="120">
            <template #default="{ row }">{{ (row.feeRate * 100).toFixed(2) }}%</template>
          </el-table-column>
          <el-table-column prop="minSales" label="最低成交额" width="130" />
          <el-table-column prop="minSatisfaction" label="最低好评率" width="130" />
          <el-table-column prop="description" label="说明" min-width="200" />
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button text type="primary" @click="openLevel(row)">编辑</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="商品分类" name="categories">
        <div class="pane-head">
          <el-button type="primary" :icon="Plus" @click="openCategory()">新增分类</el-button>
        </div>
        <el-table :data="categories">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="name" label="分类名称" width="180" />
          <el-table-column prop="sort" label="排序" width="100" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag size="small" :type="row.status === 1 ? 'success' : 'info'">
                {{ row.status === 1 ? '启用' : '停用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <el-button text type="primary" @click="openCategory(row)">编辑</el-button>
              <el-button text type="danger" @click="removeCategory(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="首页轮播图" name="banners">
        <div class="pane-head">
          <el-button type="primary" :icon="Plus" @click="openBanner()">新增轮播图</el-button>
        </div>
        <el-table :data="banners">
          <el-table-column label="图片" width="180">
            <template #default="{ row }">
              <img :src="row.imageUrl" class="banner-thumb" />
            </template>
          </el-table-column>
          <el-table-column prop="title" label="标题" min-width="200" />
          <el-table-column prop="linkUrl" label="跳转链接" min-width="180" />
          <el-table-column prop="sort" label="排序" width="80" />
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag size="small" :type="row.status === 1 ? 'success' : 'info'">
                {{ row.status === 1 ? '启用' : '停用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <el-button text type="primary" @click="openBanner(row)">编辑</el-button>
              <el-button text type="danger" @click="removeBanner(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="levelVisible" title="编辑商家等级" width="440px">
      <el-form :model="levelForm" label-width="100px">
        <el-form-item label="等级名称"><el-input v-model="levelForm.name" /></el-form-item>
        <el-form-item label="平台费率(%)">
          <el-input-number v-model="levelForm.ratePercent" :min="0" :max="10" :precision="2" :step="0.05" />
        </el-form-item>
        <el-form-item label="最低成交额">
          <el-input-number v-model="levelForm.minSales" :min="0" :step="1000" />
        </el-form-item>
        <el-form-item label="最低好评率">
          <el-input-number v-model="levelForm.minSatisfaction" :min="0" :max="100" />
        </el-form-item>
        <el-form-item label="说明"><el-input v-model="levelForm.description" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="levelVisible = false">取消</el-button>
        <el-button type="primary" @click="saveLevel">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="categoryVisible" :title="categoryForm.id ? '编辑分类' : '新增分类'" width="400px">
      <el-form label-width="80px">
        <el-form-item label="名称"><el-input v-model="categoryForm.name" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="categoryForm.sort" :min="0" /></el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="categoryForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="categoryVisible = false">取消</el-button>
        <el-button type="primary" @click="saveCategoryForm">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="bannerVisible" :title="bannerForm.id ? '编辑轮播图' : '新增轮播图'" width="520px">
      <el-form label-width="90px">
        <el-form-item label="标题"><el-input v-model="bannerForm.title" /></el-form-item>
        <el-form-item label="跳转链接"><el-input v-model="bannerForm.linkUrl" placeholder="/products?categoryId=1" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="bannerForm.sort" :min="0" /></el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="bannerForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="图片">
          <el-button @click="bannerInput.click()">上传图片</el-button>
          <input ref="bannerInput" type="file" accept="image/*" hidden @change="uploadBanner" />
          <img v-if="bannerForm.imageUrl" :src="bannerForm.imageUrl" class="banner-thumb ml" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="bannerVisible = false">取消</el-button>
        <el-button type="primary" @click="saveBannerForm">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  deleteBanner, deleteCategory, getAdminBanners, getAdminCategories, getLevels,
  saveBanner, saveCategory, updateBanner, updateCategory, updateLevel, uploadFile
} from '../../api'

const tab = ref('levels')
const levels = ref([])
const categories = ref([])
const banners = ref([])

const levelVisible = ref(false)
const levelForm = reactive({ id: null, name: '', ratePercent: 0, minSales: 0, minSatisfaction: 0, description: '' })

const categoryVisible = ref(false)
const categoryForm = reactive({ id: null, name: '', sort: 0, status: 1 })

const bannerVisible = ref(false)
const bannerForm = reactive({ id: null, title: '', imageUrl: '', linkUrl: '', sort: 0, status: 1 })
const bannerInput = ref()

async function loadAll() {
  const [l, c, b] = await Promise.all([getLevels(), getAdminCategories(), getAdminBanners()])
  levels.value = l
  categories.value = c
  banners.value = b
}

function openLevel(row) {
  Object.assign(levelForm, {
    id: row.id,
    name: row.name,
    ratePercent: Number(row.feeRate) * 100,
    minSales: Number(row.minSales),
    minSatisfaction: Number(row.minSatisfaction),
    description: row.description
  })
  levelVisible.value = true
}

async function saveLevel() {
  await updateLevel(levelForm.id, {
    name: levelForm.name,
    feeRate: levelForm.ratePercent / 100,
    minSales: levelForm.minSales,
    minSatisfaction: levelForm.minSatisfaction,
    description: levelForm.description
  })
  ElMessage.success('已保存')
  levelVisible.value = false
  loadAll()
}

function openCategory(row) {
  Object.assign(categoryForm, row
    ? { id: row.id, name: row.name, sort: row.sort, status: row.status }
    : { id: null, name: '', sort: 0, status: 1 })
  categoryVisible.value = true
}

async function saveCategoryForm() {
  if (!categoryForm.name) {
    ElMessage.warning('请输入分类名称')
    return
  }
  if (categoryForm.id) {
    await updateCategory(categoryForm.id, categoryForm)
  } else {
    await saveCategory(categoryForm)
  }
  ElMessage.success('已保存')
  categoryVisible.value = false
  loadAll()
}

async function removeCategory(row) {
  await ElMessageBox.confirm(`删除分类「${row.name}」？`, '提示', { type: 'warning' })
  await deleteCategory(row.id)
  ElMessage.success('已删除')
  loadAll()
}

function openBanner(row) {
  Object.assign(bannerForm, row
    ? { id: row.id, title: row.title, imageUrl: row.imageUrl, linkUrl: row.linkUrl, sort: row.sort, status: row.status }
    : { id: null, title: '', imageUrl: '', linkUrl: '', sort: 0, status: 1 })
  bannerVisible.value = true
}

async function uploadBanner(event) {
  const file = event.target.files?.[0]
  if (!file) return
  const data = await uploadFile(file)
  bannerForm.imageUrl = data.url
  event.target.value = ''
}

async function saveBannerForm() {
  if (!bannerForm.title || !bannerForm.imageUrl) {
    ElMessage.warning('请填写标题并上传图片')
    return
  }
  if (bannerForm.id) {
    await updateBanner(bannerForm.id, bannerForm)
  } else {
    await saveBanner(bannerForm)
  }
  ElMessage.success('已保存')
  bannerVisible.value = false
  loadAll()
}

async function removeBanner(row) {
  await ElMessageBox.confirm(`删除轮播图「${row.title}」？`, '提示', { type: 'warning' })
  await deleteBanner(row.id)
  ElMessage.success('已删除')
  loadAll()
}

onMounted(loadAll)
</script>

<style scoped>
.settings-card {
  padding: 10px 22px 22px;
}

.pane-head {
  margin-bottom: 12px;
}

.banner-thumb {
  width: 150px;
  height: 50px;
  object-fit: cover;
  border-radius: 6px;
}

.ml {
  margin-left: 12px;
}
</style>
