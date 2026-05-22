// 从 utils/requests 中导入 axios 的实例
import request from '@/utils/request.js'

//获取壁纸分类列表
export const getWallpaperClassListService=(params)=> {
  return request.get('/wallpaperClassify/wallpaperClassList',{
    params: params    
  })
}

//新增壁纸分类
export const addWallpaperClassService=(params) => {

  return request.post('/wallpaperClassify/addWallpaperClass', params)
}

//修改壁纸分类
export const updateWallpaperClassService=(params)=>  {
  return request.put('/wallpaperClassify/updateWallpaperClass', params)
}

//删除壁纸分类
export const deleteWallpaperClassService=(id) => {
  return request.delete(`/wallpaperClassify/deleteWallpaperClass?id=${id}` )
}