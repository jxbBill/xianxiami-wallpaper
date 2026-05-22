package com.xxmserver.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "壁纸分类数据传输对象")
public class WallpaperClassDTO {
    @Schema(description = "分类ID", example = "1")
    private String id;
    @Schema(description = "分类名称", example = "自然风景")
    private String name;
    @Schema(description = "分类封面图", example = "https://example.com/classify/nature.jpg")
    private String picurl;
    @Schema(description = "排序号", example = "1")
    private Integer sort;
    @Schema(description = "是否推荐", example = "true")
    private Boolean isRecommended;
}
