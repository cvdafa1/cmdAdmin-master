package com.cmdadmin.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 演示环境配置类
 * 用于读取演示环境相关配置
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@ConfigurationProperties(prefix = "demo")
public class DemoEnvironmentConfig {

    /**
     * 是否启用演示环境
     * true: 演示环境，限制POST/DELETE/PUT操作
     * false: 正常环境，允许所有操作
     */
    private boolean enabled = false;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
