package com.xxmserver.domain.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class NoticeListVO implements Serializable {
    private String _id; // 公告ID

    private Integer viewCount; // 阅读次数

    private Long publishDate; // 发布时间（13位时间戳）

    private String title; // 资讯标题

    private String author; // 发布人

    private Boolean select; // 是否为推荐资讯 (tinyint(1) -> Boolean)

}
