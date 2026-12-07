package com.cmdadmin.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@Data
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private String name;
    private String version;
    private String uploadDir;   // 自动映射 app.upload-dir（松弛绑定）
}