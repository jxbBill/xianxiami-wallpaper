package com.xxmserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xxmserver.domain.pojo.Wallpaper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface WallpaperMapper extends BaseMapper<Wallpaper> {
    @Select("SELECT * FROM xxmtb_wallpaper ORDER BY RAND() LIMIT 9")
    List<Wallpaper> selectRandomNine();
}
