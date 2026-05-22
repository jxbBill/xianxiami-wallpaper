// 从 utils/requests 中导入 axios 的实例
import request from '@/utils/request.js'

// 登录
export const userLoginService = (loginData) => {
  const params = new URLSearchParams()
  for (let key in loginData) {
    params.append(key, loginData[key])
  }
  return request.post('/admin/login', params)
}

// 获取当前用户信息
export const getUserInfoService = () => {
  return request.get('/admin/userInfo')
}

// 获取后台用户列表（支持 id、username、pageNum、pageSize）
export const getUserListService = (params) => {
    // 使用 URLSearchParams 构建查询参数
  const urlParams = new URLSearchParams()

  if (params.id !== undefined && params.id !== '') {
    urlParams.append('id', params.id)
  }

  if (params.username) {
    urlParams.append('username', params.username)
  }

  urlParams.append('pageNum', params.pageNum)
  urlParams.append('pageSize', params.pageSize)

  return request.get(`/admin/administratorsList?${urlParams.toString()}`)
}

//添加后台用户
export const addAdministratorService = (params) =>{ 
  // 使用 URLSearchParams 构建查询参数
  return request.post('/admin/addAdministrator', params)
}

//修改后台用户
export const updateAdministratorService = (params) => {
  // 使用 URLSearchParams 构建查询参数
  return request.put('/admin/updateByAdministrator', params)
}

//删除后台用户
export const deleteAdministratorService = (id) => {
  // 使用 URLSearchParams 构建查询参数
  return request.delete(`/admin/deleteAdministrator?id=${id}`)
}

//用户修改自己的信息
export const updateUserInfoService = (params) => {
  // 使用 URLSearchParams 构建查询参数
  return request.put('/admin/updateBySelf', params)
}


