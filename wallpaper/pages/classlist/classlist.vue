<template>
	<view class="classlist">
		<!-- 设置骨架屏，当数据加载的时候显示加载状态 -->
		<view class="loadingLayout" v-if="!classList.length && !noData">
			<uni-load-more status="loading"></uni-load-more>
		</view>
		
		<view class="content">
			<navigator :url="'/pages/preview/preview?id='+item._id" class="item" v-for="item in classList" :key="item._id">
				<image :src="item.smallPicurl" mode="aspectFill"></image>
			</navigator>
		</view>
		
		<!-- 触底的时候进行刷新 -->
		<view class="loadingLayout" v-if="classList.length || noData">
			<uni-load-more :status="noData?'noMore':'loading'"></uni-load-more>
		</view>
		
		<view class="safe-area-inset-bottom"></view>
	</view>
</template>

<script setup>
import { ref } from 'vue';
import {onLoad,onUnload,onReachBottom,onShareAppMessage,onShareTimeline} from "@dcloudio/uni-app"
import{apiGetClassList,apiGetHistoryList} from "@/api/apis.js"
import {gotoHome} from "@/utils/common.js"
// 查询参数
const queryParams={
	pageNum:1,
	pageSize:12
}

let pageName;
//判断该类的图片是否都已经请求完了
const noData=ref(false)

onLoad((e)=>{
	//获取转递的参数
	let {id=null,name=null,type=null}=e
	// if(!id) gotoHome()
	if(type) queryParams.type=type
	if(id) queryParams.classid=id

	pageName = name	
	//修改导航标题
	uni.setNavigationBarTitle({
		title:name
	})
	//执行获取分类列表的方法
	getClassList()
})

//关闭页面删除缓存
onUnload(()=>{
	uni.removeStorageSync("storgClassList")
})

//分类中壁纸列表（分类详情）
const classList=ref([])
const getClassList=async ()=>{
	let res
	
	if (queryParams.classid) {
		res=await apiGetClassList(queryParams)
	}
	
	if(queryParams.type){
		res=await apiGetHistoryList(queryParams)
	}
	
	
	classList.value=[...classList.value,...res.data]
	//如果请求的数据小于指定的数据，表示数据已经请求完了，后面就没有数据了
	if(queryParams.pageSize > res.data.length){
		noData.value=true
	}
	uni.setStorageSync("storeClassList",classList.value)
}

//触底刷新操作
onReachBottom(()=>{
	if(noData.value) return
	queryParams.pageNum++
	getClassList()
})

//分享给好友
onShareAppMessage((e)=>{
	return {
		title:"咸虾米壁纸-"+pageName,
		path:"/pages/classlist/classlist?id="+queryParams.classid+"&name="+pageName
	}
})


//分享朋友圈
onShareTimeline(()=>{
	return {
		title:"咸虾米壁纸-"+pageName,
		query:"id="+queryParams.classid+"&name="+pageName
	}
})

</script>

<style lang="scss" scoped>
.classlist{
	.content{
		display: grid;
		grid-template-columns: repeat(3,1fr);
		gap:5rpx;
		padding:5rpx;
		.item{
			height: 440rpx;
			image{
				width: 100%;
				height: 100%;
				display: block;
			}
		}
	}
}
</style>
