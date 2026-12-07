package com.cmdadmin.example.controller;

import com.cmdadmin.common.annotation.OperLog;
import com.cmdadmin.common.constants.BusinessType;
import com.cmdadmin.common.constants.SystemConstants;
import com.cmdadmin.common.response.Result;
import com.cmdadmin.common.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 角色权限控制示例控制器
 * 演示 hasRole 和 hasAuthority 的使用
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@RestController
@RequestMapping("/example/role")
@RequiredArgsConstructor
public class RolePermissionController {

    /**
     * 获取当前用户角色信息
     * 所有登录用户可访问
     */
    @GetMapping("/info")
    @OperLog(title = "角色权限示例", businessType = BusinessType.SELECT, businessTypeName = "获取角色信息")
    public Result<Map<String, Object>> getRoleInfo() {
        Map<String, Object> result = new HashMap<>();
        result.put("userId", SecurityUtils.getCurrentUserId());
        result.put("username", SecurityUtils.getCurrentUsername());
        result.put("roles", SecurityUtils.getCurrentUserRoles());
        result.put("permissions", SecurityUtils.getCurrentUserPermissions());
        result.put("isAdmin", SecurityUtils.isAdmin());
        return Result.success(result);
    }

    /**
     * 管理员专属接口
     * 仅 admin 角色可访问
     */
    @GetMapping("/admin")
    @PreAuthorize("hasRole('admin')")
    @OperLog(title = "角色权限示例", businessType = BusinessType.SELECT, businessTypeName = "管理员接口")
    public Result<String> adminOnly() {
        return Result.success("欢迎管理员！您拥有系统的最高权限");
    }

    /**
     * 部门经理接口
     * 仅 dept_manager 角色可访问
     */
    @GetMapping("/dept-manager")
    @PreAuthorize("hasRole('dept_manager')")
    @OperLog(title = "角色权限示例", businessType = BusinessType.SELECT, businessTypeName = "部门经理接口")
    public Result<String> deptManagerOnly() {
        return Result.success("欢迎部门经理！您可以管理部门成员");
    }

    /**
     * 财务经理接口
     * 仅 finance_manager 角色可访问
     */
    @GetMapping("/finance-manager")
    @PreAuthorize("hasRole('finance_manager')")
    @OperLog(title = "角色权限示例", businessType = BusinessType.SELECT, businessTypeName = "财务经理接口")
    public Result<String> financeManagerOnly() {
        return Result.success("欢迎财务经理！您可以处理财务相关事务");
    }

    /**
     * HR经理接口
     * 仅 hr_manager 角色可访问
     */
    @GetMapping("/hr-manager")
    @PreAuthorize("hasRole('hr_manager')")
    @OperLog(title = "角色权限示例", businessType = BusinessType.SELECT, businessTypeName = "HR经理接口")
    public Result<String> hrManagerOnly() {
        return Result.success("欢迎HR经理！您可以处理人事相关事务");
    }

    /**
     * 多角色接口
     * admin 或 dept_manager 角色可访问
     */
    @GetMapping("/management")
    @PreAuthorize("hasAnyRole('admin', 'dept_manager')")
    @OperLog(title = "角色权限示例", businessType = BusinessType.SELECT, businessTypeName = "管理层接口")
    public Result<String> managementOnly() {
        return Result.success("欢迎管理层！您可以查看部门统计数据");
    }

    /**
     * 权限字符串接口
     * 需要特定权限字符串
     */
    @GetMapping("/permission")
    @PreAuthorize("hasAuthority('example:role:permission')")
    @OperLog(title = "角色权限示例", businessType = BusinessType.SELECT, businessTypeName = "权限接口")
    public Result<String> permissionOnly() {
        return Result.success("您拥有 example:role:permission 权限");
    }

    /**
     * 角色和权限组合接口
     * 需要 admin 角色 或 特定权限
     */
    @GetMapping("/combined")
    @PreAuthorize("hasRole('admin') or hasAuthority('example:role:combined')")
    @OperLog(title = "角色权限示例", businessType = BusinessType.SELECT, businessTypeName = "组合权限接口")
    public Result<String> combinedCheck() {
        return Result.success("您通过角色或权限验证");
    }

    /**
     * 普通用户接口
     * 仅 user 角色可访问（非管理员）
     */
    @GetMapping("/user")
    @PreAuthorize("hasRole('user') and !hasRole('admin')")
    @OperLog(title = "角色权限示例", businessType = BusinessType.SELECT, businessTypeName = "普通用户接口")
    public Result<String> userOnly() {
        return Result.success("欢迎普通用户！这是普通用户专属接口");
    }

    /**
     * 角色权限检查示例
     * 演示如何在代码中手动检查权限
     */
    @GetMapping("/check")
    @OperLog(title = "角色权限示例", businessType = BusinessType.SELECT, businessTypeName = "权限检查")
    public Result<Map<String, Boolean>> checkPermissions() {
        Map<String, Boolean> checks = new HashMap<>();

        // 检查角色
        checks.put("isAdmin", SecurityUtils.hasRole(SystemConstants.ADMIN_ROLE_CODE));
        checks.put("isDeptManager", SecurityUtils.hasRole(SystemConstants.DEPT_MANAGER_ROLE_CODE));
        checks.put("isFinanceManager", SecurityUtils.hasRole(SystemConstants.FINANCE_MANAGER_ROLE_CODE));
        checks.put("isHrManager", SecurityUtils.hasRole(SystemConstants.HR_MANAGER_ROLE_CODE));
        checks.put("isUser", SecurityUtils.hasRole(SystemConstants.USER_ROLE_CODE));

        // 检查权限字符串
        checks.put("hasListPermission", SecurityUtils.hasPermission("example:role:list"));
        checks.put("hasAdminPermission", SecurityUtils.hasPermission("system:user:list"));

        return Result.success(checks);
    }
}
