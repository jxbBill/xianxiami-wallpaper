package com.xxmserver.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "壁纸动态操作参数对象")
public class WallpaperDynamicDTO {
    @Schema(description = "分类ID", example = "1")
    private String classid;         // 壁纸所属分类ID
    @Schema(description = "壁纸ID", example = "1")
    private String wallId;          // 壁纸ID
    @Schema(description = "用户评分", example = "4.8")
    private String userScore;       // 用户评分
}
