package com.xxmserver.domain.pojo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.xxmserver.handler.JsonListTypeHandler;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Wallpaper {
    private String id;                  // 壁纸ID
    private String description;         // 壁纸描述
    private String classid;             // 壁纸所属分类ID
    private String classname;           // 分类名称
    private String smallPicurl;         // 缩略小图URL
    @TableField(typeHandler = JsonListTypeHandler.class)
    private List<String> tabs;          // 标签组（JSON 类型自动转换为 List）
    private String score;               // 壁纸评分
    private String nickname;            // 发布者昵称
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;           // 壁纸创建时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;           // 壁纸最后更新时间
}

