package com.sky.meet.security;

/**
 * 当前请求用户上下文持有器（基于 ThreadLocal）
 * <p>
 * 在 {@code JwtAuthenticationFilter} 中设置，请求结束后自动清除。
 * <br>
 * 使用方式: {@code SecurityContextHolder.get()}
 */
public final class SecurityContextHolder {

    private static final ThreadLocal<MeetUserContext> CONTEXT = new ThreadLocal<>();

    private SecurityContextHolder() {
    }

    /**
     * 获取当前请求的用户上下文
     *
     * @return 用户上下文，未登录时为 null
     */
    public static MeetUserContext get() {
        return CONTEXT.get();
    }

    /**
     * 设置当前请求的用户上下文
     */
    public static void set(MeetUserContext context) {
        CONTEXT.set(context);
    }

    /**
     * 清除当前请求的用户上下文（请求结束后必须调用）
     */
    public static void clear() {
        CONTEXT.remove();
    }

    // ─── 便捷方法 ───

    /**
     * 获取当前用户 ID
     */
    public static Long getUserId() {
        MeetUserContext ctx = get();
        return ctx != null ? ctx.getUserId() : null;
    }

    /**
     * 获取当前用户所属情侣空间 ID
     */
    public static Long getCoupleId() {
        MeetUserContext ctx = get();
        return ctx != null ? ctx.getCoupleId() : null;
    }

    /**
     * 当前用户是否已绑定情侣空间
     */
    public static boolean isBound() {
        MeetUserContext ctx = get();
        return ctx != null && ctx.isBound();
    }
}
