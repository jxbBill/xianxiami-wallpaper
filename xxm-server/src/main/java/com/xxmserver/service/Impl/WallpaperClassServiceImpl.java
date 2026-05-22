package com.xxmserver.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xxmserver.common.api.Result;
import com.xxmserver.domain.dto.PageDTO;
import com.xxmserver.domain.dto.WallpaperClassDTO;
import com.xxmserver.domain.pojo.Wallpaper;
import com.xxmserver.domain.pojo.WallpaperClass;
import com.xxmserver.domain.query.WallpaperClassifyQuery;
import com.xxmserver.domain.vo.WallpaperClassVO;
import com.xxmserver.mapper.WallpaperClassMapper;
import com.xxmserver.service.WallpaperClassService;
import com.xxmserver.util.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

@Service
public class WallpaperClassServiceImpl extends ServiceImpl<WallpaperClassMapper, WallpaperClass> implements WallpaperClassService {

    @Autowired
    private WallpaperClassMapper wallpaperClassMapper;

    /**
     * 前台壁纸分类查询
     *
     * @param wallpaperClassifyQuery
     * @return
     */
    @Override
    @Cacheable(cacheNames = "wallpaperClassList",key = "'wallpaperClassList-page'+#p0.pageNum+'pageSize-'+#p0.pageSize")
    public Result getWallpaperClassList(WallpaperClassifyQuery wallpaperClassifyQuery) {
        // 获取当前页码和每页记录数
        int pageNum = wallpaperClassifyQuery.getPageNum();
        int pageSize = wallpaperClassifyQuery.getPageSize();

        // 计算偏移量
        int offset = (pageNum - 1) * pageSize;

        // 使用 MyBatis-Plus 的 Wrapper 构建查询条件
        LambdaQueryWrapper<WallpaperClass> queryWrapper = new LambdaQueryWrapper<>();
        // 添加查询条件
        if (wallpaperClassifyQuery.getSelect() != null) {
            queryWrapper.eq(WallpaperClass::getIsRecommended, wallpaperClassifyQuery.getSelect());
        }

        // 手动模拟分页查询
        List<WallpaperClass> wallpapers = wallpaperClassMapper.selectList(queryWrapper)
                .stream()
                .skip(offset)
                .limit(pageSize)
                .toList();
        List<WallpaperClassVO> voList = wallpapers.stream().map(wallpaperClass -> {
            WallpaperClassVO vo = new WallpaperClassVO();
            BeanUtil.copyProperties(wallpaperClass, vo);
            vo.set_id(wallpaperClass.getId());
            vo.setSelect(wallpaperClassifyQuery.getSelect());
            // 将 LocalDateTime 转换为 13 位时间戳
            if (wallpaperClass.getUpdateTime() != null) {
                long createTimeTimestamp = wallpaperClass.getUpdateTime().toInstant(ZoneOffset.UTC).toEpochMilli();
                vo.setUpdateTime(createTimeTimestamp); // 假设 VO 中定义了 setCreateTime(long)
            }
            return vo;
        }).toList();
        return Result.success(voList);
    }


    /**
     * 后台壁纸分类查询
     *
     * @param wallpaperClassifyQuery
     * @return
     */
    @Override
    public Result getwallpaperClassifyList(WallpaperClassifyQuery wallpaperClassifyQuery) {
        //1. 创建分页对象
        Page<WallpaperClass> page = wallpaperClassifyQuery.toMpPage();

        //2.分页查询
        LambdaQueryWrapper<WallpaperClass> queryWrapper = new LambdaQueryWrapper<>();
        if (!StringUtils.isEmpty(wallpaperClassifyQuery.getName())){
            queryWrapper.like(WallpaperClass::getName, wallpaperClassifyQuery.getName());
        }
        Page<WallpaperClass> pageData = wallpaperClassMapper.selectPage(page, queryWrapper);

        //3. 封装VO结果
        return Result.success(pageData);
    }

    /**
     * 添加壁纸分类
     *
     * @param wallpaperClassDTO
     * @return
     */
    @Override
    @CacheEvict(cacheNames = "wallpaperClassList", allEntries = true)
    public Result addWallpaperClass(WallpaperClassDTO wallpaperClassDTO) {
        if (!isAdministrator()) {
            return Result.error("权限不足，只有管理员可以添加壁纸分类");
        }
        WallpaperClass wallpaperClass = new WallpaperClass();
        BeanUtil.copyProperties(wallpaperClassDTO, wallpaperClass);

        int insert = wallpaperClassMapper.insert(wallpaperClass);
        if (insert > 0) {
            return Result.success("添加成功");
        }
        return Result.error("添加失败");
    }

    /**
     * 后台修改壁纸分类
     *
     * @param wallpaperClassDTO
     * @return
     */
    @Override
    @CacheEvict(cacheNames = "wallpaperClassList", allEntries = true)
    public Result updateWallpaperClass(WallpaperClassDTO wallpaperClassDTO) {
        if (!isAdministrator()) {
            return Result.error("权限不足，只有管理员可以修改壁纸分类");
        }
        WallpaperClass wallpaperClass = wallpaperClassMapper.selectById(wallpaperClassDTO.getId());
        if (wallpaperClass == null) {
            return Result.error("壁纸分类不存在");
        }
        BeanUtil.copyProperties(wallpaperClassDTO, wallpaperClass);
        wallpaperClass.setUpdateTime(LocalDateTime.now());
        if (wallpaperClassMapper.updateById(wallpaperClass) == 0) {
            return Result.error("更新失败");
        }
        return Result.success("更新成功");
    }

    /**
     * 后台删除壁纸分类
     *
     * @param id
     * @return
     */
    @Override
    @CacheEvict(cacheNames = "wallpaperClassList", allEntries = true)
    public Result deleteWallpaperClassById(String id) {
        if (!isAdministrator()) {
            return Result.error("权限不足，只有管理员可以删除壁纸分类");
        }
        if (wallpaperClassMapper.deleteById(id) == 0) {
            return Result.error("删除失败");
        }
        return Result.success("删除成功");
    }

    //判断当前用户的权限
    public boolean isAdministrator() {
        Map<String, Object> claims = ThreadLocalUtil.get();
        return (Boolean) claims.get("isAdministrator");
    }
}
