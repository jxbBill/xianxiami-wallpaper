package com.xxmserver.domain.pojo;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data  // 自动生成 getter、setter、toString 等方法
@AllArgsConstructor
@NoArgsConstructor
@TableName("xxmtb_wallpaperdynamic")
public class WallpaperDynamic {
    private String id;              // 动态信息ID
    private String classid;         // 壁纸所属分类ID
    private String wallid;          // 壁纸ID
    private String userId;          // 用户ID
    private String userScore;       // 用户评分
    private Integer downloadCount;  // 壁纸下载次数，默认值 0
}

