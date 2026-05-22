package com.xxmserver.domain.vo;

import lombok.Data;

import java.io.Serializable;


@Data
public class WallpaperClassVO implements Serializable {
    private String _id;
    private String name;
    private Integer sort;
    private String picurl;
    private Boolean select;
    private Long updateTime;
}
