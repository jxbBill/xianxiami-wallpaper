// 从 utils/requests 中导入 axios 的实例
import request from '@/utils/request.js'

// 壁纸类别占比
export const getDashboardDataService = () => {
  return request.get('/dashboard/wallpaperClassPrecent')
}

// 下载量前8壁纸
export const getTopDownloadaService = () => {
  return request.get('/dashboard/top8Download')
}

// 用户平均评分前8的壁纸
export const getTopAvgScoreService = () => {
  return request.get('/dashboard/top8AvgRating')
}

// 发布量前8的发布者
export const getTopPublisherService = () => {
  return request.get('/dashboard/top8NickName')
}

//最新上传的5张壁纸
export const getLatestWallpaperService = () => {
  return request.get('/dashboard/latest5Wallpapers')
}

//管理员近7天操作次数
export const getAdminOperationService = () => {
  return request.get('/dashboard/getOperationsCount')
}

//导出近7天的用户数据
export const exportUserDataService = () => {
  return request({
    url: '/dashboard/exportUserData',
    method: 'get',
    responseType: 'blob' // 设置响应类型为 blob
  });
};