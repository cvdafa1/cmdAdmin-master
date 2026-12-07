package com.cmdadmin.common.entity;

import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;

/**
 * 实体审计监听器
 * 自动填充创建者、创建时间、更新者、更新时间字段
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
public class EntityAuditListener {

    /**
     * 在实体持久化之前调用
     * 用于自动填充创建者和创建时间
     *
     * @param entity 实体对象
     */
    @PrePersist
    public void prePersist(Object entity) {
        if (entity instanceof BaseEntity baseEntity) {
            LocalDateTime now = LocalDateTime.now();
            String currentUser = getCurrentUser();

            // 设置创建者和创建时间
            if (baseEntity.getCreateBy() == null || baseEntity.getCreateBy().isEmpty()) {
                baseEntity.setCreateBy(currentUser);
            }
            if (baseEntity.getCreateTime() == null) {
                baseEntity.setCreateTime(now);
            }

            // 设置更新者和更新时间
            baseEntity.setUpdateBy(currentUser);
            baseEntity.setUpdateTime(now);
        }
    }

    /**
     * 在实体更新之前调用
     * 用于自动填充更新者和更新时间
     *
     * @param entity 实体对象
     */
    @PreUpdate
    public void preUpdate(Object entity) {
        if (entity instanceof BaseEntity baseEntity) {

            // 设置更新者和更新时间
            baseEntity.setUpdateBy(getCurrentUser());
            baseEntity.setUpdateTime(LocalDateTime.now());
        }
    }

    /**
     * 获取当前登录用户
     *
     * @return 当前用户名，如果没有登录则返回 "system"
     */
    private String getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return "system";
    }
}
