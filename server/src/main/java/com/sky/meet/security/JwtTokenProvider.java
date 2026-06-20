package com.sky.meet.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 令牌提供器 — 生成、解析、校验 Token
 * <p>
 * Token 内存储字段：userId、username、coupleId、roleInCouple、bindStatus
 */
@Slf4j
@Component
public class JwtTokenProvider {

    private final SecretKey secretKey;
    private final long accessTokenExpiration;
    private final long refreshTokenExpiration;

    public JwtTokenProvider(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-token-expiration}") long accessTokenExpiration,
            @Value("${jwt.refresh-token-expiration}") long refreshTokenExpiration) {
        this.secretKey = deriveKey(secret);
        this.accessTokenExpiration = accessTokenExpiration;
        this.refreshTokenExpiration = refreshTokenExpiration;
    }

    /**
     * 从配置的 secret 字符串派生 HMAC-SHA 密钥。
     * 优先尝试 Base64 解码；若非 Base64 则使用原始 UTF-8 字节。
     * 确保密钥长度 ≥ 256 位（HS256 最低要求）。
     */
    private static SecretKey deriveKey(String secret) {
        byte[] keyBytes;
        try {
            keyBytes = Decoders.BASE64.decode(secret);
        } catch (RuntimeException e) {
            // 非 Base64 字符串（如开发默认值），使用原始 UTF-8 字节
            // 捕获 RuntimeException 而非 IllegalArgumentException，因为
            // JJWT 可能抛出 io.jsonwebtoken.io.DecodingException（不继承 IllegalArgumentException）
            keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        }
        // HS256 要求至少 256 位 (32 字节)
        if (keyBytes.length < 32) {
            log.warn("JWT 密钥长度不足 256 位 (当前 {} 位)，将自动补齐。" +
                    "生产环境请使用至少 256 位的 Base64 编码密钥。", keyBytes.length * 8);
            keyBytes = Arrays.copyOf(keyBytes, 32);
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * 生成 Access Token
     */
    public String generateAccessToken(Long userId, String username,
                                       Long coupleId, Integer roleInCouple,
                                       Integer bindStatus) {
        Map<String, Object> claims = buildClaims(userId, username, coupleId, roleInCouple, bindStatus);
        return buildToken(claims, accessTokenExpiration * 1000);
    }

    /**
     * 生成 Refresh Token
     */
    public String generateRefreshToken(Long userId, String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("type", "refresh");
        return buildToken(claims, refreshTokenExpiration * 1000);
    }

    /**
     * 从 Token 中解析用户上下文
     */
    public MeetUserContext parseToken(String token) {
        Claims claims = parseClaims(token);
        return MeetUserContext.builder()
                .userId(claims.get("userId", Long.class))
                .username(claims.get("username", String.class))
                .coupleId(claims.get("coupleId", Long.class))
                .roleInCouple(claims.get("roleInCouple", Integer.class))
                .bindStatus(claims.get("bindStatus", Integer.class))
                .build();
    }

    /**
     * 校验 Token 是否有效
     */
    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("JWT 校验失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 判断 Token 是否为 Refresh Token（而非 Access Token）
     */
    public boolean isRefreshToken(String token) {
        try {
            Claims claims = parseClaims(token);
            return "refresh".equals(claims.get("type", String.class));
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * 获取 Access Token 过期时间（秒）
     */
    public long getAccessTokenExpiration() {
        return accessTokenExpiration;
    }

    // ──────────────── 私有方法 ────────────────

    private Map<String, Object> buildClaims(Long userId, String username,
                                             Long coupleId, Integer roleInCouple,
                                             Integer bindStatus) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("coupleId", coupleId);
        claims.put("roleInCouple", roleInCouple);
        claims.put("bindStatus", bindStatus);
        return claims;
    }

    private String buildToken(Map<String, Object> claims, long expirationMillis) {
        Date now = new Date();
        return Jwts.builder()
                .claims(claims)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationMillis))
                .signWith(secretKey)
                .compact();
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
