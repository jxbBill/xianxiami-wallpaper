package com.xxmserver.domain.query;

import lombok.Data;

@Data
public class WallpaperQuery extends PageQuery {
    // 分类id
    private String classid;

    // 标签关键字
    private String keyword;

    // 分类名称
    private String classname;
}
