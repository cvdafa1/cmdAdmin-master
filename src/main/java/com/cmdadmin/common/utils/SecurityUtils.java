package com.cmdadmin.common.utils;

import com.cmdadmin.system.entity.SysUser;
import com.cmdadmin.system.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

/**
 * 安全工具类
 * 提供获取当前登录用户信息的便捷方法
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Component
public class SecurityUtils {

    private static SysUserService sysUserService;

    /**
     * 静态注入SysUserService，解决静态方法无法直接注入的问题
     *
     * @param sysUserService 用户服务
     */
    @Autowired
    public void setSysUserService(SysUserService sysUserService) {
        SecurityUtils.sysUserService = sysUserService;
    }

    /**
     * 获取当前认证信息
     *
     * @return 当前认证信息
     */
    public static Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    /**
     * 获取当前登录用户的UserDetails
     *
     * @return UserDetails对象
     */
    public static UserDetails getCurrentUserDetails() {
        Authentication authentication = getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            return (UserDetails) authentication.getPrincipal();
        }
        return null;
    }

    /**
     * 获取当前登录用户的ID
     *
     * @return 用户ID
     */
    public static String getCurrentUserId() {
        UserDetails userDetails = getCurrentUserDetails();
        if (userDetails != null) {
            return userDetails.getUsername();
        }
        return null;
    }

    /**
     * 获取当前登录用户的完整信息
     *
     * @return 完整的用户对象
     */
    public static SysUser getCurrentUserInfo() {
        String userId = getCurrentUserId();
        if (userId != null) {
            return sysUserService.getUserInfo(userId);
        }
        return null;
    }

    /**
     * 获取当前登录用户的昵称
     *
     * @return 用户昵称
     */
    public static String getCurrentUserNickName() {
        SysUser user = getCurrentUserInfo();
        if (user != null) {
            return user.getNickName();
        }
        return null;
    }

    /**
     * 获取当前登录用户名
     *
     * @return 用户名
     */
    public static String getCurrentUserName() {
        SysUser user = getCurrentUserInfo();
        if (user != null) {
            return user.getUserName();
        }
        return null;
    }

    /**
     * 获取当前登录用户的邮箱
     *
     * @return 用户邮箱
     */
    public static String getCurrentUserEmail() {
        SysUser user = getCurrentUserInfo();
        if (user != null) {
            return user.getEmail();
        }
        return null;
    }

    /**
     * 获取当前登录用户的手机号码
     *
     * @return 用户手机号码
     */
    public static String getCurrentUserPhone() {
        SysUser user = getCurrentUserInfo();
        if (user != null) {
            return user.getPhonenumber();
        }
        return null;
    }

    /**
     * 获取当前登录用户的部门ID
     *
     * @return 部门ID
     */
    public static String getCurrentUserDeptId() {
        SysUser user = getCurrentUserInfo();
        if (user != null) {
            return user.getDeptId();
        }
        return null;
    }

    /**
     * 检查当前用户是否拥有指定权限
     *
     * @param permission 权限标识
     * @return 是否拥有权限
     */
    public static boolean hasPermission(String permission) {
        Authentication authentication = getAuthentication();
        if (authentication != null && authentication.getAuthorities() != null) {
            return authentication.getAuthorities().stream()
                    .anyMatch(authority -> permission.equals(authority.getAuthority()));
        }
        return false;
    }

    /**
     * 检查当前用户是否拥有指定角色
     * Spring Security 的 hasRole 会自动添加 ROLE_ 前缀
     *
     * @param role 角色编码（如 admin, user）
     * @return 是否拥有角色
     */
    public static boolean hasRole(String role) {
        Authentication authentication = getAuthentication();
        if (authentication != null && authentication.getAuthorities() != null) {
            String roleWithPrefix = "ROLE_" + role;
            return authentication.getAuthorities().stream()
                    .anyMatch(authority -> roleWithPrefix.equals(authority.getAuthority()));
        }
        return false;
    }

    /**
     * 获取当前用户的所有角色列表
     *
     * @return 角色列表（不带 ROLE_ 前缀）
     */
    public static java.util.List<String> getCurrentUserRoles() {
        Authentication authentication = getAuthentication();
        java.util.List<String> roles = new java.util.ArrayList<>();
        if (authentication != null && authentication.getAuthorities() != null) {
            authentication.getAuthorities().forEach(authority -> {
                String auth = authority.getAuthority();
                if (auth.startsWith("ROLE_")) {
                    roles.add(auth.substring(5)); // 去掉 ROLE_ 前缀
                }
            });
        }
        return roles;
    }

    /**
     * 获取当前用户的所有权限字符串列表
     *
     * @return 权限列表（不包括角色）
     */
    public static java.util.List<String> getCurrentUserPermissions() {
        Authentication authentication = getAuthentication();
        java.util.List<String> permissions = new java.util.ArrayList<>();
        if (authentication != null && authentication.getAuthorities() != null) {
            authentication.getAuthorities().forEach(authority -> {
                String auth = authority.getAuthority();
                if (!auth.startsWith("ROLE_")) {
                    permissions.add(auth);
                }
            });
        }
        return permissions;
    }

    /**
     * 检查当前用户是否为管理员
     *
     * @return 是否为管理员
     */
    public static boolean isAdmin() {
        return hasRole("admin");
    }

    /**
     * 获取当前登录用户名
     *
     * @return 用户名
     */
    public static String getCurrentUsername() {
        UserDetails userDetails = getCurrentUserDetails();
        if (userDetails != null) {
            return userDetails.getUsername();
        }
        return null;
    }

    /**
     * 检查当前用户是否为认证状态
     *
     * @return 是否已认证
     */
    public static boolean isAuthenticated() {
        Authentication authentication = getAuthentication();
        return authentication != null && authentication.isAuthenticated() && !(authentication.getPrincipal() instanceof String);
    }
}