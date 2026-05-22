package com.xxmserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xxmserver.common.api.Result;
import com.xxmserver.domain.pojo.User;
import com.xxmserver.domain.query.UserQuery;
import jakarta.servlet.http.HttpServletRequest;

public interface UserService extends IService<User> {
    // 获取用户壁纸列表
    Result getUserWallList(UserQuery userQuery);

    // 获取用户信息
    Result getUserInfo();

    // 微信用户登录
    User wxLogin(String code, HttpServletRequest request);


}
