package com.xxmserver.util;

import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.OSSException;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

@Component
public class AliOssUtil {

    // 从 application.yml 注入配置
    @Value("${aliyun.oss.endpoint}")
    private String endpoint;

    @Value("${aliyun.oss.access-key-id}")
    private String accessKeyId;

    @Value("${aliyun.oss.secret-access-key}")
    private String secretAccessKey;

    @Value("${aliyun.oss.bucket-name}")
    private String bucketName;

    // 静态变量用于工具类调用
    private static AliOssUtil ossUtil;

    // 构造静态引用
    @PostConstruct
    public void init() {
        ossUtil = this;
    }
    //上传文件,返回文件的公网访问地址
    public String uploadFile(MultipartFile file) throws IOException {
        // 获取上传的文件的输入流
        InputStream inputStream = file.getInputStream();

        // 避免文件覆盖
        String originalFilename = file.getOriginalFilename();
        String objectName = UUID.randomUUID().toString() + originalFilename.substring(originalFilename.lastIndexOf("."));
        // 创建OSSClient实例。
        OSS ossClient = new OSSClientBuilder().build(ossUtil.endpoint, ossUtil.accessKeyId, ossUtil.secretAccessKey);
        //公文访问地址
        String url = "";
        try {
            // 创建存储空间。
            ossClient.createBucket(ossUtil.bucketName);
            ossClient.putObject(ossUtil.bucketName, objectName, inputStream);
            url = "https://" + ossUtil.bucketName + "." + ossUtil.endpoint.substring(ossUtil.endpoint.lastIndexOf("/") + 1) + "/" + objectName;
        } catch (OSSException oe) {
            System.out.println("Caught an OSSException, which means your request made it to OSS, "
                    + "but was rejected with an error response for some reason.");
            System.out.println("Error Message:" + oe.getErrorMessage());
            System.out.println("Error Code:" + oe.getErrorCode());
            System.out.println("Request ID:" + oe.getRequestId());
            System.out.println("Host ID:" + oe.getHostId());
        } catch (ClientException ce) {
            System.out.println("Caught an ClientException, which means the client encountered "
                    + "a serious internal problem while trying to communicate with OSS, "
                    + "such as not being able to access the network.");
            System.out.println("Error Message:" + ce.getMessage());
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
        return url;
    }
}
