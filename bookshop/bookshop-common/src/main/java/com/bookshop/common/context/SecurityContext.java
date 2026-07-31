package com.bookshop.common.context;

import com.bookshop.common.constants.Constants;

/**
 * 基于 ThreadLocal 的当前用户上下文。阶段 2 由 JwtAuthenticationFilter 写入,
 * 业务代码通过 SecurityContext / SecurityContextHolder 也可读取。
 *
 * <p>注:这不是必须的辅助,Spring Security 自带 SecurityContextHolder,但本框架把它
 * 封装为静态工具,便于业务 Service 直接拿 userId。</p>
 */
public final class SecurityContext {

    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> ROLE = new ThreadLocal<>();

    private SecurityContext() {}

    public static void setUserId(Long userId) {
        USER_ID.set(userId);
    }

    public static Long getUserId() {
        return USER_ID.get();
    }

    public static String getRole() {
        return ROLE.get();
    }

    public static void setRole(String role) {
        ROLE.set(role);
    }

    public static void clear() {
        USER_ID.remove();
        ROLE.remove();
    }

    public static Long requireUserId() {
        Long uid = USER_ID.get();
        if (uid == null) {
            throw new IllegalStateException("No user in context, did filter run?");
        }
        return uid;
    }

    public static void requireAdmin() {
        String role = ROLE.get();
        if (role == null || !role.contains("ADMIN")) {
            throw new IllegalStateException("Admin role required");
        }
    }

    /** 与框架约定的 key,便于复用。 */
    public static final String USER_ID_KEY = Constants.CTX_USER_ID;
}
