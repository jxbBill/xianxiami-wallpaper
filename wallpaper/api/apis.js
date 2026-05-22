import {request} from "@/utils/request.js"


// 登录接口
export const apiLogin = (code) => {
  return uni.request({
	url: 'http://localhost:8080/user/login',
    method: 'POST',
    data: {
      code
    }
  });
};

//获取轮播图的数据
export function apiGetBanner(){
	return request({
		url:"/banner/homeBanner",
	})
}

//获取公告数据
export function apiGetNotice(data={}){
	return request({
		url:"/notice/wallNewsDetail?id=653507c6466d417a3718e94b",
		data
	})
}

//获取每日推荐壁纸
export function apiGetDayRandom(){
	return request({
		url:"/wallpaper/randomWall",
	})
}

//获取专题精选数据
export function apiGetClassify(data={}){
	return request({
		url:'/wallpaperClassify/classify',
		data
	})
	
}

//分类中壁纸列表（分类详情）
export function apiGetClassList(data={}){
	return request({
		url:"/wallpaper/wallList",
		data
	})
}

//用户对于壁纸进行评分
export function apiGetSetupScore(data={}){
	return request({
		url:"/wallpaper/setupScore",
		data
	})
}


//用户下载壁纸
export function apiWriteDownload(data={}){
	return request({
		url:"/wallpaper/downloadWall",
		data
	})
}

//显示一张壁纸
export function apiDetailWall(data={}){
	return request({
		url:"/wallpaper/detailWall",
		data
	})
}

//用户个人信息
export function apiUserInfo(){
	return request({
		url:"/user/userInfo"
	})
}

//获取我的评分/下载列表
export function apiGetHistoryList(data={}){
	return request({
		url:"/user/userWallList",
		data
	})
}

//获取公告详情
export function apiNoticeDetail(data={}){
	return request({
		url:"/notice/wallNewsDetail",
		data
	})
}

//搜索壁纸
export function apiSearchData(data={}){
	return request({
		url:"/wallpaper/searchWall",
		data
	})
}