package com.example.orderdemo.common;

public record ApiResult<T>(boolean success, String message, T data) {
    // 统一成功响应，Controller 只关心业务数据即可。
    public static <T> ApiResult<T> ok(T data) {
        return new ApiResult<>(true, "ok", data);
    }

    // 统一失败响应，异常处理器和拦截器可复用同一种返回结构。
    public static <T> ApiResult<T> fail(String message) {
        return new ApiResult<>(false, message, null);
    }
}
