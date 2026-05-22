package com.xxmserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xxmserver.domain.enums.WallpaperActionType;
import com.xxmserver.domain.pojo.WallpaperUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface WallpaperUserMapper extends BaseMapper<WallpaperUser> {
    @Select("SELECT * FROM xxmtb_wallpaperuser WHERE user_id = #{userId} AND wallpaper_id = #{wallId} AND action_type = #{actionType}")
    WallpaperUser selectByUserIdAndWallpaperIdAndActionType(String userId, String wallId, WallpaperActionType actionType);
}
