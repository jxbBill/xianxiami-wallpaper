package com.xxmserver.domain.query;

import lombok.Data;

@Data
public class NoticeQuery extends PageQuery {
    private Boolean select;

    private String title; // 资讯标题

    private String author; // 发布人
}
