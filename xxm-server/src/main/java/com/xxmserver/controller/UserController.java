package com.xxmserver.controller;

import com.xxmserver.common.api.Result;
import com.xxmserver.domain.pojo.User;
import com.xxmserver.domain.query.UserQuery;
import com.xxmserver.domain.vo.UserLoginVO;
import com.xxmserver.service.UserService;
import com.xxmserver.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Tag(name = "用户管理", description = "微信用户登录及资料管理")
@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;

    @Autowired
    private RedisTemplate redisTemplate;


    @PostMapping("/login")
    @Operation(summary = "前台：微信用户登录", description = "通过code获取用户token")
    public Result login(@RequestBody Map<String, String> body, HttpServletRequest request) {
        // 微信登录
        String code = body.get("code");
        User user = userService.wxLogin(code,request);
        //为微信用户生成jwt令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put("userID", user.getId());
        String userToken = JwtUtil.genToken(claims);

        // 将 token 存入 Redis，设置与 JWT 相同的过期时间
        ValueOperations<String,String> operations = redisTemplate.opsForValue();
        operations.set(userToken,userToken,2, TimeUnit.HOURS);

        UserLoginVO userLoginVO = UserLoginVO.builder()
                .id(user.getId())
                .openid(user.getOpenid())
                .token(userToken)
                .build();
        return Result.success(userLoginVO);
    }

    /**
     * 获取 我的评分/下载列表
     * @return
     */
    @GetMapping("/userWallList")
    @Operation(summary = "前台：获取用户收藏/下载列表", description = "根据用户ID查询历史记录")
    public Result getUserWallList(UserQuery userQuery) {
        return userService.getUserWallList(userQuery);
    }

    /**
     * 获取 用户信息
     * @return
     */
    @GetMapping("/userInfo")
    @Operation(summary = "前台：获取当前用户信息", description = "从Redis中读取用户信息")
    public Result getUserInfo() {
        return userService.getUserInfo();
    }
}
