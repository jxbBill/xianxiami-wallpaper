package com.xxmserver.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "公告/新闻资讯数据传输对象")
public class NoticeDTO {
    @Schema(description = "公告ID", example = "1")
    private String id;
    @Schema(description = "公告标题", example = "系统升级通知")
    private String title;
    @Schema(description = "公告内容", example = "预计今晚进行系统维护，请注意保存工作进度。")
    private String content;
    @Schema(description = "公告状态", example = "published")
    private String articleStatus;
    @Schema(description = "是否推荐", example = "true")
    private Boolean isRecommended;
}
