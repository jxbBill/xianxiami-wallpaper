package com.xxmserver.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xxmserver.common.api.Result;
import com.xxmserver.domain.dto.PageDTO;
import com.xxmserver.domain.query.AdministratorQuery;
import com.xxmserver.domain.query.PageQuery;
import com.xxmserver.domain.vo.AdministratorVO;
import com.xxmserver.mapper.AdministratorMapper;
import com.xxmserver.domain.dto.AdministratorDTO;
import com.xxmserver.domain.pojo.Administrator;
import com.xxmserver.service.AdministratorService;
import com.xxmserver.util.Md5Util;
import com.xxmserver.util.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class AdministratorServiceImpl extends ServiceImpl<AdministratorMapper, Administrator> implements AdministratorService {
    @Autowired
    private AdministratorMapper administratorMapper;

    /**
     * 根据用户名查询后台用户
     *
     * @param username
     * @return
     */
    @Override
    public Administrator findAdministratorByUsername(String username) {
        LambdaQueryWrapper<Administrator> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Administrator::getUsername, username);
        Administrator administrator = administratorMapper.selectOne(queryWrapper);
        return administrator;
    }

    /**
     * 查询后台用户列表
     *
     * @param administratorQuery
     * @return
     */
    @Override
    public Result queryAdministratorsPage(AdministratorQuery administratorQuery) {

        //1. 创建分页对象 排序条件——按照创建时间排序
        Page<Administrator> page = administratorQuery.toMpPageDefaultSortByCreateTimeDesc();

        //2.分页查询
        LambdaQueryWrapper<Administrator> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasLength(administratorQuery.getUsername())){
            queryWrapper.like(Administrator::getUsername, administratorQuery.getUsername());
        }
        if (StringUtils.hasLength(administratorQuery.getId())){
            queryWrapper.eq(Administrator::getId, administratorQuery.getId());
        }
        Page<Administrator> resultPage = administratorMapper.selectPage(page, queryWrapper);


        //3.封装VO结果
        PageDTO<AdministratorVO> dto = PageDTO.of(resultPage, administrator -> {
            AdministratorVO administratorVO = new AdministratorVO();
            administratorVO.setId(administrator.getId());
            administratorVO.setUsername(administrator.getUsername());
            administratorVO.setAvatar(administrator.getUserPic());
            administratorVO.setStatus(administrator.getIsActive());
            administratorVO.setIsAdmin(administrator.getIsAdministrator());
            administratorVO.setCreatedBy(administrator.getCreatedBy());
            administratorVO.setCreateTime(administrator.getCreateTime());
            administratorVO.setUpdateTime(administrator.getUpdateTime());
            return administratorVO;
        });

        return Result.success(dto);
    }

    /**
     * 添加后台用户
     *
     * @param adminRequest
     * @return
     */
    @Override
    public Result<String> saveAdministrator(AdministratorDTO adminRequest) {
        // 判断用户名是否存在
        if (findAdministratorByUsername(adminRequest.getUsername()) != null) {
            return Result.error("用户已存在");
        }

        // 获取当前登录用户信息
        Map<String, Object> claims = ThreadLocalUtil.get();
        String createdId = (String) claims.get("id");
        if (!isAdministrator()) {
            return Result.error("权限不足，只有管理员可以添加用户");
        }

        // 封装数据
        Administrator administrator = new Administrator();
        administrator.setUsername(adminRequest.getUsername());
        administrator.setPassword(Md5Util.getMD5String("123456"));
        administrator.setUserPic(adminRequest.getAvatar());
        administrator.setCreatedBy(createdId);
        administrator.setIsAdministrator(adminRequest.getIsAdmin());
        administrator.setIsActive(adminRequest.getStatus());

        if (!this.save(administrator)) {
            return Result.error("添加失败");
        }
        return Result.success("添加成功");
    }

    /**
     * 管理员修改后台用户
     *
     * @param adminRequest
     * @return
     */
    @Override
    public Result<String> updateAdministrator(AdministratorDTO adminRequest) {
        // 获取当前登录用户信息
        if (!isAdministrator()) {
            return Result.error("权限不足，只有管理员可以修改用户");
        }
        Administrator administrator = this.getById(adminRequest.getId());
        administrator.setIsAdministrator(adminRequest.getIsAdmin());
        administrator.setIsActive(adminRequest.getStatus());
        administrator.setUpdateTime(LocalDateTime.now());
        if (!this.updateById(administrator)) {
            return Result.error("修改失败");
        }
        return Result.success("修改成功");
    }

    /**
     * 后台用户更新自己
     *
     * @param adminRequest
     * @return
     */
    @Override
    public Result<String> updateAdministratorBySelf(AdministratorDTO adminRequest) {
        Administrator administrator = this.getById(adminRequest.getId());
        administrator.setUsername(adminRequest.getUsername());
        administrator.setPassword(Md5Util.getMD5String(adminRequest.getPassword()));
        administrator.setUserPic(adminRequest.getAvatar());
        administrator.setUpdateTime(LocalDateTime.now());
        if (!this.updateById(administrator)) {
            return Result.error("修改失败");
        }
        return Result.success("修改成功");
    }

    /**
     * 删除后台用户
     *
     * @param id
     * @return
     */
    @Override
    public Result<String> removeAdministratorById(Long id) {
        if (!isAdministrator()) {
            return Result.error("权限不足，只有管理员可以删除用户");
        }
        if (!this.removeById(id)) {
            return Result.error("删除失败");
        }
        return Result.success("删除成功");
    }


    //判断当前用户的权限
    public boolean isAdministrator() {
        Map<String, Object> claims = ThreadLocalUtil.get();
        return (Boolean) claims.get("isAdministrator");
    }
}
