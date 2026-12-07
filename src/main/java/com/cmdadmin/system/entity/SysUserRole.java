package com.cmdadmin.system.entity;

import jakarta.persistence.*;

/**
 * 用户角色关联实体
 * 用于维护用户和角色的多对多关系
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Entity
@Table(name = "sys_user_role")
public class SysUserRole {

    @Id
    @Column(name = "id")
    private String id;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "role_id")
    private String roleId;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getRoleId() {
        return roleId;
    }

    public void setRoleId(String roleId) {
        this.roleId = roleId;
    }
}
