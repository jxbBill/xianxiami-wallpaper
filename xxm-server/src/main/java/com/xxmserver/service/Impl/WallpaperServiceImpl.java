package com.xxmserver.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xxmserver.common.api.Result;
import com.xxmserver.domain.dto.PageDTO;
import com.xxmserver.domain.dto.WallpaperDTO;
import com.xxmserver.domain.enums.WallpaperActionType;
import com.xxmserver.domain.pojo.User;
import com.xxmserver.domain.pojo.Wallpaper;
import com.xxmserver.domain.dto.WallpaperDynamicDTO;
import com.xxmserver.domain.pojo.WallpaperDynamic;
import com.xxmserver.domain.pojo.WallpaperUser;
import com.xxmserver.domain.query.WallpaperQuery;
import com.xxmserver.domain.vo.WallpaperBackendVO;
import com.xxmserver.domain.vo.WallpaperFrontVO;
import com.xxmserver.mapper.*;
import com.xxmserver.service.WallpaperService;
import com.xxmserver.task.wallpaperTask;
import com.xxmserver.util.ImageDownloader;
import com.xxmserver.util.ThreadLocalUtil;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class WallpaperServiceImpl extends ServiceImpl<WallpaperMapper, Wallpaper> implements WallpaperService {
    @Autowired
    private WallpaperMapper wallpaperMapper;

    @Autowired
    private WallpaperDynamicMapper wallpaperDynamicMapper;

    @Autowired
    private WallpaperUserMapper wallpaperUserMapper;

    @Autowired
    private WallpaperClassMapper wallpaperClassMapper;

    @Autowired
    private wallpaperTask wallpaperTask;

    @Autowired
    private UserMapper userMapper;


    /**
     * 前台——根据wallpaperQuery中的查询参数查询壁纸列表
     *
     * @param wallpaperQuery
     * @return
     */
    @Override
    @Cacheable(cacheNames = "wallpaper", key = "'wallpaperListBygetClassId'+#p0.classid+'-page'+#p0.pageNum+'pageSize-'+#p0.pageSize")
    public Result queryWallpaperList(WallpaperQuery wallpaperQuery) {
        // 获取当前页码和每页记录数
        int pageNum = wallpaperQuery.getPageNum();
        int pageSize = wallpaperQuery.getPageSize();

        // 计算偏移量
        int offset = (pageNum - 1) * pageSize;

        // 使用 MyBatis-Plus 的 Wrapper 构建查询条件
        LambdaQueryWrapper<Wallpaper> queryWrapper = new LambdaQueryWrapper<>();
        // 如果有分类id，则添加查询条件
        if (!StringUtils.isEmpty(wallpaperQuery.getClassid())) {
            queryWrapper.eq(Wallpaper::getClassid, wallpaperQuery.getClassid());
        }

        // 手动模拟分页查询
        List<Wallpaper> wallpapers = wallpaperMapper.selectList(queryWrapper)
                .stream()
                .skip(offset)
                .limit(pageSize)
                .toList();

        List<WallpaperFrontVO> voList = wallpapers.stream().map(wallpaper -> {
            WallpaperFrontVO vo = new WallpaperFrontVO();
            BeanUtil.copyProperties(wallpaper, vo);
            vo.set_id(wallpaper.getId());
            vo.setTabs(wallpaper.getTabs());
            return vo;
        }).toList();

        return Result.success(voList);
    }

    /**
     * 前台——获取随机九张壁纸
     *
     * @return
     */
    @Override
    public Result getRandomNineWallpapers() {
//        List<Wallpaper> wallpapers = wallpaperMapper.selectRandomNine();
//
//        List<WallpaperFrontVO> voList = wallpapers.stream().map(wallpaper -> {
//            WallpaperFrontVO vo = new WallpaperFrontVO();
//            BeanUtil.copyProperties(wallpaper, vo);
//            vo.set_id(wallpaper.getId());
//            vo.setTabs(wallpaper.getTabs());
//            return vo;
//        }).toList();

        return Result.success(wallpaperTask.randomWallpaperList);

    }

    /**
     * 前台——根据id获取壁纸
     *
     * @param id
     * @return
     */
    @Override
    @Cacheable(cacheNames = "wallpaper", key = "#id")
    public Result getWallpaperById(String id) {
        //1.根据id查询壁纸
        Wallpaper wallpaper = wallpaperMapper.selectById(id);

        //2.封装VO对象
        WallpaperFrontVO wallpaperFrontVO = new WallpaperFrontVO();
        BeanUtil.copyProperties(wallpaper, wallpaperFrontVO);
        wallpaperFrontVO.set_id(wallpaper.getId());

        return Result.success(wallpaperFrontVO);
    }

    /**
     * 前台——根据关键字搜索壁纸
     *
     * @return
     */
    @Override
    public Result getWallpaperByKeyword(WallpaperQuery wallpaperQuery) {
        // 获取当前页码和每页记录数
        int pageNum = wallpaperQuery.getPageNum();
        int pageSize = wallpaperQuery.getPageSize();

        // 计算偏移量
        int offset = (pageNum - 1) * pageSize;

        // 使用 MyBatis-Plus 的 Wrapper 构建查询条件
        LambdaQueryWrapper<Wallpaper> queryWrapper = new LambdaQueryWrapper<>();

        // 如果有关键字，则添加模糊查询条件
        if (!StringUtils.isEmpty(wallpaperQuery.getKeyword())) {
            queryWrapper.like(Wallpaper::getClassname, wallpaperQuery.getKeyword())
                    .or()
                    .apply("JSON_UNQUOTE(JSON_EXTRACT(tabs, '$')) LIKE CONCAT('%', {0}, '%')", wallpaperQuery.getKeyword());
        }

        // 手动模拟分页查询
        List<Wallpaper> wallpapers = wallpaperMapper.selectList(queryWrapper)
                .stream()
                .skip(offset)
                .limit(pageSize)
                .toList();

        // 转换为 VO 对象
        List<WallpaperFrontVO> voList = wallpapers.stream().map(wallpaper -> {
            WallpaperFrontVO vo = new WallpaperFrontVO();
            BeanUtil.copyProperties(wallpaper, vo);
            vo.set_id(wallpaper.getId());
            vo.setTabs(wallpaper.getTabs());
            return vo;
        }).toList();

        return Result.success(voList);
    }

    /**
     * 前台——更新壁纸分数
     *
     * @param wallpaperDynamicDTO
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class) // 声明事务，任何异常都回滚
    public Result updateWallpaperScore(WallpaperDynamicDTO wallpaperDynamicDTO) {
        //1.获取当前操作者的 id
        Map<String, Object> claims = ThreadLocalUtil.get();
        String userId = (String) claims.get("userID");

        //2.查看该壁纸是否已经评价过
        WallpaperDynamic wallpaperDynamic = wallpaperDynamicMapper.selectByUserIdAndWallId(userId, wallpaperDynamicDTO.getWallId());
        //2.1 如果该壁纸已经评价过，则返回错误
        if (wallpaperDynamic != null && wallpaperDynamic.getUserScore() != null) {
            return Result.error("该壁纸已经评价过");
        }
        //2.2.如果该壁纸下载过但是没有评分过，则更新
        if (wallpaperDynamic != null && wallpaperDynamic.getUserScore() == null) {
            wallpaperDynamic.setUserScore(wallpaperDynamicDTO.getUserScore());
            //更新数据
            int update = wallpaperDynamicMapper.updateById(wallpaperDynamic);
            if (update == 0) {
                return Result.error("失败");
            }
        }

        //2.3.如果壁纸没有下载和评分过，则封装新的 WallpaperDynamic 对象
        if (wallpaperDynamic == null) {
            wallpaperDynamic = new WallpaperDynamic();
            BeanUtil.copyProperties(wallpaperDynamicDTO, wallpaperDynamic);
            wallpaperDynamic.setUserId(userId);
            wallpaperDynamic.setWallid(wallpaperDynamicDTO.getWallId());

            int insert = wallpaperDynamicMapper.insert(wallpaperDynamic);
            if (insert == 0) {
                return Result.error("失败");
            }
        }

        //3.添加“壁纸用户”表中的数据
        WallpaperUser wallpaperUser = new WallpaperUser();
        wallpaperUser.setWallpaperId(wallpaperDynamicDTO.getWallId());
        wallpaperUser.setUserId(userId);
        wallpaperUser.setActionType(WallpaperActionType.SCORE);
        if (wallpaperUserMapper.insert(wallpaperUser) == 0) {
            return Result.error("失败");
        }

        //4.更新用户的评分记录数
        User user = userMapper.selectById(userId);
        user.setScoreSize(user.getScoreSize() + 1);
        userMapper.updateById(user);

        return Result.success();
    }

    /**
     * 前台——下载壁纸
     *
     * @param wallpaperDynamicDTO
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class) // 声明事务，任何异常都回滚
    public Result downloadWallpaper(WallpaperDynamicDTO wallpaperDynamicDTO) {
        //1.获取当前操作者的 id
        Map<String, Object> claims = ThreadLocalUtil.get();
        String userId = (String) claims.get("userID");

        //2.首先根据传递的参数找到壁纸的下载地址
        Wallpaper wallpaper = wallpaperMapper.selectById(wallpaperDynamicDTO.getWallId());
        String imageUrl = wallpaper.getSmallPicurl();

        //3.更新壁纸-用户表 记录用户对壁纸的操作
        WallpaperUser wallpaperUser = new WallpaperUser();
        wallpaperUser.setWallpaperId(wallpaperDynamicDTO.getWallId());
        wallpaperUser.setUserId(userId);
        wallpaperUser.setActionType(WallpaperActionType.DOWNLOAD);

//        System.out.println(wallpaperUser);

        // 先查询是否存在
        WallpaperUser existing = wallpaperUserMapper.selectByUserIdAndWallpaperIdAndActionType(userId, wallpaperDynamicDTO.getWallId(), WallpaperActionType.DOWNLOAD);

        if (existing != null) {
            // 如果已存在，可以选择更新时间或其他字段
            existing.setUpdateTime(LocalDateTime.now());
            wallpaperUserMapper.updateById(existing);
        } else {
            // 否则插入新记录
            wallpaperUser.setUpdateTime(LocalDateTime.now());
            wallpaperUserMapper.insert(wallpaperUser);
        }

        //4.更新壁纸下载次数，从壁纸动态表中进行操作
        WallpaperDynamic wallpaperDynamic = wallpaperDynamicMapper.selectByUserIdAndWallId(userId, wallpaperDynamicDTO.getWallId());
        //如果不存在就插入一条
        if (wallpaperDynamic == null) {
            wallpaperDynamic = new WallpaperDynamic();
            wallpaperDynamic.setUserId(userId);
            wallpaperDynamic.setClassid(wallpaper.getClassid());
            wallpaperDynamic.setWallid(wallpaperDynamicDTO.getWallId());
            wallpaperDynamic.setDownloadCount(1);
            wallpaperDynamicMapper.insert(wallpaperDynamic);
        } else {
            //如果存在就更新下载次数
            wallpaperDynamic.setDownloadCount(wallpaperDynamic.getDownloadCount() + 1);
            wallpaperDynamicMapper.updateById(wallpaperDynamic);
        }

        //5.更新用户下载壁纸的记录
        User user = userMapper.selectById(userId);
        user.setDownloadSize(user.getDownloadSize() + 1);
        userMapper.updateById(user);

        //6.下载图片
        try {
            // 下载图片为输入流
            InputStream imageStream = ImageDownloader.downloadImageAsStream(imageUrl);
            System.out.println(imageStream);

            return Result.success(imageUrl);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("图片下载失败：" + e.getMessage());
        }
    }


    //-----------------------------------------------------------------------------

    /**
     * 后台查询壁纸分页
     *
     * @param wallpaperQuery
     * @return
     */
    @Override
    public Result queryWallpapersPage(WallpaperQuery wallpaperQuery) {
        //1. 创建分页对象
        Page<Wallpaper> page = wallpaperQuery.toMpPageDefaultSortByCreateTimeDesc();

        //2.分页查询
        LambdaQueryWrapper<Wallpaper> queryWrapper = new LambdaQueryWrapper<>();
        if (!StringUtils.isEmpty(wallpaperQuery.getKeyword())) {
            queryWrapper.like(Wallpaper::getDescription, wallpaperQuery.getKeyword());
        }
        if (!StringUtils.isEmpty(wallpaperQuery.getClassname())) {
            queryWrapper.like(Wallpaper::getClassname, wallpaperQuery.getClassname());
        }
        Page<Wallpaper> resultPage = wallpaperMapper.selectPage(page, queryWrapper);

        //3.封装VO结果
        PageDTO<WallpaperBackendVO> dto = PageDTO.of(resultPage, wallpaper -> {
            WallpaperBackendVO wallpaperBackendVO = new WallpaperBackendVO();
            //3.1 复制属性
            BeanUtil.copyProperties(wallpaper, wallpaperBackendVO);
            //3.2 获取壁纸下载量
            wallpaperBackendVO.setDownloadCount(wallpaperDynamicMapper.selectDownloadCountByWallId(wallpaper.getId()));
            //3.3 获取壁纸是否推荐  获取该壁纸所在的壁纸分类，如果是推荐类，则返回true
            wallpaperBackendVO.setIsRecommended(wallpaperClassMapper.isRecommended(wallpaper.getClassid()));

            return wallpaperBackendVO;
        });
        return Result.success(dto);
    }

    /**
     * 后台删除壁纸
     *
     * @param id
     * @return
     */
    @Override
    @CacheEvict(cacheNames = "wallpaper", allEntries = true)
    public Result removeWallpaperById(String id) {
        if (!isAdministrator()) {
            return Result.error("权限不足，只有管理员可以删除壁纸");
        }
        if (wallpaperMapper.deleteById(id) == 0) {
            return Result.error("删除失败");
        }
        return Result.success("删除成功");
    }

    /**
     * 后台添加壁纸
     *
     * @param wallpaperDTO
     * @return
     */
    @Override
    @CacheEvict(cacheNames = "wallpaper", allEntries = true)
    public Result addWallpaper(WallpaperDTO wallpaperDTO) {
        if (!isAdministrator()) {
            return Result.error("权限不足，只有管理员可以添加壁纸");
        }
        Wallpaper wallpaper = new Wallpaper();
        BeanUtil.copyProperties(wallpaperDTO, wallpaper);
        //根据分类名称获取分类id
        String classid = wallpaperClassMapper.selectIdByName(wallpaperDTO.getClassname());
        wallpaper.setClassid(classid);

        //添加壁纸到数据库
        if (wallpaperMapper.insert(wallpaper) == 0) {
            return Result.error("添加失败");
        }
        return Result.success("添加成功");
    }

    /**
     * 后台更新壁纸
     *
     * @param wallpaperDTO
     * @return
     */
    @Override
    @CacheEvict(cacheNames = "wallpaper", allEntries = true)
    public Result updateWallpaper(WallpaperDTO wallpaperDTO) {
        if (!isAdministrator()) {
            return Result.error("权限不足，只有管理员可以更新壁纸");
        }
        //1.根据查询壁纸
        Wallpaper wallpaper = wallpaperMapper.selectById(wallpaperDTO.getId());
        if (wallpaper == null) {
            return Result.error("壁纸不存在");
        }
        //2.封装数据
        BeanUtil.copyProperties(wallpaperDTO, wallpaper);
        wallpaper.setUpdateTime(LocalDateTime.now());

        //3.更新壁纸
        if (wallpaperMapper.updateById(wallpaper) == 0) {
            return Result.error("更新失败");
        }
        return Result.success("更新成功");
    }


    //判断当前用户的权限
    public boolean isAdministrator() {
        Map<String, Object> claims = ThreadLocalUtil.get();
        return (Boolean) claims.get("isAdministrator");
    }
}
