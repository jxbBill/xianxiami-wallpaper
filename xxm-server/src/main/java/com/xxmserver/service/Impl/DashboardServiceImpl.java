package com.xxmserver.service.Impl;

import com.xxmserver.domain.vo.DashboardDetailVO;
import com.xxmserver.mapper.DashboardMapper;
import com.xxmserver.service.DashboardService;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class DashboardServiceImpl implements DashboardService {
    @Autowired
    private DashboardMapper dashboardMapper;

    // 缓存名称可统一使用 "dashboard"
    private static final String CACHE_NAME = "dashboard";

    /**
     * 获取壁纸分类占比
     * @return
     */
    @Override
    @Cacheable(cacheNames = CACHE_NAME, key = "'wallpaperClassPercent'")
    public List<Map<String, Object>> getWallpaperClassPrecent() {
        return dashboardMapper.getWallpaperClassPrecent();
    }

    /**
     * 获取最多下载量的前8名
     * @return
     */
    @Override
    @Cacheable(cacheNames = CACHE_NAME, key = "'top8Download'")
    public List<Map<String, Object>> getTop8Download() {
        return dashboardMapper.getTop8Download();
    }

    /**
     * 获取平均评分前8名
     * @return
     */
    @Override
    @Cacheable(cacheNames = CACHE_NAME, key = "'top8AvgRating'")
    public List<Map<String, Object>> getTop8AvgRating() {
        return dashboardMapper.getTop8AvgRating();
    }

    /**
     * 获取发布量前8的发布人
     * @return
     */
    @Override
    @Cacheable(cacheNames = CACHE_NAME, key = "'top8NickName'")
    public List<Map<String, Object>> getTop8NickName() {
        return dashboardMapper.getTop8NickName();
    }

    /**
     * 获取最新5张壁纸
     * @return
     */
    @Override
    @Cacheable(cacheNames = CACHE_NAME, key = "'latest5Wallpapers'")
    public List<Map<String, Object>> getLatest5Wallpapers() {
        return dashboardMapper.getLatest5Wallpapers();
    }

    /**
     * 获取管理员近7天的操作次数
     * @return
     */
    @Override
    @Cacheable(cacheNames = CACHE_NAME, key = "'operationsCount'")
    public List<Map<String, Object>> getOperationsCount() {
        return dashboardMapper.getOperationsCount();
    }

    /**
     * 导出业务数据
     * @param response
     */
    @Override
    public void exportBusinessData(HttpServletResponse response) {
        //----------------------获取近七天的时间----------------------
        LocalDate dataBegin = LocalDate.now().minusDays(7);
        LocalDate dataEnd = LocalDate.now().minusDays(1);

        //----------------------查询数据概览----------------------
        //活跃用户数
        int activeCount = dashboardMapper.getActiveCount(dataBegin, dataEnd);

        //壁纸的下载总量
        int downloadCount = dashboardMapper.getDownloadCount(dataBegin, dataEnd);

        //壁纸评分量
        int ratingCount = dashboardMapper.getRatingCount(dataBegin, dataEnd);

        //获取最活跃的用户
        String name= dashboardMapper.getMostActiveUser(dataBegin, dataEnd);

        //获取下载量最高的壁纸
        String wallpaperID = dashboardMapper.getTopDownload(dataBegin, dataEnd);

        //发布最多的发布者
        String nickName = dashboardMapper.getTopNickName(dataBegin, dataEnd);

        //----------------------明细数据----------------------
        List<DashboardDetailVO> detailData = dashboardMapper.getDetailData(dataBegin, dataEnd);


        //2.通过POI将数据写入到Excel文件中
        InputStream in = this.getClass().getClassLoader().getResourceAsStream("template/近7天的用户数据模板.xlsx");
        try {
            //基于模板文件创建一个Excel表格对象
            XSSFWorkbook excel = new XSSFWorkbook(in);

            //获取表格文件的Sheet页
            XSSFSheet sheet = excel.getSheet("Sheet1");

            //填充数据——时间
            sheet.getRow(1).getCell(0).setCellValue("时间：" + dataBegin + "至" + dataEnd);

            //获得第4行
            XSSFRow row4 = sheet.getRow(3);
            row4.getCell(1).setCellValue(activeCount); //活跃用户数
            row4.getCell(3).setCellValue(downloadCount); //壁纸的下载总量
            row4.getCell(5).setCellValue(ratingCount); //壁纸评分量

            //获得第5行
            XSSFRow row5 = sheet.getRow(4);
            row5.getCell(1).setCellValue(name); //最活跃的用户
            row5.getCell(3).setCellValue(wallpaperID); //下载量最高的壁纸ID
            row5.getCell(5).setCellValue(nickName); //发布最多的发布者

            int recordSizes = detailData.size();

            //填充明细数据
            for (int i = 0; i < recordSizes; i++) {
                //查询每一天的数据
                DashboardDetailVO detailVO = detailData.get(i);
                LocalDate date = detailVO.getUpdateDate();

                //准备填充数据
                XSSFRow row = sheet.getRow(i + 7);
                row.getCell(0).setCellValue(date.toString());
                row.getCell(1).setCellValue(detailVO.getUserCount());
                row.getCell(2).setCellValue(detailVO.getWallpaperCount());
                row.getCell(3).setCellValue(detailVO.getScoreCount());
                row.getCell(4).setCellValue(detailVO.getDownloadCount());
                row.getCell(5).setCellValue(detailVO.getUpdateDate().toString());
            }
            // 设置响应头，告诉浏览器返回的是Excel文件
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=user_data.xlsx");
            //3.通过输出流将Excel文件下载到客户端浏览器
            OutputStream out = response.getOutputStream();
            excel.write(out);

            //4.关闭流资源
            out.close();
            excel.close();
        }catch (Exception e){
            e.printStackTrace();
        }


    }
}
