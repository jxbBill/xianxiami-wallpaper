package com.xxmserver.controller;
import com.xxmserver.common.api.Result;
import com.xxmserver.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/dashboard")
@Tag(name = "后台主面板接口", description = "控制台统计相关接口")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /**
     * 获取壁纸分类占比
     *
     * @return
     */
    @GetMapping("/wallpaperClassPrecent")
    @Operation(summary = "后台：获取壁纸分类占比", description = "返回壁纸分类及对应的数量")
    public Result wallpaperClassPrecent() {
        List<Map<String, Object>> result = dashboardService.getWallpaperClassPrecent();
        return Result.success(result);
    }

    /**
     * 获取下载量前8张壁纸
     *
     * @return
     */
    @GetMapping("/top8Download")
    @Operation(summary = "后台：获取下载量前8张壁纸", description = "返回下载量最高的8张壁纸")
    public Result top8Download() {
        List<Map<String, Object>> result = dashboardService.getTop8Download();
        return Result.success(result);
    }

    /**
     * 获取评分前8张壁纸
     *
     * @return
     */
    @GetMapping("/top8AvgRating")
    @Operation(summary = "后台：获取平均评分前8张壁纸", description = "返回平均评分最高的8张壁纸")
    public Result top8AvgRating() {
        List<Map<String, Object>> result = dashboardService.getTop8AvgRating();
        return Result.success(result);
    }

    /**
     * 获取发布量前8的发布人
     *
     * @return
     */
    @GetMapping("/top8NickName")
    @Operation(summary = "后台：获取发布量前8的发布人", description = "返回发布壁纸最多的8个用户")
    public Result top8NickName() {
        List<Map<String, Object>> result = dashboardService.getTop8NickName();
        return Result.success(result);
    }

    /**
     * 最新上传的5张壁纸
     *
     * @return
     */
    @GetMapping("/latest5Wallpapers")
    @Operation(summary = "后台：最新上传的5张壁纸", description = "返回最近上传的5张壁纸")
    public Result latest5Wallpapers() {
        List<Map<String, Object>> result = dashboardService.getLatest5Wallpapers();
        return Result.success(result);
    }

    /**
     * 管理员近7天操作次数
     * @return
     */
    @GetMapping("/getOperationsCount")
    @Operation(summary = "后台：管理员近7天操作次数", description = "返回最近7天每天的操作次数")
    public Result getOperationsCount() {
        List<Map<String, Object>> result = dashboardService.getOperationsCount();
        return Result.success(result);
    }

    /**
     * 导出数据
     * @param response
     */
    @GetMapping("/exportUserData")
    @Operation(summary = "后台：导出数据", description = "导出数据库中的数据")
    public void export(HttpServletResponse response){
        dashboardService.exportBusinessData(response);
    }
}
