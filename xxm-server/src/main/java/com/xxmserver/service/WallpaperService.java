package com.xxmserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xxmserver.common.api.Result;
import com.xxmserver.domain.dto.WallpaperDTO;
import com.xxmserver.domain.dto.WallpaperDynamicDTO;
import com.xxmserver.domain.pojo.Wallpaper;
import com.xxmserver.domain.query.WallpaperQuery;

public interface WallpaperService extends IService<Wallpaper> {
    // 前台根据wallpaperQuery中的查询参数获取壁纸列表
    Result queryWallpaperList(WallpaperQuery wallpaperQuery);
    // 前台查询随机九张壁纸
    Result getRandomNineWallpapers();
    // 前台根据id查询壁纸
    Result getWallpaperById(String id);

    //前台根据关键字查询壁纸
    Result getWallpaperByKeyword(WallpaperQuery wallpaperQuery);

    // 前台设置壁纸评分
    Result updateWallpaperScore(WallpaperDynamicDTO wallpaperDynamicDTO);
    // 前台下载壁纸
    Result downloadWallpaper(WallpaperDynamicDTO wallpaperDynamicDTO);

    //-------------------------------------------------------------------------------
    // 后台查询壁纸分页
    Result queryWallpapersPage(WallpaperQuery wallpaperQuery);

    // 后台删除壁纸
    Result removeWallpaperById(String id);

    // 后台添加壁纸
    Result addWallpaper(WallpaperDTO wallpaperDTO);

    // 后台更新壁纸
    Result updateWallpaper(WallpaperDTO wallpaperDTO);

}
