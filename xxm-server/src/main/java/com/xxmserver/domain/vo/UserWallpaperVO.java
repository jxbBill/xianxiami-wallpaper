package com.xxmserver.domain.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.xxmserver.handler.JsonListTypeHandler;
import lombok.Data;

import java.util.List;

@Data
public class UserWallpaperVO {
    private String _id; // id
    private String classid; // 分类id
    private Long createTime;// 创建时间
    private String userScore;// 用户评分
    private String classname;// 分类名称
    private String description;// 壁纸描述
    private String nickname;// 发布者昵称
    private String score; //壁纸默认评分
    private String smallPicurl; // 壁纸缩略图
    @TableField(typeHandler = JsonListTypeHandler.class)
    private List<String> tabs;          // 标签组（JSON 类型自动转换为 List）
}
