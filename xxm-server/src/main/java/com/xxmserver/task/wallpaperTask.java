package com.xxmserver.task;

import cn.hutool.core.bean.BeanUtil;
import com.xxmserver.domain.pojo.Wallpaper;
import com.xxmserver.domain.vo.WallpaperFrontVO;
import com.xxmserver.mapper.WallpaperMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class wallpaperTask {

    @Autowired
    private WallpaperMapper wallpaperMapper;

    public List<WallpaperFrontVO> randomWallpaperList;
    /**
     * 在 Bean 初始化后自动执行一次
     */
    @PostConstruct
    public void init() {
        setWallpaperList();
    }
    /**
     * 每隔一小时执行一次（UTC时间）
     */
    @Scheduled(cron = "0 0 0/1 * * ?") // 每小时的第0分钟、第0秒执行
    public void setWallpaperList() {
        List<Wallpaper> wallpapers = wallpaperMapper.selectRandomNine();

        randomWallpaperList = wallpapers.stream().map(wallpaper -> {
            WallpaperFrontVO vo = new WallpaperFrontVO();
            BeanUtil.copyProperties(wallpaper, vo);
            vo.set_id(wallpaper.getId());
            vo.setTabs(wallpaper.getTabs());
            return vo;
        }).toList();
    }

}
