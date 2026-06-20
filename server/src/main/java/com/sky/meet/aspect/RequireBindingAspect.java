package com.sky.meet.aspect;

import com.sky.meet.annotation.RequireBinding;
import com.sky.meet.exception.BusinessException;
import com.sky.meet.security.SecurityContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * {@link RequireBinding} 注解的 AOP 切面实现
 * <p>
 * 在标注了 @RequireBinding 的方法/类执行前，校验当前用户是否已绑定情侣空间。
 * 未绑定则抛出 {@link BusinessException#notBound()} 403。
 */
@Slf4j
@Aspect
@Component
@Order(1)
public class RequireBindingAspect {

    @Around("@within(com.sky.meet.annotation.RequireBinding) || " +
            "@annotation(com.sky.meet.annotation.RequireBinding)")
    public Object checkBinding(ProceedingJoinPoint joinPoint) throws Throwable {
        // 从当前请求上下文获取绑定状态
        if (!SecurityContextHolder.isBound()) {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            log.warn("未绑定用户尝试访问需绑定的接口: {}.{}",
                    signature.getDeclaringType().getSimpleName(), signature.getName());
            throw BusinessException.notBound();
        }
        return joinPoint.proceed();
    }
}
