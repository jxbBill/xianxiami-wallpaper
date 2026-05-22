package com.xxmserver.controller;

import com.xxmserver.anno.Log;
import com.xxmserver.common.api.Result;
import com.xxmserver.domain.dto.NoticeDTO;
import com.xxmserver.domain.query.NoticeQuery;
import com.xxmserver.service.NoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
@Tag(name = "公告管理", description = "新闻资讯、公告的前后台接口")
@RestController
@RequestMapping("/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    //-------------------------前台-------------------------

    /**
     * 前台获取壁纸公告列表
     *
     * @param noticeQuery
     * @return
     */
    @GetMapping("/wallNewsList")
    @Operation(summary = "前台：获取壁纸公告列表", description = "分页查询壁纸相关的公告")
    public Result getWallNewsList(NoticeQuery noticeQuery) {
        return noticeService.getWallNewsList(noticeQuery);
    }

    /**
     * 前台获取壁纸公告详情
     *
     * @param id
     * @return
     */
    @GetMapping("/wallNewsDetail")
    @Operation(summary = "前台：获取公告详情", description = "根据ID查看公告内容")
    public Result getWallNewsDetail(@Parameter(description = "公告ID")String id) {
        return noticeService.getWallNewsDetail(id);
    }

    //-------------------------后台-------------------------

    /**
     * 后台获取新闻资讯列表
     *
     * @return
     */
    @GetMapping("/noticeList")
    @Operation(summary = "后台：获取新闻资讯列表", description = "分页查询新闻资讯")
    public Result getNoticeList(NoticeQuery noticeQuery) {
        return noticeService.getNoticeList(noticeQuery);
    }


    /**
     * 后台搜索新闻资讯
     * @param noticeQuery
     * @return
     */
    @GetMapping("/searchNoticesWithoutPagination")
    @Operation(summary = "后台：无分页搜索公告", description = "根据关键词搜索公告")
    public Result searchNoticesWithoutPagination(NoticeQuery noticeQuery) {
        return noticeService.getNoticeList(noticeQuery);
    }

    /**
     * 后台添加新闻资讯
     *
     * @param noticeDTO
     * @return
     */
    @Log
    @PostMapping("/addNotice")
    @Operation(summary = "后台：添加新闻资讯", description = "发布新公告")
    public Result addNotice(@RequestBody NoticeDTO noticeDTO) {
        return noticeService.addNotice(noticeDTO);
    }

    /**
     * 后台修改新闻资讯
     *
     * @param noticeDTO
     * @return
     */
    @Log
    @PutMapping("/updateNotice")
    @Operation(summary = "后台：更新新闻资讯", description = "编辑已有的公告")
    public Result updateNotice(@RequestBody NoticeDTO noticeDTO) {
        return noticeService.updateNotice(noticeDTO);
    }

    /**
     * 后台删除新闻资讯
     *
     * @param id
     * @return
     */
    @Log
    @DeleteMapping("/removeNoticeById")
    @Operation(summary = "后台：删除新闻资讯", description = "根据ID删除公告")
    public Result removeNoticeById(@Parameter(description = "公告ID") String id) {
        return noticeService.removeNoticeById(id);
    }
}
