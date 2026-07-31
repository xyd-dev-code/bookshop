package com.bookshop.module.system.controller;

import com.bookshop.common.constants.Constants;
import com.bookshop.common.context.SecurityContext;
import com.bookshop.common.exception.BizException;
import com.bookshop.common.result.Result;
import com.bookshop.common.result.ResultCode;
import com.bookshop.module.system.dto.LoginReq;
import com.bookshop.module.system.dto.LoginResp;
import com.bookshop.module.system.dto.RefreshTokenReq;
import com.bookshop.module.system.dto.RegisterReq;
import com.bookshop.module.system.dto.UserInfoResp;
import com.bookshop.module.system.entity.User;
import com.bookshop.module.system.service.AuthService;
import com.bookshop.security.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.List;

@Slf4j
@Tag(name = "01. 认证-注册/登录")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@org.springframework.boot.autoconfigure.condition.ConditionalOnBean(org.springframework.data.redis.core.StringRedisTemplate.class)
public class AuthController {

    private final AuthService authService;
    private final JwtTokenProvider jwt;
    private final StringRedisTemplate redis;

    @Operation(summary = "邮箱密码注册")
    @PostMapping("/register")
    public Result<UserInfoResp> register(@Valid @RequestBody RegisterReq req) {
        User u = authService.register(req.getEmail(), req.getPassword(), req.getNickname());
        return Result.ok(toInfo(u));
    }

    @Operation(summary = "邮箱密码登录")
    @PostMapping("/login")
    public Result<LoginResp> login(@Valid @RequestBody LoginReq req) {
        User u = authService.verifyLogin(req.getEmail(), req.getPassword());
        List<String> roles = authService.rolesOf(u.getId());
        String role = roles.isEmpty() ? "ROLE_USER" : roles.get(0);
        String access  = jwt.generateAccessToken(u.getId(), role);
        String refresh = jwt.generateRefreshToken(u.getId());
        Claims c = jwt.parse(refresh);
        redis.opsForValue().set(Constants.CACHE_PREFIX + "auth:refresh:" + c.getId(),
                String.valueOf(u.getId()), Duration.ofSeconds(jwt.getRefreshTtlSec()));

        return Result.ok(LoginResp.builder()
                .accessToken(access)
                .refreshToken(refresh)
                .accessTtlSec(jwt.getAccessTtlSec())
                .user(toInfo(u))
                .roles(roles)
                .build());
    }

    @Operation(summary = "Refresh token 换新 access")
    @PostMapping("/refresh")
    public Result<LoginResp> refresh(@Valid @RequestBody RefreshTokenReq req) {
        Claims claims;
        try {
            claims = jwt.parse(req.getRefreshToken());
        } catch (JwtException e) {
            throw BizException.of(ResultCode.TOKEN_EXPIRED, "refresh token 无效");
        }
        if (!JwtTokenProvider.TYPE_REFRESH.equals(claims.get(JwtTokenProvider.CLAIM_TYPE, String.class))) {
            throw BizException.of(ResultCode.TOKEN_EXPIRED, "非 refresh token");
        }
        String jti = claims.getId();
        Long userId = Long.parseLong(claims.getSubject());
        String key = Constants.CACHE_PREFIX + "auth:refresh:" + jti;
        String cached = redis.opsForValue().get(key);
        if (cached == null) {
            throw BizException.of(ResultCode.TOKEN_EXPIRED, "refresh 已失效,请重新登录");
        }
        User u = authService.getById(userId);
        List<String> roles = authService.rolesOf(u.getId());
        String role = roles.isEmpty() ? "ROLE_USER" : roles.get(0);
        String newAccess = jwt.generateAccessToken(u.getId(), role);
        return Result.ok(LoginResp.builder()
                .accessToken(newAccess)
                .refreshToken(req.getRefreshToken())
                .accessTtlSec(jwt.getAccessTtlSec())
                .user(toInfo(u))
                .roles(roles)
                .build());
    }

    @Operation(summary = "登出")
    @PostMapping("/logout")
    public Result<Void> logout(@RequestBody(required = false) RefreshTokenReq req) {
        Long uid = SecurityContext.getUserId();
        if (uid != null) log.info("[LOGOUT] user={}", uid);
        if (req != null && req.getRefreshToken() != null) {
            try {
                Claims c = jwt.parse(req.getRefreshToken());
                redis.delete(Constants.CACHE_PREFIX + "auth:refresh:" + c.getId());
            } catch (Exception ignored) {}
        }
        return Result.ok();
    }

    private UserInfoResp toInfo(User u) {
        return UserInfoResp.builder()
                .id(u.getId())
                .email(u.getEmail())
                .nickname(u.getNickname())
                .avatar(u.getAvatar())
                .phone(u.getPhone())
                .vipLevel(u.getVipLevel())
                .points(u.getPoints())
                .status(u.getStatus())
                .lastLoginAt(u.getLastLoginAt())
                .build();
    }
}
