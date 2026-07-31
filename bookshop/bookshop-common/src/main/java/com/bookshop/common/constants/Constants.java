package com.bookshop.common.constants;

/**
 * 系统级常量。后续阶段会按需追加(jwt、cors、cache-prefix 等)。
 */
public interface Constants {

    /** JWT 头(后续阶段使用)。 */
    String HEADER_AUTHORIZATION = "Authorization";
    String HEADER_TOKEN_PREFIX  = "Bearer ";

    /** 缓存 key 前缀,所有 key 必须从这里选,避免重复。 */
    String CACHE_PREFIX = "bookshop:";

    /** 操作人头部(网关 / nginx 透传,后续阶段使用)。 */
    String HEADER_USER_ID   = "X-User-Id";
    String HEADER_USER_ROLE = "X-User-Role";

    /** 当前登录用户上下文 ThreadLocal Key(阶段 2 起使用)。 */
    String CTX_USER_ID = "bookshop.ctx.userId";
}
