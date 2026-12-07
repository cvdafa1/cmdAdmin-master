package com.cmdadmin.system.entity;

import com.cmdadmin.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * 角色实体类
 * 用于权限管理
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_role")
public class SysRole extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 角色名称
     */
    @Column(name = "role_name", nullable = false, length = 100)
    private String roleName;

    /**
     * 角色权限字符串
     */
    @Column(name = "role_key", nullable = false, length = 100)
    private String roleKey;

    /**
     * 数据范围：1-全部数据权限，2-自定数据权限，3-本部门数据权限，4-本部门及以下数据权限
     */
    @Column(name = "data_scope", length = 10)
    private String dataScope;

    /**
     * 角色状态：0-正常，1-停用
     */
    @Column(name = "status", length = 10)
    private String status;

    /**
     * 角色菜单关联列表
     */
    @Transient
    private List<SysMenu> menus = new ArrayList<>();

    /**
     * 角色用户关联列表
     */
    @Transient
    private List<SysUser> users = new ArrayList<>();

}