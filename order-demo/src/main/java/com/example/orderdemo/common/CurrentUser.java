package com.example.orderdemo.common;

public class CurrentUser {
    // ThreadLocal 保存当前请求的用户 ID，请求结束后必须清理。
    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();

    public static void set(Long userId) {
        USER_ID.set(userId);
    }

    public static Long id() {
        return USER_ID.get();
    }

    public static void clear() {
        USER_ID.remove();
    }
}
