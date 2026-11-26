export const money = (value) => Number(value || 0).toFixed(2)

const orderStatusMap = {
  10: { text: '待收货', type: 'warning' },
  20: { text: '已完成', type: 'success' },
  30: { text: '退货中', type: 'danger' },
  40: { text: '已退货', type: 'info' },
  50: { text: '已取消', type: 'info' }
}

const productStatusMap = {
  0: { text: '待审核', type: 'warning' },
  1: { text: '在售', type: 'success' },
  2: { text: '交易中', type: 'primary' },
  3: { text: '已售', type: 'info' },
  4: { text: '已下架', type: 'info' },
  5: { text: '审核驳回', type: 'danger' }
}

const userStatusMap = {
  0: { text: '待审核', type: 'warning' },
  1: { text: '正常', type: 'success' },
  2: { text: '已驳回', type: 'danger' },
  3: { text: '已封禁', type: 'info' }
}

export const orderStatus = (status) => orderStatusMap[status] || { text: '未知', type: 'info' }
export const productStatus = (status) => productStatusMap[status] || { text: '未知', type: 'info' }
export const userStatus = (status) => userStatusMap[status] || { text: '未知', type: 'info' }

export const reviewTypeText = (type) => ({
  PRODUCT: '商品评价',
  MERCHANT: '商家服务',
  BUYER: '买家评价'
}[type] || type)

export const roleText = (role) => ({
  USER: '普通用户',
  MERCHANT: '商家',
  ADMIN: '管理员'
}[role] || role)

export const fallbackImage = 'data:image/svg+xml;utf8,' + encodeURIComponent(
  '<svg xmlns="http://www.w3.org/2000/svg" width="600" height="400"><rect width="600" height="400" fill="#e2e8f0"/><text x="300" y="205" font-size="26" fill="#94a3b8" text-anchor="middle" font-family="sans-serif">暂无图片</text></svg>'
)
