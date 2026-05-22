package com.xxmserver.util;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ImageDownloader {

    /**
     * 根据图片 URL 下载图片并返回输入流
     *
     * @param imageUrl 图片地址
     * @return InputStream 输入流，可用于上传或处理
     */
    public static InputStream downloadImageAsStream(String imageUrl) throws Exception {
        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(imageUrl))
                .GET()
                .build();

        HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());

        if (response.statusCode() != HttpURLConnection.HTTP_OK) {
            throw new RuntimeException("下载失败，HTTP 状态码：" + response.statusCode());
        }

        return response.body();
    }
}

