package com.xxmserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xxmserver.domain.pojo.WallpaperDynamic;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface WallpaperDynamicMapper extends BaseMapper<WallpaperDynamic> {
    /**
     * 根据用户ID和壁纸ID查询记录
     */
    @Select("SELECT * FROM xxmtb_wallpaperdynamic WHERE user_id = #{userId} AND wallid = #{wallId}")
    WallpaperDynamic selectByUserIdAndWallId(String userId, String wallId);

    @Select("SELECT SUM(download_count) AS total_downloads FROM xxmtb_wallpaperdynamic WHERE wallid = #{wallId};")
    String selectDownloadCountByWallId(String wallId);
}
