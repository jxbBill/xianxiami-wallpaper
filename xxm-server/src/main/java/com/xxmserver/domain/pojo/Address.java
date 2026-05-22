package com.xxmserver.domain.pojo;

import lombok.Data;

@Data
public class Address {
    private String id; // 地址表ID

    private String userId; // 用户ID

    private String country; // 国家

    private String province; // 省份

    private String city; // 城市
}
