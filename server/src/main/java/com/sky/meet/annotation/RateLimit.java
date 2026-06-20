package com.sky.meet.annotation;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

/**
 * 接口限流注解
 *
 * <pre>{@code
 * @RateLimit(key = "register", limit = 3, window = 60)
 * @PostMapping("/register")
 * public Result<?> register(...) { ... }
 * }</pre>
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {

    /** 限流标识 key（如 "register"、"upload"） */
    String key();

    /** 时间窗口内最大请求次数 */
    int limit() default 10;

    /** 时间窗口大小 */
    int window() default 60;

    /** 时间单位，默认秒 */
    TimeUnit timeUnit() default TimeUnit.SECONDS;
}
