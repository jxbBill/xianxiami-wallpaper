package com.xxmserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xxmserver.common.api.Result;
import com.xxmserver.domain.dto.BannerDTO;
import com.xxmserver.domain.pojo.Banner;
import com.xxmserver.domain.query.BannerQuery;
import com.xxmserver.domain.query.PageQuery;

public interface BannerService extends IService<Banner> {
    // 查询轮播图列表
    Result queryBannersPage(BannerQuery BannerQuery);

    // 添加轮播图
    Result addBanner(BannerDTO bannerDTO);

    // 修改轮播图
    Result updateBanner(BannerDTO bannerDTO);

    // 删除轮播图
    Result removeBannerById(String id);

    // 前台——获取首页轮播图
    Result getHomeBanner();
}
