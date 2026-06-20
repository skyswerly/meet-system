package com.sky.meet.annotation;

import java.lang.annotation.*;

/**
 * 要求已绑定情侣空间 — 标注在 Controller 方法上
 * <p>
 * 配合 AOP 切面或拦截器使用：未绑定用户访问标注此注解的接口时，抛出 {@code BusinessException.notBound()}。
 *
 * <pre>{@code
 * @RequireBinding
 * @GetMapping("/timeline")
 * public Result<?> timeline() { ... }
 * }</pre>
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireBinding {
}
