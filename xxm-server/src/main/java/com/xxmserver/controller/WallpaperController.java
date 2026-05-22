package com.xxmserver.controller;

import com.xxmserver.anno.Log;
import com.xxmserver.common.api.Result;
import com.xxmserver.domain.dto.WallpaperDTO;
import com.xxmserver.domain.dto.WallpaperDynamicDTO;
import com.xxmserver.domain.query.WallpaperQuery;
import com.xxmserver.service.WallpaperService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "壁纸管理", description = "壁纸的前台和后台相关操作")
@RestController
@RequestMapping("/wallpaper")
public class WallpaperController {
    @Autowired
    private WallpaperService wallpaperService;

    //-----------------------前端接口-----------------------

    /**
     * 根据分类id获取壁纸列表
     * 前台根据wallpaperQuery中的查询参数获取壁纸列表
     *
     * @param wallpaperQuery
     * @return
     */
    @GetMapping("/wallList")
    @Operation(summary = "前台：获取壁纸列表（分页）", description = "根据分类ID等参数查询壁纸列表",
            responses = {
                    @ApiResponse(responseCode = "200", description = "请求成功", content = @Content(schema = @Schema(implementation = Result.class)))
            })
    public Result getWallpaperList(WallpaperQuery wallpaperQuery) {
        return wallpaperService.queryWallpaperList(wallpaperQuery);
    }


    /**
     * 随机9张壁纸
     * @return
     */
    @GetMapping("/randomWall")
    @Operation(summary = "前台：获取随机9张壁纸", description = "返回9张随机壁纸用于推荐展示")
    public Result getRandomWall() {
        return wallpaperService.getRandomNineWallpapers();
    }

    //根据壁纸ID获取单个壁纸详情
    @GetMapping("/detailWall")
    @Operation(summary = "前台：获取壁纸详情", description = "根据壁纸ID获取详细信息")
    public Result getWallpaperById( @Parameter(description = "壁纸ID") String id) {
        return wallpaperService.getWallpaperById(id);
    }


    //根据关键字搜索壁纸
    @GetMapping("/searchWall")
    @Operation(summary = "前台：搜索壁纸", description = "根据关键字搜索壁纸")
    public Result searchWallpaper(WallpaperQuery wallpaperQuery) {
        return wallpaperService.getWallpaperByKeyword(wallpaperQuery);
    }

    //为壁纸评分，根据分类ID和壁纸ID修改壁纸
    @GetMapping("/setupScore")
    @Operation(summary = "前台：设置壁纸评分", description = "用户对某类壁纸进行评分")
    public Result setupWallpaperScore(
            @Parameter(description = "分类ID")@RequestParam String classid,
            @Parameter(description = "壁纸ID")@RequestParam String wallId,
            @Parameter(description = "评分值")@RequestParam String userScore) {
        WallpaperDynamicDTO wallpaperDynamicDTO = new WallpaperDynamicDTO();
        wallpaperDynamicDTO.setClassid(classid);
        wallpaperDynamicDTO.setWallId(wallId);
        wallpaperDynamicDTO.setUserScore(userScore);
        return wallpaperService.updateWallpaperScore(wallpaperDynamicDTO);
    }

    //壁纸下载（这个应该会放到文件上传下载的类中去写）
    @GetMapping("/downloadWall")
    @Operation(summary = "前台：下载壁纸", description = "记录壁纸下载行为")
    public Result downloadWallpaper(
            @Parameter(description = "分类ID")@RequestParam String classid,
            @Parameter(description = "壁纸ID")@RequestParam String wallId) {
        System.out.println("下载壁纸");
        WallpaperDynamicDTO wallpaperDynamicDTO = new WallpaperDynamicDTO();
        wallpaperDynamicDTO.setClassid(classid);
        wallpaperDynamicDTO.setWallId(wallId);
        System.out.println(wallpaperDynamicDTO);
        return wallpaperService.downloadWallpaper(wallpaperDynamicDTO);
    }


    //-----------------------后台接口-----------------------

    /**
     * 后台获取壁纸列表
     * @param wallpaperQuery
     * @return
     */
    @GetMapping("/wallpaperList")
    @Operation(summary = "后台：分页查询壁纸列表", description = "管理员查看所有壁纸列表")
    public Result wallpaperList(WallpaperQuery wallpaperQuery) {
        return wallpaperService.queryWallpapersPage(wallpaperQuery);
    }

    /**
     * 后台搜索壁纸
     * @param wallpaperQuery
     * @return
     */
    @GetMapping("/searchWallpapers")
    @Operation(summary = "后台：搜索壁纸", description = "根据关键词搜索壁纸")
    public Result  searchWallpapers(WallpaperQuery wallpaperQuery) {
        return wallpaperService.queryWallpapersPage(wallpaperQuery);
    }

    /**
     * 后台删除壁纸
     * @param id
     * @return
     */
    @Log
    @DeleteMapping("/deleteWallpaper")
    @Operation(summary = "后台：删除壁纸", description = "根据ID删除壁纸")
    public Result deleteWallpaper( @Parameter(description = "壁纸ID")String id) {
        return wallpaperService.removeWallpaperById(id);
    }

    /**
     * 后台添加壁纸
     * @param wallpaperDTO
     * @return
     */
    @Log
    @PostMapping("/addWallpaper")
    @Operation(summary = "后台：新增壁纸", description = "添加新的壁纸数据")
    public Result addWallpaper(@RequestBody WallpaperDTO wallpaperDTO) {
        return wallpaperService.addWallpaper(wallpaperDTO);
    }

    /**
     * 后台修改壁纸
     * @param wallpaperDTO
     * @return
     */
    @Log
    @PutMapping("/updateWallpaper")
    @Operation(summary = "后台：更新壁纸", description = "修改已有壁纸信息")
    public Result updateWallpaper(@RequestBody WallpaperDTO wallpaperDTO) {
        return wallpaperService.updateWallpaper(wallpaperDTO);
    }
}
