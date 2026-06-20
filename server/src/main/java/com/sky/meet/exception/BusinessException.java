package com.sky.meet.exception;

import lombok.Getter;

/**
 * 业务异常 — 统一抛出，由 {@code GlobalExceptionHandler} 捕获处理
 */
@Getter
public class BusinessException extends RuntimeException {

    /** 业务状态码 */
    private final int code;

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(String message) {
        this(400, message);
    }

    /**
     * 未登录
     */
    public static BusinessException unauthorized() {
        return new BusinessException(401, "请先登录");
    }

    /**
     * 无权限
     */
    public static BusinessException forbidden() {
        return new BusinessException(403, "无权访问该内容");
    }

    /**
     * 未绑定情侣空间
     */
    public static BusinessException notBound() {
        return new BusinessException(403, "请先绑定情侣空间后再使用此功能");
    }

    /**
     * 资源不存在
     */
    public static BusinessException notFound(String resource) {
        return new BusinessException(404, resource + "不存在");
    }

    /**
     * 资源冲突（如用户名已存在、空间已满员）
     */
    public static BusinessException conflict(String message) {
        return new BusinessException(409, message);
    }

    /**
     * 资源已过期（如邀请码过期）
     */
    public static BusinessException gone(String message) {
        return new BusinessException(410, message);
    }

    /**
     * 请求过于频繁（限流）
     */
    public static BusinessException tooManyRequests() {
        return new BusinessException(429, "请求过于频繁，请稍后重试");
    }
}
