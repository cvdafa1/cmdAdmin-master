package com.cmdadmin.common.utils;

import com.cmdadmin.common.config.JwtProperties;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

/**
 * JWT工具类
 * 用于生成和验证JWT令牌
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Component
@RequiredArgsConstructor
public class JwtUtils {

    private final JwtProperties jwtProperties;

    /**
     * 生成JWT令牌
     *
     * @param claims 自定义声明
     * @param subject 主题（通常是用户ID）
     * @param isRefreshToken 是否为刷新令牌
     * @return JWT令牌
     */
    public String generateToken(Map<String, Object> claims, String subject, boolean isRefreshToken) {
        long expireTime = isRefreshToken ? jwtProperties.refreshExpiration() : jwtProperties.expiration();

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expireTime))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * 生成访问令牌
     *
     * @param claims 自定义声明
     * @param subject 主题（通常是用户ID）
     * @return 访问令牌
     */
    public String generateAccessToken(Map<String, Object> claims, String subject) {
        return generateToken(claims, subject, false);
    }

    /**
     * 生成刷新令牌
     *
     * @param claims 自定义声明
     * @param subject 主题（通常是用户ID）
     * @return 刷新令牌
     */
    public String generateRefreshToken(Map<String, Object> claims, String subject) {
        return generateToken(claims, subject, true);
    }

    /**
     * 解析JWT令牌
     *
     * @param token JWT令牌
     * @return JWT声明
     * @throws JwtException JWT解析异常
     */
    public Claims parseToken(String token) throws JwtException {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 验证JWT令牌是否有效
     *
     * @param token JWT令牌
     * @return 是否有效
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * 获取JWT令牌的过期时间
     *
     * @param token JWT令牌
     * @return 过期时间
     */
    public Date getExpirationDateFromToken(String token) {
        return parseToken(token).getExpiration();
    }

    /**
     * 获取JWT令牌的主题
     *
     * @param token JWT令牌
     * @return 主题
     */
    public String getSubjectFromToken(String token) {
        return parseToken(token).getSubject();
    }

    /**
     * 获取签名密钥
     *
     * @return 签名密钥
     */
    private SecretKey getSigningKey() {
        String secret = jwtProperties.secret();
        try {
            // 首先尝试URL安全的Base64解码
            byte[] keyBytes = Decoders.BASE64URL.decode(secret.trim());
            return Keys.hmacShaKeyFor(keyBytes);
        } catch (Exception e1) {
            try {
                // 如果失败，尝试标准Base64解码
                byte[] keyBytes = Decoders.BASE64.decode(secret.trim());
                return Keys.hmacShaKeyFor(keyBytes);
            } catch (Exception e2) {
                // 如果还不是Base64，则作为普通字符串处理
                // 确保密钥长度足够（HS256至少需要32字节/256位）
                String paddedSecret = padSecretKey(secret.trim());
                return Keys.hmacShaKeyFor(paddedSecret.getBytes(StandardCharsets.UTF_8));
            }
        }
    }

    /**
     * 填充密钥以确保足够的长度（使用 String.repeat()）
     */
    private String padSecretKey(String secret) {
        return secret.length() >= 32
                ? secret.substring(0, 32)
                : secret + "0".repeat(32 - secret.length());
    }

}