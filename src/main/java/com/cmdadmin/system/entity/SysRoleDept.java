package com.cmdadmin.system.entity;

import jakarta.persistence.*;

/**
 * 角色部门关联实体
 * 用于维护角色和部门的多对多关系（数据权限）
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Entity
@Table(name = "sys_role_dept")
public class SysRoleDept {

    @Id
    @Column(name = "id")
    private String id;

    @Column(name = "role_id")
    private String roleId;

    @Column(name = "dept_id")
    private String deptId;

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

    public String getDeptId() {
        return deptId;
    }

    public void setDeptId(String deptId) {
        this.deptId = deptId;
    }
}
