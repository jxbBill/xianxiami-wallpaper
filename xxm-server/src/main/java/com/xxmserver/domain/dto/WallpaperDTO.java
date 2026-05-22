package com.xxmserver.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "壁纸数据传输对象")
@Data
public class WallpaperDTO {
    @Schema(description = "壁纸ID", example = "1")
    private String id;                  // 壁纸ID
    @Schema(description = "壁纸原图URL", example = "https://example.com/wallpaper.jpg")
    private String smallPicurl;         // 缩略小图URL
    @Schema(description = "壁纸描述", example = "这是一个美丽的壁纸")
    private String description;         // 壁纸描述
    @Schema(description = "壁纸标签组", example = "[标签1, 标签2, 标签3]")
    private List<String> tabs;          // 标签组（JSON 类型自动转换为 List）
    @Schema(description = "壁纸评分", example = "4.5")
    private String score;               // 壁纸评分
    @Schema(description = "壁纸分类名称", example = "AI美图")
    private String classname;           // 分类名称
    @Schema(description = "壁纸发布者昵称", example = "张三")
    private String nickname;            // 发布者昵称
}
