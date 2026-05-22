package com.xxmserver.domain.pojo;

import lombok.Data;

@Data
public class Notice {
    private String id; // 公告ID

    private Integer viewCount; // 阅读次数

    private Long publishDate; // 发布时间（13位时间戳）

    private String title; // 资讯标题

    private String author; // 发布人

    private Boolean isRecommended; // 是否为推荐资讯 (tinyint(1) -> Boolean)

    private Integer articleStatus; // 资讯状态（0草稿，1发布）

    private String content; // 详细资讯内容

}
