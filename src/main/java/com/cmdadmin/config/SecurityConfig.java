package com.cmdadmin.config;

import com.cmdadmin.common.filter.DemoEnvironmentFilter;
import com.cmdadmin.common.filter.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security配置类
 * 配置密码编码器和安全规则
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true)
public class SecurityConfig {

    @Autowired
    private SecurityProperties securityProperties;

    /**
     * 配置密码编码器
     * 使用BCrypt算法进行密码加密
     *
     * @return BCrypt密码编码器
     */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 配置安全过滤链
     * 定义API的访问规则
     *
     * @param http HttpSecurity对象
     * @param jwtAuthenticationFilter JWT认证过滤器
     * @param demoEnvironmentFilter 演示环境过滤器
     * @return 安全过滤链
     * @throws Exception 配置异常
     */
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http, 
            JwtAuthenticationFilter jwtAuthenticationFilter,
            DemoEnvironmentFilter demoEnvironmentFilter) throws Exception {
        
        // 构建授权配置
        http
            // 关闭CSRF保护（前后端分离项目通常不需要）
            .csrf(AbstractHttpConfigurer::disable)
            // 配置CORS
            .cors(AbstractHttpConfigurer::disable)
            // 配置请求授权规则
            .authorizeHttpRequests(auth -> {
                // 使用配置中的免认证路径
                if (securityProperties.getPermitAll() != null) {
                    for (String path : securityProperties.getPermitAll()) {
                        auth.requestMatchers(path).permitAll();
                    }
                }
                // 其他所有请求都需要认证
                auth.anyRequest().authenticated();
            })
            // 添加演示环境过滤器（最先执行）
            .addFilterBefore(demoEnvironmentFilter, UsernamePasswordAuthenticationFilter.class)
            // 添加JWT认证过滤器
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

}
