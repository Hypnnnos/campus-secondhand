/**
 * 【文件职责】接口清单：把后端所有 REST 接口封装成函数
 * 【学习提示】重点看导出的函数、请求参数和错误处理。
 */
import request from './request'

// ---------- 认证 ----------
export const getCaptcha = () => request.get('/auth/captcha')
// 登录：成功后返回 { token, user }
export const loginApi = (data) => request.post('/auth/login', data)
export const registerApi = (data) => request.post('/auth/register', data)
export const registerMerchantApi = (data) => request.post('/auth/register/merchant', data)

// ---------- 用户 ----------
export const getProfile = () => request.get('/user/profile')
export const updateProfile = (data) => request.put('/user/profile', data)
export const changePassword = (data) => request.put('/user/password', data)
export const getWallet = () => request.get('/user/wallet')
export const getWalletLogs = (params) => request.get('/user/wallet/logs', { params })
export const getPointsLogs = (params) => request.get('/user/points/logs', { params })

// ---------- 商品 / 公共 ----------
// 商品搜索：keyword、categoryId、minPrice、maxPrice、sortBy、page、size
export const getProducts = (params) => request.get('/products', { params })
export const getProduct = (id) => request.get(`/products/${id}`)
export const getProductReviews = (id) => request.get(`/products/${id}/reviews`)
export const getShop = (merchantId) => request.get(`/shops/${merchantId}`)
export const getCategories = () => request.get('/categories')
export const getBanners = () => request.get('/banners')

// ---------- 商家商品 ----------
export const getMerchantProducts = (params) => request.get('/merchant/products', { params })
export const createProduct = (data) => request.post('/merchant/products', data)
export const updateProduct = (data) => request.put('/merchant/products', data)
export const deleteProduct = (id) => request.delete(`/merchant/products/${id}`)
export const offShelf = (id) => request.put(`/merchant/products/${id}/off`)
export const onShelf = (id) => request.put(`/merchant/products/${id}/on`)

// ---------- 购物车 ----------
export const getCart = () => request.get('/cart')
export const addCart = (data) => request.post('/cart', data)
export const updateCart = (id, quantity) => request.put(`/cart/${id}`, null, { params: { quantity } })
export const removeCart = (id) => request.delete(`/cart/${id}`)
export const clearCart = () => request.delete('/cart')
export const getCartCount = () => request.get('/cart/count')

// ---------- 订单 ----------
// 下单：productId+quantity 直接购买，或 cartItemIds 购物车结算
export const createOrder = (data) => request.post('/orders', data)
export const getOrders = (params) => request.get('/orders', { params })
export const getOrder = (id) => request.get(`/orders/${id}`)
// 确认收货：状态10→20，触发商家结算
export const confirmOrder = (id) => request.put(`/orders/${id}/confirm`)
// 申请退货：只能在自己订单、状态20、24小时内
export const requestReturn = (id, reason) => request.put(`/orders/${id}/return`, { reason })
export const getMerchantOrders = (params) => request.get('/merchant/orders', { params })
// 商家审核退货：pass=true 同意，false 拒绝
export const auditReturn = (id, data) => request.put(`/merchant/orders/${id}/return/audit`, data)
export const getAdminOrders = (params) => request.get('/admin/orders', { params })

// ---------- 评价 ----------
export const createReview = (data) => request.post('/reviews', data)
export const getMerchantReviews = () => request.get('/merchant/reviews')
export const getUserReviews = (id) => request.get(`/users/${id}/reviews`)

// ---------- 后台 ----------
export const getStats = () => request.get('/admin/stats')
export const getUsers = (params) => request.get('/admin/users', { params })
export const auditUser = (id, data) => request.put(`/admin/users/${id}/audit`, data)
export const deleteUser = (id) => request.delete(`/admin/users/${id}`)
export const setMerchantLevel = (id, level) => request.put(`/admin/users/${id}/level`, null, { params: { level } })
export const recharge = (id, data) => request.post(`/admin/users/${id}/recharge`, data)
export const banUser = (id, data) => request.post(`/admin/users/${id}/ban`, data)
export const closeShop = (id) => request.post(`/admin/merchants/${id}/close-shop`)
export const getApplies = (params) => request.get('/admin/merchant-applies', { params })
export const auditApply = (id, data) => request.put(`/admin/merchant-applies/${id}/audit`, data)
export const getAdminProducts = (params) => request.get('/admin/products', { params })
export const auditProduct = (id, data) => request.put(`/admin/products/${id}/audit`, data)
export const getLevels = () => request.get('/admin/levels')
export const updateLevel = (id, data) => request.put(`/admin/levels/${id}`, data)
export const getLogs = (params) => request.get('/admin/logs', { params })
export const getAdminBlacklist = () => request.get('/admin/blacklist')
export const addAdminBlacklist = (data) => request.post('/admin/blacklist', data)
export const deleteBlacklist = (id) => request.delete(`/admin/blacklist/${id}`)
export const getAdminCategories = () => request.get('/admin/categories')
export const saveCategory = (data) => request.post('/admin/categories', data)
export const updateCategory = (id, data) => request.put(`/admin/categories/${id}`, data)
export const deleteCategory = (id) => request.delete(`/admin/categories/${id}`)
export const getAdminBanners = () => request.get('/admin/banners')
export const saveBanner = (data) => request.post('/admin/banners', data)
export const updateBanner = (id, data) => request.put(`/admin/banners/${id}`, data)
export const deleteBanner = (id) => request.delete(`/admin/banners/${id}`)

// ---------- 商家黑名单 ----------
export const getMerchantBlacklist = () => request.get('/merchant/blacklist')
export const addMerchantBlacklist = (data) => request.post('/merchant/blacklist', data)
export const deleteMerchantBlacklist = (id) => request.delete(`/merchant/blacklist/${id}`)

// ---------- 文件 ----------
// 图片上传：用 FormData 传 multipart，返回 { url }
export const uploadFile = (file) => {
  const form = new FormData()
  form.append('file', file)
  return request.post('/files/upload', form, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
