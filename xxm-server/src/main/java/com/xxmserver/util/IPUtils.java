package com.xxmserver.util;

import com.alibaba.fastjson.JSONObject;
import jakarta.servlet.http.HttpServletRequest;

import java.util.HashMap;
import java.util.Map;

public class IPUtils {

    /**
     * 获取客户端真实IP地址（兼容代理）
     */
    public static String getClientIP(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    /**
     * 通过IP获取地理位置信息
     * @param request HttpServletRequest
     * @return JSONObject 包含 country, province, city 等字段
     */
    public static JSONObject getLocationInfo(HttpServletRequest request) {
        String ip = getClientIP(request);
        String url = "https://tea.qingnian8.com/tools/placename";
        Map<String, String> params = new HashMap<>();
        params.put("ip", ip);

        try {
            String result = HttpClientUtil.doGet(url, params);
            return JSONObject.parseObject(result);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}

