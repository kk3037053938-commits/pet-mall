import request from './request'

// ---------- 认证 ----------
export const apiRegister = (data) => request.post('/user/auth/register', data)
export const apiLogin = (data) => request.post('/user/auth/login', data)
export const apiProfile = () => request.get('/user/auth/profile')
export const apiUpdateProfile = (data) => request.put('/user/auth/profile', data)
export const apiChangePassword = (data) => request.put('/user/auth/password', data)

// ---------- 浏览 ----------
export const apiCategories = () => request.get('/user/category/list')
export const apiProductPage = (params) => request.get('/user/product/page', { params })
export const apiProductHot = () => request.get('/user/product/hot')
export const apiProductDetail = (id) => request.get(`/user/product/${id}`)
export const apiBanners = () => request.get('/user/banner/list')
export const apiNotices = () => request.get('/user/notice/list')

// ---------- 购物车 ----------
export const apiCartList = () => request.get('/user/cart/list')
export const apiCartAdd = (data) => request.post('/user/cart', data)
export const apiCartUpdate = (id, data) => request.put(`/user/cart/${id}`, data)
export const apiCartCheckAll = (checked) => request.put('/user/cart/check-all', { checked })
export const apiCartDelete = (id) => request.delete(`/user/cart/${id}`)

// ---------- 地址 ----------
export const apiAddressList = () => request.get('/user/address/list')
export const apiAddressAdd = (data) => request.post('/user/address', data)
export const apiAddressUpdate = (id, data) => request.put(`/user/address/${id}`, data)
export const apiAddressDefault = (id) => request.put(`/user/address/${id}/default`)
export const apiAddressDelete = (id) => request.delete(`/user/address/${id}`)

// ---------- 订单 ----------
export const apiOrderCreate = (data) => request.post('/user/order/create', data)
export const apiOrderPage = (params) => request.get('/user/order/page', { params })
export const apiOrderDetail = (orderNo) => request.get(`/user/order/${orderNo}`)
export const apiOrderPay = (orderNo) => request.post(`/user/order/pay/${orderNo}`)
export const apiOrderCancel = (orderNo) => request.post(`/user/order/cancel/${orderNo}`)
export const apiOrderConfirm = (orderNo) => request.post(`/user/order/confirm/${orderNo}`)

// ---------- 收藏 ----------
export const apiFavToggle = (productId) => request.post(`/user/favorite/toggle/${productId}`)
export const apiFavCheck = (productId) => request.get(`/user/favorite/check/${productId}`)
export const apiFavPage = (params) => request.get('/user/favorite/page', { params })
export const apiFavDelete = (id) => request.delete(`/user/favorite/${id}`)

// ---------- 评价 ----------
export const apiCommentAdd = (data) => request.post('/user/comment', data)
export const apiCommentProduct = (productId, params) => request.get(`/user/comment/product/${productId}`, { params })

// ---------- 优惠券 ----------
export const apiCouponAvailable = () => request.get('/user/coupon/available')
export const apiCouponReceive = (couponId) => request.post(`/user/coupon/receive/${couponId}`)
export const apiCouponMy = () => request.get('/user/coupon/my')

// ---------- 上传 ----------
export const apiUpload = (file) => {
  const fd = new FormData()
  fd.append('file', file)
  return request.post('/common/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' } })
}
