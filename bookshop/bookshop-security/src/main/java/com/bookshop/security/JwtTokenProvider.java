package com.bookshop.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

/**
 * JWT 发放与解析。Access 短 TTL,Refresh 长 TTL。
 * 密钥不足 32 字节时,自动补到 32 字节(Base64 解码失败则按字符集填充)。
 */
@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

    public static final String CLAIM_ROLE    = "role";
    public static final String CLAIM_TYPE    = "type";
    public static final String CLAIM_JTI     = "jti";

    public static final String TYPE_ACCESS    = "access";
    public static final String TYPE_REFRESH   = "refresh";

    private final JwtProperties props;

    private SecretKey secretKey() {
        byte[] raw = props.getSecret().getBytes(StandardCharsets.UTF_8);
        // 保证 >= 32 字节(HS256 要求 256 bit = 32 bytes)
        byte[] padded = new byte[Math.max(raw.length, 64)];
        System.arraycopy(raw, 0, padded, 0, raw.length);
        return Keys.hmacShaKeyFor(padded);
    }

    public String generateAccessToken(Long userId, String role) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .issuer(props.getIssuer())
                .subject(String.valueOf(userId))
                .claim(CLAIM_ROLE, role)
                .claim(CLAIM_TYPE, TYPE_ACCESS)
                .id(UUID.randomUUID().toString())
                .issuedAt(new Date(now))
                .expiration(new Date(now + props.getAccessTtlSec() * 1000L))
                .signWith(secretKey())
                .compact();
    }

    public String generateRefreshToken(Long userId) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .issuer(props.getIssuer())
                .subject(String.valueOf(userId))
                .claim(CLAIM_TYPE, TYPE_REFRESH)
                .id(UUID.randomUUID().toString())
                .issuedAt(new Date(now))
                .expiration(new Date(now + props.getRefreshTtlSec() * 1000L))
                .signWith(secretKey())
                .compact();
    }

    /** 解析成功返回 Claims,失败抛 JwtException 由调用方处理。 */
    public Claims parse(String token) throws JwtException {
        return Jwts.parser()
                .verifyWith(secretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long getAccessTtlSec() {
        return props.getAccessTtlSec();
    }

    public long getRefreshTtlSec() {
        return props.getRefreshTtlSec();
    }
}
