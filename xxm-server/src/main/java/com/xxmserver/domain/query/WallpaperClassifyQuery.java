package com.xxmserver.domain.query;

import lombok.Data;

@Data
public class WallpaperClassifyQuery extends PageQuery {
    // 推荐分类，用于首页展示，如果传入了true，pageNum和pageSize将会失效。
    private Boolean select = true;

    private String name;
}
