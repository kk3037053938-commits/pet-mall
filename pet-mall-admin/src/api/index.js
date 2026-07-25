import request from './request'

// ---------- 认证 ----------
export const apiLogin = (data) => request.post('/admin/auth/login', data)
export const apiProfile = () => request.get('/admin/auth/profile')

// ---------- 统计 ----------
export const apiStatsOverview = () => request.get('/admin/stats/overview')
export const apiSalesTrend = (days) => request.get('/admin/stats/sales-trend', { params: { days } })
export const apiHotProducts = () => request.get('/admin/stats/hot-products')
export const apiCategoryRatio = () => request.get('/admin/stats/category-ratio')

// ---------- 商品 ----------
export const apiProductPage = (params) => request.get('/admin/product/page', { params })
export const apiProductAdd = (data) => request.post('/admin/product', data)
export const apiProductUpdate = (id, data) => request.put(`/admin/product/${id}`, data)
export const apiProductStatus = (id, status) => request.put(`/admin/product/${id}/status`, { status })
export const apiProductDelete = (id) => request.delete(`/admin/product/${id}`)

// ---------- 分类 ----------
export const apiCategoryList = () => request.get('/admin/category/list')
export const apiCategoryAdd = (data) => request.post('/admin/category', data)
export const apiCategoryUpdate = (id, data) => request.put(`/admin/category/${id}`, data)
export const apiCategoryDelete = (id) => request.delete(`/admin/category/${id}`)

// ---------- 订单 ----------
export const apiOrderPage = (params) => request.get('/admin/order/page', { params })
export const apiOrderDetail = (id) => request.get(`/admin/order/${id}`)
export const apiOrderShip = (id) => request.post(`/admin/order/ship/${id}`)

// ---------- 用户 ----------
export const apiUserPage = (params) => request.get('/admin/user/page', { params })
export const apiUserStatus = (id, status) => request.put(`/admin/user/${id}/status`, { status })

// ---------- 评价 ----------
export const apiCommentPage = (params) => request.get('/admin/comment/page', { params })
export const apiCommentDelete = (id) => request.delete(`/admin/comment/${id}`)

// ---------- 优惠券 ----------
export const apiCouponPage = (params) => request.get('/admin/coupon/page', { params })
export const apiCouponAdd = (data) => request.post('/admin/coupon', data)
export const apiCouponUpdate = (id, data) => request.put(`/admin/coupon/${id}`, data)
export const apiCouponDelete = (id) => request.delete(`/admin/coupon/${id}`)

// ---------- 轮播图 ----------
export const apiBannerList = () => request.get('/admin/banner/list')
export const apiBannerAdd = (data) => request.post('/admin/banner', data)
export const apiBannerUpdate = (id, data) => request.put(`/admin/banner/${id}`, data)
export const apiBannerDelete = (id) => request.delete(`/admin/banner/${id}`)

// ---------- 公告 ----------
export const apiNoticeList = () => request.get('/admin/notice/list')
export const apiNoticeAdd = (data) => request.post('/admin/notice', data)
export const apiNoticeUpdate = (id, data) => request.put(`/admin/notice/${id}`, data)
export const apiNoticeDelete = (id) => request.delete(`/admin/notice/${id}`)

// ---------- 上传 ----------
export const apiUpload = (file) => {
  const fd = new FormData()
  fd.append('file', file)
  return request.post('/common/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' } })
}
