package com.xxmserver.domain.vo;

import lombok.Data;

@Data
public class UserInfoVO {
    private String IP; // 用户IP

    private AddressVO address; // 用户地址

    private int downloadSize; // 下载次数，默认值0

    private int scoreSize; // 评分次数，默认值0

}
