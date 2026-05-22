package com.xxmserver.service;

import jakarta.servlet.http.HttpServletResponse;

import java.util.List;
import java.util.Map;

public interface DashboardService {
    //获取壁纸分类占比
    List<Map<String, Object>> getWallpaperClassPrecent();

    //获取最多下载量的前8名
    List<Map<String, Object>> getTop8Download();

    //获取平均评分前8名
    List<Map<String, Object>> getTop8AvgRating();

    //获取发布量前8的发布人
    List<Map<String, Object>> getTop8NickName();

    //获取最新5张壁纸
    List<Map<String, Object>> getLatest5Wallpapers();

    //获取管理员近7天的操作次数
    List<Map<String, Object>> getOperationsCount();

    //导出业务数据
    void exportBusinessData(HttpServletResponse response);
}
