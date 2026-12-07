package com.cmdadmin.system.dto;

import java.util.List;

/**
 * 菜单树DTO
 * 用于角色权限分配页面，将按钮作为菜单的属性返回
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
public class MenuTreeDTO {

    /**
     * 菜单ID
     */
    private String id;

    /**
     * 菜单名称
     */
    private String name;

    /**
     * 菜单类型（C-目录，M-菜单）
     */
    private String type;

    /**
     * 权限标识
     */
    private String permission;

    /**
     * 子菜单列表
     */
    private List<MenuTreeDTO> children;

    /**
     * 按钮权限列表
     */
    private List<ButtonDTO> buttons;

    /**
     * 按钮DTO
     */
    public static class ButtonDTO {
        /**
         * 按钮ID
         */
        private String id;

        /**
         * 按钮名称
         */
        private String name;

        /**
         * 权限标识
         */
        private String permission;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getPermission() {
            return permission;
        }

        public void setPermission(String permission) {
            this.permission = permission;
        }
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getPermission() {
        return permission;
    }

    public void setPermission(String permission) {
        this.permission = permission;
    }

    public List<MenuTreeDTO> getChildren() {
        return children;
    }

    public void setChildren(List<MenuTreeDTO> children) {
        this.children = children;
    }

    public List<ButtonDTO> getButtons() {
        return buttons;
    }

    public void setButtons(List<ButtonDTO> buttons) {
        this.buttons = buttons;
    }
}
