package com.cmdadmin.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置类
 * 注册拦截器等Web相关配置
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    // 演示环境检查已移至 DemoEnvironmentFilter
    // 使用 Spring Security Filter 链确保最先执行
}
