package com.cmdadmin.system.entity;

import com.cmdadmin.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜单实体类
 * 用于动态路由管理
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_menu")
public class SysMenu extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 父菜单ID
     */
    @Column(name = "parent_id", length = 36)
    private String parentId;

    /**
     * 菜单名称
     */
    @Column(name = "menu_name", nullable = false, length = 100)
    private String menuName;

    /**
     * 菜单类型：C-目录，M-菜单，F-按钮
     */
    @Column(name = "menu_type", nullable = false, length = 10)
    private String menuType;

    /**
     * 路由地址
     */
    @Column(name = "path")
    private String path;

    /**
     * 组件路径
     */
    @Column(name = "component")
    private String component;

    /**
     * 权限标识
     */
    @Column(name = "perms", length = 100)
    private String perms;

    /**
     * 菜单图标
     */
    @Column(name = "icon", length = 100)
    private String icon;

    /**
     * 显示顺序
     */
    @Column(name = "order_num")
    private Integer orderNum;

    /**
     * 是否为外链：0-否，1-是
     */
    @Column(name = "is_frame")
    private Boolean isFrame;

    /**
     * 是否缓存：0-否，1-是
     */
    @Column(name = "is_cache")
    private Boolean isCache;

    /**
     * 菜单状态：0-显示，1-隐藏
     */
    @Column(name = "visible", length = 10)
    private String visible;

    /**
     * 菜单状态：0-正常，1-停用
     */
    @Column(name = "status", length = 10)
    private String status;

    /**
     * 子菜单列表
     * 用于构建菜单树
     */
    @Transient
    private List<SysMenu> children = new ArrayList<>();

}