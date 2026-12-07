package com.cmdadmin.common.config;

import com.cmdadmin.common.repository.DataScopeRepositoryImpl;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * JPA 配置类
 * 配置使用自定义的 Repository 实现
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Configuration
@EnableJpaRepositories(
    basePackages = "com.cmdadmin",
    repositoryBaseClass = DataScopeRepositoryImpl.class
)
public class JpaConfig {
}
