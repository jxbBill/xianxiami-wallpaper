package com.xxmserver.mapper;

import com.xxmserver.domain.vo.DashboardDetailVO;
import io.lettuce.core.dynamic.annotation.Param;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface DashboardMapper {
    // 获取壁纸分类占比
    @Select("SELECT classname, COUNT(*) AS count FROM xxmtb_wallpaper GROUP BY classname;")
    List<Map<String, Object>> getWallpaperClassPrecent();

    // 获取下载量前8的壁纸
    @Select("SELECT wallid,SUM(download_count) AS downloadCounts " +
            "FROM xxmtb_wallpaperdynamic " +
            "GROUP BY wallid " +
            "ORDER BY downloadCounts DESC LIMIT 8;")
    List<Map<String, Object>> getTop8Download();

    // 获取平均评分前8的壁纸
    @Select("SELECT wallid,COALESCE(ROUND(AVG(CAST(user_score AS DECIMAL(10, 2))), 1), 0.0) AS avg_score\n" +
            "FROM\n" +
            "    xxmtb_wallpaperdynamic\n" +
            "GROUP BY\n" +
            "    wallid\n" +
            "ORDER BY\n" +
            "    avg_score DESC\n" +
            "LIMIT 8;")
    List<Map<String, Object>> getTop8AvgRating();

    //获取发布量前8的发布人
    @Select("SELECT nickname, COUNT(*) AS count\n" +
            "FROM xxmtb_wallpaper\n" +
            "GROUP BY nickname\n" +
            "ORDER BY count DESC\n" +
            "LIMIT 8;")
    List<Map<String, Object>> getTop8NickName();

    //获取最新5张壁纸
    @Select("SELECT id, small_picurl, description, nickname, create_time\n" +
            "FROM xxmtb_wallpaper\n" +
            "ORDER BY create_time DESC\n" +
            "LIMIT 5;")
    List<Map<String, Object>> getLatest5Wallpapers();

    //获取管理员近7天的操作次数
    @MapKey("logDate")
    List<Map<String, Object>> getOperationsCount();

    //获取活跃用户数
    int getActiveCount(@Param("dataBegin")LocalDate dataBegin,  @Param("dataEnd")LocalDate dataEnd);

    //获取壁纸下载总量
    int getDownloadCount(@Param("dataBegin")LocalDate dataBegin,  @Param("dataEnd")LocalDate dataEnd);

    //获取壁纸评分总量
    int getRatingCount(@Param("dataBegin")LocalDate dataBegin, @Param("dataEnd")LocalDate dataEnd);

    //获取最活跃的用户
    String getMostActiveUser(@Param("dataBegin")LocalDate dataBegin, @Param("dataEnd")LocalDate dataEnd);

    //获取下载量最多的壁纸
    String getTopDownload(@Param("dataBegin")LocalDate dataBegin, @Param("dataEnd")LocalDate dataEnd);

    //发布最多的发布者
    String getTopNickName(@Param("dataBegin")LocalDate dataBegin, @Param("dataEnd") LocalDate dataEnd);

    //获取详细数据
    List<DashboardDetailVO> getDetailData(@Param("dataBegin")LocalDate dataBegin,  @Param("dataEnd")LocalDate dataEnd);
}
