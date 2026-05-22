package com.xxmserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xxmserver.common.api.Result;
import com.xxmserver.domain.dto.AdministratorDTO;
import com.xxmserver.domain.pojo.Administrator;
import com.xxmserver.domain.query.AdministratorQuery;
import com.xxmserver.domain.query.PageQuery;

public interface AdministratorService extends IService<Administrator> {
    // 通过用户名查询后台用户
    Administrator findAdministratorByUsername(String username);
    // 后台用户列表
    Result queryAdministratorsPage(AdministratorQuery administratorQuery);
    // 添加后台用户
    Result<String> saveAdministrator(AdministratorDTO adminRequest);

    // 管理员更新后台用户
    Result<String> updateAdministrator(AdministratorDTO adminRequest);

    // 删除后台用户
    Result<String> removeAdministratorById(Long id);

    // 后台用户更新自己
    Result<String> updateAdministratorBySelf(AdministratorDTO adminRequest);
}
