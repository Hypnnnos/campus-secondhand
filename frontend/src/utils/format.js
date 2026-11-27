/**
 * 【文件职责】格式化工具：金额、订单状态、商品状态、角色、图片兜底
 * 【学习提示】重点看导出的函数、请求参数和错误处理。
 */
// 金额格式化：null/undefined 当 0，统一保留两位小数
// 用法：money(order.payAmount) → "78.00"
export const money = (value) => Number(value || 0).toFixed(2)

// 订单状态：数字 → 中文 + Element Plus 标签颜色
// 后端存的是 10/20/30/40/50，前端不要直接显示数字
const orderStatusMap = {
  10: { text: '待收货', type: 'warning' },
  20: { text: '已完成', type: 'success' },
  30: { text: '退货中', type: 'danger' },
  40: { text: '已退货', type: 'info' },
  50: { text: '已取消', type: 'info' }
}

// 商品状态：0待审核、1在售、2交易中、3已售、4已下架、5驳回
const productStatusMap = {
  0: { text: '待审核', type: 'warning' },
  1: { text: '在售', type: 'success' },
  2: { text: '交易中', type: 'primary' },
  3: { text: '已售', type: 'info' },
  4: { text: '已下架', type: 'info' },
  5: { text: '审核驳回', type: 'danger' }
}

// 用户状态：0待审核、1正常、2驳回、3封禁
const userStatusMap = {
  0: { text: '待审核', type: 'warning' },
  1: { text: '正常', type: 'success' },
  2: { text: '已驳回', type: 'danger' },
  3: { text: '已封禁', type: 'info' }
}

// 查订单状态；查不到返回“未知”，避免页面报错
export const orderStatus = (status) => orderStatusMap[status] || { text: '未知', type: 'info' }
// 查商品状态
export const productStatus = (status) => productStatusMap[status] || { text: '未知', type: 'info' }
// 查用户状态
export const userStatus = (status) => userStatusMap[status] || { text: '未知', type: 'info' }

// 评价类型：PRODUCT 商品评价 / MERCHANT 商家服务 / BUYER 买家评价
export const reviewTypeText = (type) => ({
  PRODUCT: '商品评价',
  MERCHANT: '商家服务',
  BUYER: '买家评价'
}[type] || type)

// 角色：USER 普通用户 / MERCHANT 商家 / ADMIN 管理员
export const roleText = (role) => ({
  USER: '普通用户',
  MERCHANT: '商家',
  ADMIN: '管理员'
}[role] || role)

// 图片兜底：商品没传封面时显示一张“暂无图片”的 SVG
// 用 data URI，不依赖任何图片文件
export const fallbackImage = 'data:image/svg+xml;utf8,' + encodeURIComponent(
  '<svg xmlns="http://www.w3.org/2000/svg" width="600" height="400"><rect width="600" height="400" fill="#e2e8f0"/><text x="300" y="205" font-size="26" fill="#94a3b8" text-anchor="middle" font-family="sans-serif">暂无图片</text></svg>'
)
