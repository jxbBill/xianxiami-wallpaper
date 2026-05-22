package com.xxmserver.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xxmserver.common.api.Result;
import com.xxmserver.domain.dto.BannerDTO;
import com.xxmserver.domain.dto.PageDTO;
import com.xxmserver.domain.pojo.Banner;
import com.xxmserver.domain.query.BannerQuery;
import com.xxmserver.domain.query.PageQuery;
import com.xxmserver.domain.vo.BannerVO;
import com.xxmserver.mapper.BannerMapper;
import com.xxmserver.service.BannerService;
import com.xxmserver.util.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class BannerServiceImpl extends ServiceImpl<BannerMapper, Banner> implements BannerService {
    @Autowired
    private BannerMapper bannerMapper;

    /**
     * 分页查询轮播图列表
     *
     * @param BannerQuery
     * @return
     */
    @Override
    public Result queryBannersPage(BannerQuery BannerQuery) {

        //1. 创建分页对象
        BannerQuery.setSortBy("sort");
        BannerQuery.setIsAsc(true);
        Page<Banner> page = BannerQuery.toMpPage();

        //2.分页查询
        LambdaQueryWrapper<Banner> queryWrapper=new LambdaQueryWrapper<>();
        if (!StringUtils.isEmpty(BannerQuery.getUrl())){
            queryWrapper.like(Banner::getUrl, BannerQuery.getUrl());
        }
        if (!StringUtils.isEmpty(BannerQuery.getTarget())){
            queryWrapper.like(Banner::getTarget, BannerQuery.getTarget());
        }
        if (!StringUtils.isEmpty(BannerQuery.getAppid())){
            queryWrapper.like(Banner::getAppid, BannerQuery.getAppid());
        }
        Page<Banner> resultPage = bannerMapper.selectPage(page, queryWrapper);

        //3.封装VO结果
        PageDTO<BannerVO> dto = PageDTO.of(resultPage, banner -> {
            BannerVO bannerVO = new BannerVO();
            BeanUtil.copyProperties(banner, bannerVO);
            bannerVO.set_id(banner.getId());
            return bannerVO;
        });

        return Result.success(dto);
    }

    /**
     * 添加轮播图
     *
     * @param bannerDTO
     * @return
     */
    @Override
    @CacheEvict(cacheNames = "banner", allEntries = true)
    public Result addBanner(BannerDTO bannerDTO) {
        // 获取当前登录用户信息
        if (!isAdministrator()) {
            return Result.error("权限不足");
        }
        // 封装数据
        Banner banner = new Banner();
        banner.setUrl(bannerDTO.getUrl());
        banner.setPicurl(bannerDTO.getPicurl());
        banner.setSort(bannerDTO.getSort());
        banner.setTarget(bannerDTO.getTarget());
        banner.setAppid(bannerDTO.getAppid());
        banner.setCreateTime(LocalDateTime.now());
        banner.setUpdateTime(LocalDateTime.now());

        if (bannerMapper.insert(banner) == 0) {
            return Result.error("添加失败");
        }
        return Result.success("添加成功");
    }

    /**
     * 修改轮播图
     *
     * @param bannerDTO
     * @return
     */
    @Override
    @CacheEvict(cacheNames = "banner", allEntries = true)
    public Result updateBanner(BannerDTO bannerDTO) {
        //判断当前用户的权限
        if (!isAdministrator()) {
            return Result.error("权限不足");
        }
        //根据id查询轮播图
        LambdaQueryWrapper<Banner> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Banner::getId, bannerDTO.get_id());
        Banner banner = bannerMapper.selectOne(queryWrapper);
        //封装数据
        BeanUtil.copyProperties(bannerDTO, banner);
        banner.setSort(bannerDTO.getSort());
        banner.setUpdateTime(LocalDateTime.now());

        if (bannerMapper.updateById(banner) == 0) {
            return Result.error("修改失败");
        }
        return Result.success("修改成功");
    }

    /**
     * 删除轮播图
     *
     * @param id
     * @return
     */
    @Override
    @CacheEvict(cacheNames = "banner", allEntries = true)
    public Result removeBannerById(String id) {
        if (!isAdministrator()) {
            return Result.error("权限不足");
        }
        if (bannerMapper.deleteById(id) == 0) {
            return Result.error("删除失败");
        }
        return Result.success("删除成功");
    }

    /**
     * 前台——获取首页轮播图
     *
     * @return
     */
    @Override
    @Cacheable(cacheNames = "banner", key = "'home'")
    public Result getHomeBanner() {
        //获取所有轮播图
        List<Banner> banners = bannerMapper.selectList(null);
        List<BannerVO> bannerVOS = banners.stream().map(banner -> {
            BannerVO bannerVO = new BannerVO();
            BeanUtil.copyProperties(banner, bannerVO);
            bannerVO.set_id(banner.getId());
            return bannerVO;
        }).toList();

        return Result.success(bannerVOS);
    }

    //判断当前用户的权限
    public boolean isAdministrator() {
        Map<String, Object> claims = ThreadLocalUtil.get();
        return (Boolean) claims.get("isAdministrator");
    }
}
