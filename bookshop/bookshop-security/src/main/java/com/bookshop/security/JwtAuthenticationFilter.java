package com.bookshop.security;

import com.bookshop.common.context.SecurityContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.bookshop.common.constants.Constants;
import com.bookshop.common.result.Result;
import com.bookshop.common.result.ResultCode;

import java.io.IOException;
import java.util.List;

/**
 * JWT 鉴权过滤器。每个请求解析 Authorization: Bearer xxx;
 * 成功 → 写入 Spring Security + 自定义 SecurityContext;失败 → 401。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwt;
    private final ObjectMapper jackson = new ObjectMapper();

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        try {
            String header = req.getHeader(Constants.HEADER_AUTHORIZATION);
            if (header != null && header.startsWith(Constants.HEADER_TOKEN_PREFIX)) {
                String token = header.substring(Constants.HEADER_TOKEN_PREFIX.length());
                try {
                    Claims claims = jwt.parse(token);
                    String type = claims.get(JwtTokenProvider.CLAIM_TYPE, String.class);
                    if (JwtTokenProvider.TYPE_ACCESS.equals(type)) {
                        Long userId = Long.parseLong(claims.getSubject());
                        String role = claims.get(JwtTokenProvider.CLAIM_ROLE, String.class);
                        if (role == null) role = "ROLE_USER";

                        SecurityContext.setUserId(userId);
                        SecurityContext.setRole(role);

                        var auth = new UsernamePasswordAuthenticationToken(
                                userId, null, List.of(new SimpleGrantedAuthority(role)));
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                } catch (JwtException | IllegalArgumentException e) {
                    // token 解析失败:不要阻断,让 Spring Security 决定(permitAll 放行,否则 401)
                    log.debug("[JWT] parse fail: {}", e.getMessage());
                    SecurityContext.clear();
                    SecurityContextHolder.clearContext();
                }
            }
            chain.doFilter(req, res);
        } finally {
            SecurityContext.clear();
            SecurityContextHolder.clearContext();
        }
    }

    private void writeUnauthorized(HttpServletResponse res, String detail) throws IOException {
        res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding("UTF-8");
        Result<Void> body = Result.fail(ResultCode.UNAUTHORIZED, "token 校验失败: " + detail);
        res.getWriter().write(jackson.writeValueAsString(body));
    }
}
