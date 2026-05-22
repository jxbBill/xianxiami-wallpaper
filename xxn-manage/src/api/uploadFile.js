// 从 utils/requests 中导入 axios 的实例
import request from '@/utils/request.js'

// 上传文件
export const uploadFileService = (data) => {
  return request.post('/upload', data)
}