package com.xxmserver.domain.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class NoticeDetailVO implements Serializable {
    //资讯ID
    private String _id;
    //浏览次数
    private Integer viewCount;
    //发布时间
    private Long publishDate;
    //资讯状态
    private Integer articleStatus;
    //标题
    private String title;
    //作者
    private String author;
    //是否推荐
    private Boolean select;
    //内容
    private String content;
}
