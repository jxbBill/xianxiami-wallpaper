package com.xxmserver.task;

import com.xxmserver.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DashboardCacheTask {

    @Autowired
    private DashboardService dashboardService;

    // 每天凌晨 00:00:00 执行
    @Scheduled(cron = "0 0 0 * * ?")
    public void refreshDashboardCache() {
        // 主动调用每个方法触发缓存更新
        dashboardService.getWallpaperClassPrecent();
        dashboardService.getTop8Download();
        dashboardService.getTop8AvgRating();
        dashboardService.getTop8NickName();
        dashboardService.getLatest5Wallpapers();
        dashboardService.getOperationsCount();
    }

}
