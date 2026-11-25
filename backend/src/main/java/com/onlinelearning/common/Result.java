package com.onlinelearning.common;

import lombok.Data;

/**
 * 统一返回结果封装类
 * 所有接口统一使用此类返回数据
 */
@Data
public class Result<T> {

    /** 状态码 */
    private int code;

    /** 返回消息 */
    private String message;

    /** 返回数据 */
    private T data;

    public Result() {}

    public Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /** 成功 - 无数据 */
    public static <T> Result<T> success() {
        return new Result<>(200, "操作成功", null);
    }

    /** 成功 - 带数据 */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    /** 成功 - 带消息和数据 */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data);
    }

    /** 失败 - 带消息 */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    /** 失败 - 带状态码和消息 */
    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }
}
