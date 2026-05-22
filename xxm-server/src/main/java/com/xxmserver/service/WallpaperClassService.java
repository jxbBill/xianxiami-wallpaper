package com.xxmserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xxmserver.common.api.Result;
import com.xxmserver.domain.dto.WallpaperClassDTO;
import com.xxmserver.domain.pojo.WallpaperClass;
import com.xxmserver.domain.query.WallpaperClassifyQuery;

public interface WallpaperClassService extends IService<WallpaperClass> {

    // 前台查询壁纸分类
    Result getWallpaperClassList(WallpaperClassifyQuery wallpaperClassifyQuery);

    // 后台查询壁纸分类
    Result getwallpaperClassifyList(WallpaperClassifyQuery wallpaperClassifyQuery);

    // 后台添加壁纸分类
    Result addWallpaperClass(WallpaperClassDTO wallpaperClassDTO);

    // 后台修改壁纸分类
    Result updateWallpaperClass(WallpaperClassDTO wallpaperClassDTO);

    // 后台删除壁纸分类
    Result deleteWallpaperClassById(String id);
}
