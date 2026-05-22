package com.xxmserver.domain.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "轮播图数据传输对象")
public class BannerDTO {
    @Schema(description = "轮播图ID", example = "1")
    private String _id;
    @Schema(description = "图片地址", example = "https://example.com/banner.jpg")
    private String picurl; // 图片地址
    @Schema(description = "跳转链接", example = "https://example.com")
    private String url; // 跳转地址
    @Schema(description = "排序编号", example = "1")
    private Integer sort; // 排序
    @Schema(description = "跳转方式", example = "self，miniprogram")
    private String target; // 跳转方式
    @Schema(description = "小程序AppID", example = "wx88dc3f57cb5f2bb1")
    private String appid; // appid
}
