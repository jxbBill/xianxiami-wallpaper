package com.xxmserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xxmserver.domain.pojo.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("select * from xxmtb_user where openid = #{openid}")
    User getByOpenid(String openid);
}
