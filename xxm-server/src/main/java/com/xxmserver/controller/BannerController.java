package com.xxmserver.controller;

import com.xxmserver.anno.Log;
import com.xxmserver.common.api.Result;
import com.xxmserver.domain.dto.BannerDTO;
import com.xxmserver.domain.query.BannerQuery;
import com.xxmserver.service.BannerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "轮播图管理", description = "首页轮播图管理接口")
@RestController
@RequestMapping("/banner")
public class BannerController {
    @Autowired
    private BannerService bannerService;

    /**
     * 前台——获取首页轮播图
     *
     * @return
     */
    @GetMapping("/homeBanner")
    @Operation(summary = "前台：获取首页轮播图", description = "返回首页显示的轮播图列表")
    public Result getHomeBanner() {
        return bannerService.getHomeBanner();
    }


    /**
     * 获取轮播图列表
     *
     * @param BannerQuery
     * @return
     */
    @GetMapping("/bannerList")
    @Operation(summary = "后台：分页获取轮播图列表", description = "后台管理用")
    public Result bannersList(BannerQuery BannerQuery) {
        return bannerService.queryBannersPage(BannerQuery);
    }

    /**
     * 添加轮播图
     *
     * @param bannerDTO
     * @return
     */
    @Log
    @PostMapping("/addBanner")
    @Operation(summary = "后台：添加轮播图", description = "上传新的轮播图")
    public Result addBanner(@RequestBody BannerDTO bannerDTO) {
        return bannerService.addBanner(bannerDTO);
    }

    /**
     * 修改轮播图
     *
     * @param bannerDTO
     * @return
     */
    @Log
    @PutMapping("/updateBanner")
    @Operation(summary = "后台：更新轮播图", description = "修改现有轮播图信息")
    public Result updateBanner(@RequestBody BannerDTO bannerDTO) {
        return bannerService.updateBanner(bannerDTO);
    }

    /**
     * 删除轮播图
     *
     * @param id
     * @return
     */
    @Log
    @DeleteMapping("/deleteBanner")
    @Operation(summary = "后台：删除轮播图", description = "根据ID删除轮播图")
    public Result removeBannerById( String id) {
        return bannerService.removeBannerById(id);
    }
}
