package com.cmdadmin.common.filter;

import com.cmdadmin.common.config.DemoEnvironmentConfig;
import com.cmdadmin.common.response.Result;
import com.cmdadmin.config.SecurityProperties;
import com.alibaba.fastjson2.JSON;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Set;

/**
 * 演示环境过滤器
 * 在演示环境下限制POST/DELETE/PUT等修改操作，只允许GET查询操作
 * 使用@Order(1)确保在Spring Security过滤器之前执行
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Component
@Order(1)  // 设置最高优先级，确保最先执行
@RequiredArgsConstructor
@Slf4j
public class DemoEnvironmentFilter implements Filter {

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    /**
     * 允许的HTTP方法（查询操作）
     */
    private static final Set<String> ALLOWED_METHODS = Set.of(
            HttpMethod.GET.name(),
            HttpMethod.HEAD.name(),
            HttpMethod.OPTIONS.name()
    );

    /**
     * 限制的HTTP方法（修改操作）
     */
    private static final Set<String> RESTRICTED_METHODS = Set.of(
            HttpMethod.POST.name(),
            HttpMethod.PUT.name(),
            HttpMethod.DELETE.name(),
            HttpMethod.PATCH.name()
    );

    private final DemoEnvironmentConfig demoEnvironmentConfig;
    private final SecurityProperties securityProperties;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String requestUri = httpRequest.getRequestURI();

        // 如果不是演示环境，直接放行
        if (!demoEnvironmentConfig.isEnabled()) {
            chain.doFilter(request, response);
            return;
        }

        // 检查是否为免认证路径（如登录接口），如果是则放行
        if (isPermitAllPath(requestUri)) {
            chain.doFilter(request, response);
            return;
        }

        String method = httpRequest.getMethod();

        // 允许的请求方法直接放行
        if (ALLOWED_METHODS.contains(method)) {
            chain.doFilter(request, response);
            return;
        }

        // 限制的请求方法返回错误提示
        if (RESTRICTED_METHODS.contains(method)) {
            log.warn("演示环境禁止操作: {} {}", method, requestUri);
            writeErrorResponse(httpResponse);
            return;
        }

        // 其他未知方法默认放行
        chain.doFilter(request, response);
    }

    /**
     * 判断是否为免认证路径
     */
    private boolean isPermitAllPath(String requestPath) {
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
     * 写入错误响应
     *
     * @param response HTTP响应对象
     * @throws IOException IO异常
     */
    private void writeErrorResponse(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        Result<Void> result = Result.error(403, "演示环境，禁止操作！只允许查看，不允许新增、修改、删除操作。");

        try (PrintWriter writer = response.getWriter()) {
            writer.write(JSON.toJSONString(result));
            writer.flush();
        }
    }
}
