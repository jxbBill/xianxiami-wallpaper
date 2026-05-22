import axios from 'axios';
import router from '@/router';
import { ElMessage } from 'element-plus'

// 定义一个变量，记录公共的前缀  ,  baseURL
const baseURL = '/api';
const instance = axios.create({
  baseURL
})
//引入token
import { useTokenStore } from '@/stores/token'

// 请求拦截器
instance.interceptors.request.use(
  function (config) {
  // 在发送请求之前做些什么
  //获取token
  let tokenStore = useTokenStore()
  //通过请求头Authorization携带token
  if (tokenStore.token) {
    config.headers.Authorization = tokenStore.token;
  }
  return config;
}, 
function (error) {
  // 对请求错误做些什么
  return Promise.reject(error);
});

// 响应拦截器
instance.interceptors.response.use(
  function (response) {
    // 检查响应头的 Content-Type 是否为二进制类型
    const contentType = response.headers['content-type'];
    if (
      contentType &&
      (contentType.includes('application/octet-stream') ||
       contentType.includes('application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'))
    ) {
      // 如果是二进制文件，直接返回原始响应
      return response;
    }

    // 统一处理业务状态码
    const data = response.data;
    if (data.errCode === 0) {
      return data; // 返回 data 供后续调用直接使用      
    } else {
      ElMessage.error(data.errMsg || '请求失败');
      return Promise.reject(new Error(data.errMsg || '服务异常'));
    }
  },
  function (error) {
    // 网络错误或 5xx 错误
    if (error.response.status===401) {
      ElMessage.error('请先登录')
      router.push('/login')
    }else{
      ElMessage.error(error.response.data.errMsg || '服务异常')
    }
    return Promise.reject(error);
  }
);

export default instance;