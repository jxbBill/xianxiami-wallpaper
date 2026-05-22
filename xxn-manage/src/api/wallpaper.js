// 从 utils/requests 中导入 axios 的实例
import request from '@/utils/request.js'

//获取壁纸列表
export const getWallpaperListService = (params) => {
  return request.get('/wallpaper/wallpaperList', {
    params: params
  });
}

//新增壁纸
export const addWallpaperService = (params) => {
  return request.post('/wallpaper/addWallpaper', params)
}

//删除壁纸
export const deleteWallpaperService = (id) => {
  return request.delete(`/wallpaper/deleteWallpaper?id=${id}`)
}

//修改壁纸
export const updateWallpaperService = (params) => {
  return request.put('/wallpaper/updateWallpaper', params)
}

// 新增：根据分类名称搜索壁纸（无分页）
export const searchWallpapersWithoutPaginationService = (params) => {
  return request.get('/wallpaper/searchWallpapers', {
    params: params
  });
};