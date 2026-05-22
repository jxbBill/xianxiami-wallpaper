<script>
	export default {		
		onLaunch: function() {
			// console.log('App Launch')
			console.log('App Launch');
			// 检查本地是否已经保存了 token
			const token = uni.getStorageSync('token');
			if (!token) {
			  // 没有 token，跳转到登录页面
			  uni.redirectTo({
				url: '/pages/login/login'
			  });
			} else {
			  // 有 token，跳转到用户页面
			  uni.redirectTo({
				url: '/pages/user/user'
			  });
			}
		},
		onShow: function() {
			console.log('App Show')
		},
		onHide: function() {
			console.log('App Hide')
		}
	}
</script>

<style lang="scss">
@import "common/style/common-style.scss"
</style>
