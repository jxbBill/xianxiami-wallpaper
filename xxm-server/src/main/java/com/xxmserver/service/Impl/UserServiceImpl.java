package com.xxmserver.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xxmserver.common.api.Result;
import com.xxmserver.domain.enums.WallpaperActionType;
import com.xxmserver.domain.pojo.*;
import com.xxmserver.domain.query.UserQuery;
import com.xxmserver.domain.vo.AddressVO;
import com.xxmserver.domain.vo.UserInfoVO;
import com.xxmserver.domain.vo.UserWallpaperVO;
import com.xxmserver.exception.LoginFailedException;
import com.xxmserver.mapper.*;
import com.xxmserver.service.UserService;
import com.xxmserver.util.HttpClientUtil;
import com.xxmserver.util.IPUtils;
import com.xxmserver.util.ThreadLocalUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Autowired
    private WallpaperUserMapper wallpaperUserMapper;
    @Autowired
    private WallpaperMapper wallpaperMapper;
    @Autowired
    private WallpaperDynamicMapper wallpaperDynamicMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private AddressMapper addressMapper;

    /**
     * 获取 我的评分/下载列表
     *
     * @param userQuery
     * @return
     */
    @Override
    public Result getUserWallList(UserQuery userQuery) {
        // 获取当前页码和每页记录数
        int pageNum = userQuery.getPageNum();
        int pageSize = userQuery.getPageSize();

        // 计算偏移量
        int offset = (pageNum - 1) * pageSize;


        //1.首先获取前台的用户id
        Map<String, Object> claims = ThreadLocalUtil.get();
        String userId = (String) claims.get("userID");

        // 2.使用 MyBatis-Plus 的 Wrapper 构建查询条件
        LambdaQueryWrapper<WallpaperUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WallpaperUser::getUserId, userId);
        // 根据userQuery传递的type类型，则添加查询条件
        if (userQuery.getType().equals("score")) {
            queryWrapper.eq(WallpaperUser::getActionType, WallpaperActionType.SCORE);
        } else if (userQuery.getType().equals("download")) {
            queryWrapper.eq(WallpaperUser::getActionType, WallpaperActionType.DOWNLOAD);
        }

        // 3.查询相应的壁纸-用户关联数据
        List<WallpaperUser> wallpaperUserLists = wallpaperUserMapper.selectList(queryWrapper)
                .stream()
                .skip(offset)
                .limit(pageSize)
                .toList();

        //4.获取壁纸id
        List<String> wallpaperIds = wallpaperUserLists.stream().map(WallpaperUser::getWallpaperId).toList();

        //5.通过壁纸id和用户id查询壁纸动态数据 获取id，壁纸id，用户分数
        //5.1 使用 LambdaQueryWrapper 构建查询条件
        LambdaQueryWrapper<WallpaperDynamic> queryWrapper2 = new LambdaQueryWrapper<>();
        queryWrapper2.eq(WallpaperDynamic::getUserId, userId) // 匹配用户ID
                .in(WallpaperDynamic::getWallid, wallpaperIds) // 匹配壁纸ID列表
                .select(WallpaperDynamic::getId, WallpaperDynamic::getWallid, WallpaperDynamic::getUserScore); // 只选择需要的字段

        //5.2 执行查询
        List<WallpaperDynamic> result = wallpaperDynamicMapper.selectList(queryWrapper2);

        //6.根据壁纸id查询壁纸数据
        List<Wallpaper> wallpapers = wallpaperMapper.selectBatchIds(wallpaperIds)
                .stream()
                .skip(offset)
                .limit(pageSize)
                .toList();

        //7.封装VO对象
        //7.1 先将 result 转为 Map<id, WallpaperDynamic>，便于后续快速查找
        Map<String, WallpaperDynamic> dynamicMap = result.stream()
                .collect(Collectors.toMap(
                        WallpaperDynamic::getWallid,  // key
                        item -> item,                  // value
                        (existing, replacement) -> existing  // 或者选择 replacement，或者自定义逻辑
                ));

        //7.2 遍历 wallpapers，将每个壁纸数据转换为 UserWallpaperVO 对象，并设置动态数据
        List<UserWallpaperVO> voList = wallpapers.stream().map(wallpaper -> {
            UserWallpaperVO vo = new UserWallpaperVO();
            BeanUtil.copyProperties(wallpaper, vo);
            WallpaperDynamic dynamic = dynamicMap.get(wallpaper.getId());
            if (dynamic != null) {
                vo.set_id(dynamic.getId());
                vo.setUserScore(dynamic.getUserScore());
            }
            return vo;
        }).toList();

        return Result.success(voList);
    }

    /**
     * 获取用户信息
     *
     * @return
     */
    @Override
    public Result getUserInfo() {
        //1.获取当前登录用户信息，假设userID为1
        Map<String, Object> claims = ThreadLocalUtil.get();
        String userId = (String) claims.get("userID");

        //2.获取用户信息
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        //3.获取用户地址信息
        LambdaQueryWrapper<Address> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Address::getUserId, userId);
        Address address = addressMapper.selectOne(queryWrapper);

        //4.封装VO对象
        UserInfoVO vo = new UserInfoVO();

        // 使用 BeanUtil.copyProperties 复制其他属性
        BeanUtil.copyProperties(user, vo);

        // 设置地址信息
        AddressVO addressVO = new AddressVO();
        BeanUtil.copyProperties(address, addressVO);
        vo.setAddress(addressVO);

        System.out.println(vo);
        return Result.success(vo);
    }

    /**
     * 微信登录
     *
     * @param code
     * @return
     */
    @Override
    public User wxLogin(String code, HttpServletRequest request) {
        String openid = getOpenid(code);
//        System.out.println("openid:" + openid);
        //判断openid是否为空，如果为空表示登录失败，抛出业务异常
        if (openid == null) {
            throw new LoginFailedException("登录失败");
        }

        // 获取当前用户IP和位置信息
        String ip = IPUtils.getClientIP(request);
        JSONObject location = IPUtils.getLocationInfo(request);

        System.out.println("用户IP：" + ip);
        if (location != null) {
            System.out.println("地理位置：" + location.toJSONString());
        }

        // 获取地理位置信息
        String province = location.getString("data");

        //判断当前用户是否为新用户
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getOpenid, openid);
        User user = userMapper.selectOne(queryWrapper);
//        User user = userMapper.getByOpenid(openid);
        // 如果是新用户，自动完成注册
        if (user == null) {
            //向用户表中插入数据
            user = User.builder()
                    .openid(openid)
                    .userName("xxm_user_" + openid.substring(0, 8)) // 添加默认用户名
                    .IP(ip)
                    .build();
            userMapper.insert(user);

            //向地址表中插入数据
            Address address = new Address();
            address.setUserId(openid);
            address.setCountry("中国");
            address.setProvince(province);
            address.setCity("未知");
            addressMapper.insert(address);
        }else {
            //更新用户表中的数据
            user.setIP(ip);
            userMapper.updateById(user);

            //更新地址表
            LambdaQueryWrapper<Address> queryWrapperAddress = new LambdaQueryWrapper<>();
            queryWrapperAddress.eq(Address::getUserId, user.getId());
            Address address = addressMapper.selectOne(queryWrapperAddress);
            address.setCountry("中国");
            address.setProvince(province);
            addressMapper.updateById(address);
        }
        //返回用户对象
        return user;
    }

    /**
     * 调用微信接口服务，获取微信用户的openid
     * ③ 工具类的编写
     *
     * @param code
     * @return
     */

    @Value("${wx.appId}")
    private String appId;

    @Value("${wx.secret}")
    private String secret;

    @Value("${wx.loginUrl}")
    private String loginUrl;

    private String getOpenid(String code) {
        //调用微信接口服务，获得当前微信用户的openid
        Map<String, String> map = new HashMap<>();
        map.put("appid", appId);
        map.put("secret", secret);
        map.put("js_code", code);
        map.put("grant_type", "authorization_code");
        String json = HttpClientUtil.doGet(loginUrl, map);
        JSONObject jsonObject = JSON.parseObject(json);
        String openid = jsonObject.getString("openid");
        return openid;
    }
}
