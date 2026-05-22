package com.xxmserver.controller;


import com.xxmserver.anno.Log;
import com.xxmserver.common.api.Result;
import com.xxmserver.domain.dto.AdministratorDTO;
import com.xxmserver.domain.pojo.Administrator;
import com.xxmserver.domain.query.AdministratorQuery;
import com.xxmserver.service.AdministratorService;
import com.xxmserver.util.JwtUtil;
import com.xxmserver.util.Md5Util;
import com.xxmserver.util.ThreadLocalUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/admin")
@Tag(name = "管理员管理", description = "管理员登录、用户管理等接口")
public class AdministratorController {

    @Autowired
    private AdministratorService administratorService;
    @Autowired
    private StringRedisTemplate redisTemplate;

    /**
     * 登录
     *
     * @param username 管理员账户
     * @param password 管理员密码
     * @return
     */
    @PostMapping("/login")
    @Operation(summary = "后台：管理员登录", description = "根据用户名和密码进行登录认证",
            responses = {
                    @ApiResponse(responseCode = "200", description = "登录成功", content = @Content(schema = @Schema(implementation = Result.class))),
                    @ApiResponse(responseCode = "400", description = "用户名或密码错误"),
                    @ApiResponse(responseCode = "403", description = "账户被禁用")
            })
    public Result login(String username, String password) {
        Administrator administrator = administratorService.findAdministratorByUsername(username);
        if (administrator == null) {
            return Result.error("用户不存在");
        }
        if (!Md5Util.checkPassword(password, administrator.getPassword())) {
            return Result.error("密码错误");
        }
        if (!administrator.getIsActive()) {
            return Result.error("用户被禁用");
        }

        //当都成立，登录成功的时候会返回一个token
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", administrator.getId());
        claims.put("username", administrator.getUsername());
        claims.put("isAdministrator", administrator.getIsAdministrator());
        claims.put("isActive", administrator.getIsActive());
        String token = JwtUtil.genToken(claims);

        //存储token到redis中
        ValueOperations<String,String> operations = redisTemplate.opsForValue();
        operations.set(token,token,2, TimeUnit.HOURS);

        Map<String,String> data = new HashMap<>();
        data.put("token",token);

        return Result.success(data);
    }

    /**
     * 获取当前登录用户信息
     * @return
     */
    @GetMapping("/userInfo")
    @Operation(summary = "后台：获取当前登录管理员信息", description = "从 ThreadLocal 中获取当前登录用户信息并返回")
    public Result<Administrator> userInfo() {
        Map<String, Object> user = ThreadLocalUtil.get();
        String username = (String) user.get("username");
        Administrator administrator = administratorService.findAdministratorByUsername(username);
        return Result.success(administrator);
    }

    /**
     * 获取后台用户列表
     *
     * @return
     */
    @GetMapping("/administratorsList")
    @Operation(summary = "后台：分页查询管理员列表", description = "支持条件筛选与分页查询")
    public Result administratorsList(
            @Parameter(description = "分页查询参数", required = true)AdministratorQuery administratorQuery) {
        return administratorService.queryAdministratorsPage(administratorQuery);
    }

    /**
     * 添加后台用户
     *
     * @param adminRequest
     * @return
     */
    @Log
    @PostMapping("/addAdministrator")
    @Operation(summary = "后台：添加管理员", description = "创建一个新的管理员账号")
    public Result addAdministrator(
            @Parameter(description = "管理员信息", required = true)@RequestBody AdministratorDTO adminRequest) {
        //1.参数校验
        if (adminRequest == null || "".equals(adminRequest.getUsername()) || "".equals(adminRequest.getPassword())) {
            return Result.error("用户名或密码不能为空");
        }
        //2.调用service层方法进行添加
        return administratorService.saveAdministrator(adminRequest);
    }

    /**
     * 管理员更新后台用户
     *
     * @param adminRequest
     * @return
     */
    @Log
    @PutMapping("/updateByAdministrator")
    @Operation(summary = "后台：管理员更新用户信息", description = "由管理员修改其他用户的资料")
    public Result updateByAdministrator(
            @Parameter(description = "要更新的管理员信息", required = true) @RequestBody AdministratorDTO adminRequest) {
        return administratorService.updateAdministrator(adminRequest);
    }

    /**
     * 用户自己更新信息
     * @param adminRequest
     * @return
     */
    @Log
    @PutMapping("/updateBySelf")
    @Operation(summary = "后台：后台用户自我更新信息", description = "当前登录用户更新自己的信息")
    public Result updateBySelf(@Parameter(description = "新的管理员信息", required = true)@RequestBody AdministratorDTO adminRequest,
                               @Parameter(description = "当前登录 token", required = true)@RequestHeader("Authorization") String token) {
        //删除redis中的token
        ValueOperations<String, String> operations = redisTemplate.opsForValue();
        operations.getOperations().delete(token);

        return administratorService.updateAdministratorBySelf(adminRequest);
    }

    /**
     * 删除后台用户
     *
     * @param id
     * @return
     */
    @Log
    @DeleteMapping("/deleteAdministrator")
    @Operation(summary = "后台：删除管理员", description = "根据 ID 删除指定管理员")
    public Result deleteAdministrator( @Parameter(description = "管理员ID", required = true, example = "1")Long id) {
        return administratorService.removeAdministratorById(id);
    }
}
