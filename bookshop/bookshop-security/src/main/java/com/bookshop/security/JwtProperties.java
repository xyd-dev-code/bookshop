package com.bookshop.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * JWT 配置项。application.yml → bookshop.jwt.*
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "bookshop.jwt")
public class JwtProperties {

    /** 签名密钥,长度 >= 32 字节(256 bit)。 */
    private String secret;

    /** Access Token TTL,秒。默认 7200s = 2h。 */
    private long accessTtlSec = 7200;

    /** Refresh Token TTL,秒。默认 604800s = 7d。 */
    private long refreshTtlSec = 604800;

    /** token 发放方。 */
    private String issuer = "bookshop";

    public String getSecret() { return secret; }
    public void setSecret(String secret) { this.secret = secret; }
    public long getAccessTtlSec() { return accessTtlSec; }
    public void setAccessTtlSec(long v) { this.accessTtlSec = v; }
    public long getRefreshTtlSec() { return refreshTtlSec; }
    public void setRefreshTtlSec(long v) { this.refreshTtlSec = v; }
    public String getIssuer() { return issuer; }
    public void setIssuer(String issuer) { this.issuer = issuer; }
}
