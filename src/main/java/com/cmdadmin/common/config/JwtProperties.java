package com.cmdadmin.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

/**
 * JWT配置属性类
 * 类型安全的JWT配置
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Validated
@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
        @NotBlank(message = "JWT密钥不能为空")
        String secret,

        @Positive(message = "过期时间必须为正数")
        long expiration,

        @Positive(message = "刷新过期时间必须为正数")
        long refreshExpiration,

        @NotBlank(message = "Redis键前缀不能为空")
        String redisKeyPrefix
) {
}
