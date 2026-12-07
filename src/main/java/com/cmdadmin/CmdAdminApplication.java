package com.cmdadmin;

import com.cmdadmin.common.config.DemoEnvironmentConfig;
import com.cmdadmin.common.config.JwtProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

import static org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO;

/**
 * 企业级管理系统脚手架主应用类
 * 基于Spring Boot 4 + JDK 21 + JPA + PostgreSQL
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@SpringBootApplication
@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)
@EnableConfigurationProperties({JwtProperties.class, DemoEnvironmentConfig.class})
@Slf4j
public class CmdAdminApplication {

    /**
     * 应用程序入口点
     * 
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(CmdAdminApplication.class, args);
        
        // 检查演示环境配置
        DemoEnvironmentConfig demoConfig = context.getBean(DemoEnvironmentConfig.class);
        if (demoConfig.isEnabled()) {
            log.warn("========================================");
            log.warn("当前运行模式：演示环境");
            log.warn("演示环境限制：只允许GET查询操作");
            log.warn("POST/PUT/DELETE/PATCH 操作已被禁止");
            log.warn("========================================");
        } else {
            log.info("当前运行模式：正常环境");
        }
    }

}