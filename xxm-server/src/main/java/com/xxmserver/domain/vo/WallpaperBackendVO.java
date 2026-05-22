package com.xxmserver.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WallpaperBackendVO {
    // 壁纸 id
    private String id;
    // 壁纸缩略图
    private String smallPicurl;
    // 壁纸分类名称
    private String classname;
    // 壁纸描述
    private String description;
    // 壁纸标签 标签组（JSON 类型自动转换为 List）
    private List<String> tabs;
    // 壁纸评分
    private String score;
    // 壁纸下载量
    private String downloadCount;
    // 壁纸是否推荐
    private Boolean isRecommended;
    // 壁纸作者昵称
    private String nickname;
    // 壁纸创建时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String createTime;
    // 壁纸更新时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String updateTime;
}
