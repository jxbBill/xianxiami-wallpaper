// 从 utils/requests 中导入 axios 的实例
import request from '@/utils/request.js'

// 获取新闻资讯列表
export const getNoticeListService = (params) => {
  return request.get('/notice/noticeList',{
    params: params
  })
}
// 新增新闻资讯
export const addNoticeService = (params) => {
  return request.post('/notice/addNotice', params)
}

// 删除新闻资讯
export const deleteNoticeService = (id) => {
  return request.delete(`/notice/removeNoticeById?id=${id}`)
}

// 修改新闻资讯
export const updateNoticeService = (params) => {
  return request.put('/notice/updateNotice', params)
}

// 搜索新闻资讯
export const searchNoticesWithoutPaginationService = (params) => {
  return request.get('/notice/searchNoticesWithoutPagination', {
    params: params
  })
}