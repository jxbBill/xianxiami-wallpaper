package com.xxmserver.controller;

import com.xxmserver.anno.Log;
import com.xxmserver.common.api.Result;
import com.xxmserver.domain.dto.WallpaperClassDTO;
import com.xxmserver.domain.pojo.WallpaperClass;
import com.xxmserver.domain.query.WallpaperClassifyQuery;
import com.xxmserver.service.WallpaperClassService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "壁纸分类", description = "壁纸分类的前后台接口")
@RestController
@RequestMapping("/wallpaperClassify")
public class WallpaperClassController {
    @Autowired
    private WallpaperClassService wallpaperClassService;

    /**
     * 前台获取壁纸分类
     *
     * @return
     */
    @GetMapping("/classify")
    @Operation(summary = "前台：获取壁纸分类", description = "返回所有壁纸分类")
    public Result getWallpaperClassList(WallpaperClassifyQuery wallpaperClassifyQuery) {
        return wallpaperClassService.getWallpaperClassList(wallpaperClassifyQuery);
    }

    //---------------------------------后台---------------------------------

    /**
     * 后台壁纸分类查询
     * @return
     */
    @GetMapping("/wallpaperClassList")
    @Operation(summary = "后台：查询壁纸分类列表", description = "分页查询壁纸分类")
    public Result getWallpaperClassListInBackend(WallpaperClassifyQuery wallpaperClassifyQuery) {
        return wallpaperClassService.getwallpaperClassifyList(wallpaperClassifyQuery);
    }

    /**
     * 后台添加壁纸分类
     * @param wallpaperClassDTO
     * @return
     */
    @Log
    @PostMapping("/addWallpaperClass")
    @Operation(summary = "后台：添加壁纸分类", description = "新增一个壁纸分类")
    public Result addWallpaperClass(@RequestBody WallpaperClassDTO wallpaperClassDTO) {
        return wallpaperClassService.addWallpaperClass(wallpaperClassDTO);
    }

    /**
     * 后台修改壁纸分类
     * @param wallpaperClassDTO
     * @return
     */
    @Log
    @PutMapping("/updateWallpaperClass")
    @Operation(summary = "后台：更新壁纸分类", description = "修改壁纸分类名称或状态")
    public Result updateWallpaperClass(@RequestBody WallpaperClassDTO wallpaperClassDTO) {
        return wallpaperClassService.updateWallpaperClass(wallpaperClassDTO);
    }

    /**
     * 后台删除壁纸分类
     * @param id
     * @return
     */
    @Log
    @DeleteMapping("/deleteWallpaperClass")
    @Operation(summary = "后台：删除壁纸分类", description = "根据ID删除分类")
    public Result deleteWallpaperClass( @Parameter(description = "分类ID") @RequestParam String id) {
        return wallpaperClassService.deleteWallpaperClassById(id);
    }
}
