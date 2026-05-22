package com.xxmserver.domain.pojo;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data  // 自动生成 getter、setter、toString 等方法
@AllArgsConstructor
@NoArgsConstructor
@TableName("xxmtb_wallpaperclass")
public class WallpaperClass implements Serializable {
    private String id;                  // 分类ID
    private String name;                // 分类名称
    private Integer sort;               // 排序字段，默认值 0
    private String picurl;              // 分类缩略图URL
    private Integer isRecommended;      // 0=推荐, 1=不推荐
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;           // 壁纸创建时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;           // 壁纸最后更新时间
}
