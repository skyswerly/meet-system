package com.sky.meet.aspect;

import com.sky.meet.annotation.RateLimit;
import com.sky.meet.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * {@link RateLimit} 注解的 AOP 切面实现
 * <p>
 * 基于内存的滑动窗口限流（单机版，分布式环境需替换为 Redis）。
 */
@Slf4j
@Aspect
@Component
@Order(2)
@RequiredArgsConstructor
public class RateLimitAspect {

    private final HttpServletRequest request;

    /** 每个 key 的访问记录: key → (windowStart, count) */
    private final Map<String, WindowCounter> counters = new ConcurrentHashMap<>();

    @Around("@annotation(rateLimit)")
    public Object checkRateLimit(ProceedingJoinPoint joinPoint, RateLimit rateLimit) throws Throwable {
        String key = buildKey(rateLimit);
        long windowMillis = rateLimit.timeUnit().toMillis(rateLimit.window());
        int limit = rateLimit.limit();
        long now = System.currentTimeMillis();

        WindowCounter counter = counters.compute(key, (k, v) -> {
            if (v == null || now - v.windowStart >= windowMillis) {
                return new WindowCounter(now, 1);
            }
            // 先检查是否超限，再决定是否自增
            if (v.count >= limit) {
                return v; // 已达上限，不再自增
            }
            v.count++;
            return v;
        });

        if (counter.count > limit) {
            log.warn("接口限流触发: key={}, limit={}/{}{}",
                    rateLimit.key(), limit, rateLimit.window(), rateLimit.timeUnit().name().toLowerCase());
            throw BusinessException.tooManyRequests();
        }

        return joinPoint.proceed();
    }

    private String buildKey(RateLimit rateLimit) {
        String ip = request.getRemoteAddr();
        return "rate:" + rateLimit.key() + ":" + ip;
    }

    /**
     * 内部类 — 简单窗口计数器
     */
    private static class WindowCounter {
        final long windowStart;
        volatile int count;

        WindowCounter(long windowStart, int count) {
            this.windowStart = windowStart;
            this.count = count;
        }
    }
}
