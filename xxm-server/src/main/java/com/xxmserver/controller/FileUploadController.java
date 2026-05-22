package com.xxmserver.controller;

import com.xxmserver.anno.Log;
import com.xxmserver.common.api.Result;
import com.xxmserver.util.AliOssUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Tag(name = "文件上传", description = "图片上传接口")
@RestController
public class FileUploadController {

    @Autowired
    private AliOssUtil aliOssUtil;

    @Log
    @PostMapping("/upload")
    @Operation(summary = "上传文件", description = "支持上传图片到阿里云OSS")
    public Result uploadFile( @Parameter(description = "上传的文件") MultipartFile file) throws IOException {
        //调用阿里云上传文件工具类，将文件上传到阿里云
        String url = aliOssUtil.uploadFile(file);
        //返回上传后的文件地址
        Map<String, String> picUrl = new HashMap<>();
        picUrl.put("url", url);
        return Result.success(picUrl);
    }
}
