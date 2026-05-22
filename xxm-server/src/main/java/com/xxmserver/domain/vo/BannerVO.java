package com.xxmserver.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BannerVO  implements Serializable {

    /**
     *  轮播图 id
     */
    private String _id;

    /**
     * 链接跳转地址
     */
    private String url;

    /**
     * 排序字段，默认值为 0
     */
    private Integer sort;

    /**
     * 缩略图URL
     */
    private String picurl;

    /**
     * 跳转方式，默认：self，外站：miniProgram
     */
    private String target;

    /**
     * 小程序AppID，可为空
     */
    private String appid;

    /**
     * 海报创建时间，默认值为当前时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 海报最后更新时间，默认值为当前时间，并在记录更新时自动更新
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

}
