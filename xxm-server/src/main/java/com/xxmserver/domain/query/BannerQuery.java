package com.xxmserver.domain.query;

import lombok.Data;

@Data
public class BannerQuery extends PageQuery {
    private String url;
    private String target;
    private String appid;

}
