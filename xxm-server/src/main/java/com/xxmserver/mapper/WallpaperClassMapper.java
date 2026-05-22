package com.xxmserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xxmserver.domain.pojo.WallpaperClass;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface WallpaperClassMapper extends BaseMapper<WallpaperClass> {
    @Select("SELECT is_recommended FROM xxmtb_wallpaperclass WHERE id = #{classid}")
    Boolean isRecommended(String classid);

    @Select("SELECT id FROM xxmtb_wallpaperclass WHERE name = #{classname}")
    String selectIdByName(String classname);
}
