package com.xxmserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xxmserver.common.api.Result;
import com.xxmserver.domain.dto.NoticeDTO;
import com.xxmserver.domain.pojo.Notice;
import com.xxmserver.domain.query.NoticeQuery;

public interface NoticeService extends IService<Notice> {
    //前台获取壁纸公告列表
    Result getWallNewsList(NoticeQuery noticeQuery);

    //前台获取壁纸公告详情
    Result getWallNewsDetail(String id);

    //后台获取公告列表
    Result getNoticeList(NoticeQuery noticeQuery);

    //后台添加公告
    Result addNotice(NoticeDTO noticeDTO);

    //后台修改公告
    Result updateNotice(NoticeDTO noticeDTO);

    //后台删除公告
    Result removeNoticeById(String id);
}
