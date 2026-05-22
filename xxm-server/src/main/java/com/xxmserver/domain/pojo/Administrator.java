package com.xxmserver.domain.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 系统管理员实体类，对应数据库表 xxmtn_administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Administrator implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID - 主键，自增
     */
    private String id;

    /**
     * 用户名称
     */
    private String username;

    /**
     * 用户密码
     */
    @JsonIgnore
    private String password;

    /**
     * 用户头像URL
     */
    private String userPic;

    /**
     * 创建者ID
     */
    private String createdBy;

    /**
     * 是否为管理员（1是，0否）
     */
    private Boolean isAdministrator;

    /**
     * 用户状态（1正常，0异常）
     */
    private Boolean isActive;

    /**
     * 用户创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 用户信息更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
