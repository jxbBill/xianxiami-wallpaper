// const BASE_URL = 'https://tea.qingnian8.com/api/bizhi';
import {getToken} from '@/utils/auth.js';
const BASE_URL = 'http://localhost:8080';

export function request(config = {}) {
	let {
		url,
		data = {},
		method = "GET",
		header = {}
	} = config

	url = BASE_URL + url

	// 获取 token 并添加到 header
	const token = getToken();
	if (token) {
		header['Authorization'] = token;
	}

	// header['access-key'] = "jxbbxjjxbbxj"


	return new Promise((resolve, reject) => {
		uni.request({
			url,
			data,
			method,
			header,
			success: res => {
				if (res.data.errCode === 0) {
					resolve(res.data)
				} else if (res.data.errCode === 400) {
					uni.showModal({
						title: "错误提示",
						content: res.data.errMsg,
						showCancel: false
					})
					reject(res.data)
				} else {
					uni.showToast({
						title: res.data.errMsg,
						icon: "none"
					})
					reject(res.data)
				}
			},
			fail: err => {
				reject(err)
			}
		})
	})
}