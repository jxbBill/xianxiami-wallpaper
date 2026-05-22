// 从 utils/requests 中导入 axios 的实例
import request from '@/utils/request.js'

//获取轮播图列表
export const getBannerListService = (params) => {
  return request.get('/banner/bannerList',{
    params: {
      ...params,
      pageNum: params.pageNum || 1, // 默认第一页
      pageSize: params.pageSize || 10 // 默认每页10条
    }
  })
}

// 添加轮播图
export const addBannerService = (params) => {
  return request.post('/banner/addBanner', params)
}

// 删除轮播图
export const deleteBannerService = (id) => {
  return request.delete(`/banner/deleteBanner?id=${id}`)
}

// 更新轮播图
export const updateBannerService = ( params) => {
  return request.put(`/banner/updateBanner`, params)
}