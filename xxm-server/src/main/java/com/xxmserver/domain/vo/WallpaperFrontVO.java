package com.xxmserver.domain.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.xxmserver.domain.pojo.Wallpaper;
import com.xxmserver.handler.JsonListTypeHandler;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class WallpaperFrontVO implements Serializable {
    // 添加 _id 属性
    private String _id;
    // 壁纸描述
    private String description;
    private String classid;             // 壁纸所属分类ID
    // // 缩略小图URL
    private String smallPicurl;
    @TableField(typeHandler = JsonListTypeHandler.class)
    private List<String> tabs;          // 标签组（JSON 类型自动转换为 List）
    private String score;               // 壁纸评分
    private String nickname;            // 发布者昵称



}
