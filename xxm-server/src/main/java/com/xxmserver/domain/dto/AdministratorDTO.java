package com.xxmserver.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "管理员数据传输对象")
public class AdministratorDTO {
    @Schema(description = "管理员ID（编辑时必填）", example = "1")
    private String id;
    @Schema(description = "管理员用户名", example = "admin")
    private String username;
    @Schema(description = "管理员密码", example = "123456")
    private String password;
    @Schema(description = "管理员头像", example = "https://xxmserver.oss-cn-beijing.aliyuncs.com/avatar/avatar.png")
    private String avatar; // 对应 userPic
    @Schema(description = "管理员状态", example = "true")
    private Boolean status; // 对应 isActive
    @Schema(description = "管理员权限", example = "true")
    private Boolean isAdmin; // 对应 isAdministrator
}

