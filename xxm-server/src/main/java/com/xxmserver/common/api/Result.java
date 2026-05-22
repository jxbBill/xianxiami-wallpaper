package com.xxmserver.common.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

//统一响应结果
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T>implements Serializable {
    private Integer errCode;//业务状态码  0-成功  1-失败
    private String errMsg;//提示信息
    private T data;//响应数据
    private Long timeCost;

    //快速返回操作成功响应结果(带响应数据)
    public static <E> Result<E> success(E data) {
        return new Result<>(0, "操作成功", data,null);
    }

    //快速返回操作成功响应结果
    public static Result success() {
        return new Result(0, "操作成功", null,null);
    }

    public static Result error(String errMsg) {
        return new Result(400, errMsg, null,null);
    }
}
