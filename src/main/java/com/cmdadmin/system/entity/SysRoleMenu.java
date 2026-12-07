package com.cmdadmin.system.entity;

import jakarta.persistence.*;

/**
 * 角色菜单关联实体
 * 用于维护角色和菜单的多对多关系
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Entity
@Table(name = "sys_role_menu")
public class SysRoleMenu {

    @Id
    @Column(name = "id")
    private String id;

    @Column(name = "role_id")
    private String roleId;

    @Column(name = "menu_id")
    private String menuId;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRoleId() {
        return roleId;
    }

    public void setRoleId(String roleId) {
        this.roleId = roleId;
    }

    public String getMenuId() {
        return menuId;
    }

    public void setMenuId(String menuId) {
        this.menuId = menuId;
    }
}
