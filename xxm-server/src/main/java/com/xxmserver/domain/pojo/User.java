package com.xxmserver.domain.pojo;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Builder;
import lombok.Data;

@Data // Lombok 注解，自动生成 getter、setter、toString 等方法
@Builder
public class User {
    private String id; // 用户ID

    private String userName; // 用户名称

    //微信用户唯一标识
    private String openid;

    @TableField(value = "ip")
    private String IP; // 当前用户IP地址

    private int downloadSize; // 下载次数，默认值0

    private int scoreSize; // 评分次数，默认值0
}
