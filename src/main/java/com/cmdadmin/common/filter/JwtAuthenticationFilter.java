package com.cmdadmin.common.filter;

import com.cmdadmin.common.config.JwtProperties;
import com.cmdadmin.common.utils.JwtUtils;
import com.cmdadmin.common.utils.RedisUtils;
import com.cmdadmin.common.response.Result;
import com.cmdadmin.config.SecurityProperties;
import com.alibaba.fastjson2.JSON;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * JWT认证过滤器
 * 用于验证请求中的JWT令牌
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    private final JwtUtils jwtUtils;
    private final RedisUtils redisUtils;
    private final SecurityProperties securityProperties;
    private final JwtProperties jwtProperties;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain) throws ServletException, IOException {
        String requestPath = request.getServletPath();
        log.info("Processing request: {}", requestPath);

        // 1. 检查是否为公开路径
        if (isPublicPath(requestPath)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. 从请求头中获取Authorization
        String authorizationHeader = request.getHeader("Authorization");
        String token = null;
        String userId = null;

        // 3. 解析JWT令牌
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            token = authorizationHeader.substring(7);
            try {
                userId = jwtUtils.getSubjectFromToken(token);
            } catch (Exception e) {
                sendUnauthorizedResponse(response, "无效的令牌");
                return;
            }
        } else {
            sendUnauthorizedResponse(response, "未授权的访问");
            return;
        }

        // 4. 验证令牌
        if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // 检查令牌是否在Redis中存在
            String redisKey = jwtProperties.redisKeyPrefix() + userId;
            if (!redisUtils.hasKey(redisKey)) {
                sendUnauthorizedResponse(response, "令牌已过期");
                return;
            }

            // 检查Redis中的令牌是否与请求中的令牌一致
            String redisToken = (String) redisUtils.get(redisKey);
            if (!token.equals(redisToken)) {
                sendUnauthorizedResponse(response, "无效的令牌");
                return;
            }

            // 验证JWT令牌本身是否有效
            if (!jwtUtils.validateToken(token)) {
                sendUnauthorizedResponse(response, "无效的令牌");
                return;
            }

            // 检查token是否需要自动续约（过期时间小于5分钟）
            long timeUntilExpiration = redisUtils.getExpire(redisKey, TimeUnit.SECONDS);
            long fiveMinutesInSeconds = 5 * 60;

            if (timeUntilExpiration < fiveMinutesInSeconds) {
                redisUtils.set(redisKey, token, jwtProperties.expiration(), TimeUnit.MILLISECONDS);
            }

            // 创建用户认证
            UserDetails userDetails = userDetailsService.loadUserByUsername(userId);
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }

    /**
     * 判断是否为公开路径
     */
    private boolean isPublicPath(String requestPath) {
        if (securityProperties.getPermitAll() == null) {
            return false;
        }

        for (String publicPath : securityProperties.getPermitAll()) {
            if (pathMatcher.match(publicPath, requestPath)) {
                return true;
            }
        }
        return false;
    }


    /**
     * 发送未授权响应
     */
    private void sendUnauthorizedResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        
        // 使用统一的Result类生成响应
        Result<Void> result = Result.error(HttpServletResponse.SC_UNAUTHORIZED, message);
        response.getWriter().write(JSON.toJSONString(result));
    }
}