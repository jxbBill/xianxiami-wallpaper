package com.xxmserver.domain.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.xxmserver.domain.enums.WallpaperActionType;
import com.xxmserver.handler.WallpaperActionTypeHandler;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户与壁纸的交互记录实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("xxmtb_wallpaperuser") // 指定对应数据库表名
public class WallpaperUser {
    /**
     * 主键ID
     */
    private String id;

    /**
     * 壁纸ID
     */
    private String wallpaperId;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 交互类型：score / download
     */
    @TableField(value = "action_type", typeHandler = WallpaperActionTypeHandler.class)
    private WallpaperActionType actionType;


    /**
     * 创建时间，默认当前时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
