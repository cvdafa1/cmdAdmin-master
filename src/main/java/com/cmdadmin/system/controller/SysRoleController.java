package com.cmdadmin.system.controller;

import com.cmdadmin.common.annotation.OperLog;
import com.cmdadmin.common.constants.BusinessType;
import com.cmdadmin.common.response.Result;
import com.cmdadmin.system.entity.SysRole;
import com.cmdadmin.system.service.SysRoleService;

import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色控制器
 * 实现角色相关的RESTful API接口
 * 用于权限管理
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@RestController
@RequestMapping("/system/roles")
public class SysRoleController {

    @Autowired
    private SysRoleService sysRoleService;

    /**
     * 获取角色列表（不分页）
     * 用于角色管理页面
     *
     * @param roleName 角色名称搜索条件
     * @param roleKey 角色编码搜索条件
     * @param status 状态搜索条件
     * @return 全部角色列表
     */
    @GetMapping
    @PreAuthorize("hasAuthority('system:role:list')")
    @OperLog(title = "角色管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<List<SysRole>> getRolesList(
            @RequestParam(value = "roleName", required = false) String roleName,
            @RequestParam(value = "roleKey", required = false) String roleKey,
            @RequestParam(value = "status", required = false) String status) {
        List<SysRole> roles = sysRoleService.getAllRoles(roleName, roleKey, status);
        return Result.success(roles);
    }

    /**
     * 根据角色ID获取角色信息
     *
     * @param roleId 角色ID
     * @return 角色信息
     */
    @GetMapping("/{roleId}")
    @PreAuthorize("hasAuthority('system:role:info')")
    @OperLog(title = "角色管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<SysRole> getRoleById(@PathVariable String roleId) {
        SysRole role = sysRoleService.getRoleById(roleId);
        if (role == null) {
            return Result.error("角色不存在");
        }
        return Result.success(role);
    }

    /**
     * 创建角色
     *
     * @param role 角色对象
     * @return 创建结果
     */
    @PostMapping
    @PreAuthorize("hasAuthority('system:role:save')")
    @OperLog(title = "角色管理", businessType = BusinessType.INSERT, businessTypeName = "新增", operatorType = "0")
    public Result<SysRole> createRole(@RequestBody SysRole role) {
        SysRole savedRole = sysRoleService.saveRole(role);
        return Result.success(savedRole, "创建成功");
    }

    /**
     * 更新角色信息
     *
     * @param roleId 角色ID
     * @param role 角色对象
     * @return 更新结果
     */
    @PutMapping("/{roleId}")
    @PreAuthorize("hasAuthority('system:role:save')")
    @OperLog(title = "角色管理", businessType = BusinessType.UPDATE, businessTypeName = "修改", operatorType = "0")
    public Result<SysRole> updateRole(@PathVariable String roleId, @RequestBody SysRole role) {
        role.setId(roleId);
        SysRole savedRole = sysRoleService.saveRole(role);
        return Result.success(savedRole, "更新成功");
    }

    /**
     * 删除角色信息
     *
     * @param roleId 角色ID
     * @return 删除结果
     */
    @DeleteMapping("/{roleId}")
    @PreAuthorize("hasAuthority('system:role:delete')")
    @OperLog(title = "角色管理", businessType = BusinessType.DELETE, businessTypeName = "删除", operatorType = "0")
    public Result<Void> deleteRole(@PathVariable String roleId) {
        return sysRoleService.deleteRole(roleId);
    }

    /**
     * 批量删除角色
     *
     * @param roleIds 角色ID列表
     * @return 删除结果
     */
    @DeleteMapping
    @PreAuthorize("hasAuthority('system:role:delete')")
    @OperLog(title = "角色管理", businessType = BusinessType.DELETE, businessTypeName = "批量删除", operatorType = "0")
    public Result<Void> deleteRoles(@RequestBody List<String> roleIds) {
        for (String roleId : roleIds) {
            sysRoleService.deleteRole(roleId);
        }
        return Result.success(null, "批量删除成功");
    }

    /**
     * 更新角色状态
     *
     * @param roleId 角色ID
     * @param status 角色状态
     * @return 更新结果
     */
    @PatchMapping("/{roleId}/status")
    @PreAuthorize("hasAuthority('system:role:status')")
    @OperLog(title = "角色管理", businessType = BusinessType.UPDATE, businessTypeName = "修改状态", operatorType = "0")
    public Result<Void> updateRoleStatus(@PathVariable String roleId, @RequestBody String status) {
        SysRole role = sysRoleService.getRoleById(roleId);
        if (role == null) {
            return Result.error("角色不存在");
        }
        role.setStatus(status);
        sysRoleService.saveRole(role);
        return Result.success(null, "状态更新成功");
    }

    /**
     * 获取角色菜单权限
     * 用于角色权限分配页面
     *
     * @param roleId 角色ID
     * @return 菜单权限列表
     */
    @GetMapping("/{roleId}/menus")
    @PreAuthorize("hasAuthority('system:role:menu')")
    @OperLog(title = "角色管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<List<String>> getRoleMenu(@PathVariable String roleId) {
        List<String> menuIds = sysRoleService.getRoleMenuIds(roleId);
        return Result.success(menuIds);
    }

    /**
     * 分配角色菜单权限
     * 用于角色权限分配
     *
     * @param roleId 角色ID
     * @param request 请求体
     * @return 分配结果
     */
    @PutMapping("/{roleId}/menus")
    @PreAuthorize("hasAuthority('system:role:menu:assign')")
    @OperLog(title = "角色管理", businessType = BusinessType.UPDATE, businessTypeName = "分配权限", operatorType = "0")
    public Result<Void> assignRoleMenu(@PathVariable String roleId, @RequestBody MenuAssignRequest request) {
        sysRoleService.assignRoleMenu(roleId, request.getMenuIds());
        return Result.success(null, "权限分配成功");
    }

    /**
     * 菜单分配请求类
     */
    @Setter
    @Getter
    static class MenuAssignRequest {
        private List<String> menuIds;
    }

    /**
     * 获取角色数据范围权限
     * 用于角色权限分配页面
     *
     * @param roleId 角色ID
     * @return 部门权限列表
     */
    @GetMapping("/{roleId}/dataScope")
    @PreAuthorize("hasAuthority('system:role:menu')")
    @OperLog(title = "角色管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<DataScopeResponse> getRoleDataScope(@PathVariable String roleId) {
        SysRole role = sysRoleService.getRoleById(roleId);
        if (role == null) {
            return Result.error("角色不存在");
        }
        List<String> deptIds = sysRoleService.getRoleDataScope(roleId);
        DataScopeResponse response = new DataScopeResponse();
        response.setDataScope(role.getDataScope());
        response.setDeptIds(deptIds);
        return Result.success(response);
    }

    /**
     * 分配角色数据范围权限
     * 用于角色数据权限分配
     *
     * @param roleId 角色ID
     * @param request 请求体
     * @return 分配结果
     */
    @PutMapping("/{roleId}/dataScope")
    @PreAuthorize("hasAuthority('system:role:menu:assign')")
    @OperLog(title = "角色管理", businessType = BusinessType.UPDATE, businessTypeName = "分配数据权限", operatorType = "0")
    public Result<Void> assignRoleDataScope(@PathVariable String roleId, @RequestBody DataScopeRequest request) {
        sysRoleService.assignRoleDataScope(roleId, request.getDataScope(), request.getDeptIds());
        return Result.success(null, "数据权限分配成功");
    }

    /**
     * 数据范围权限响应类
     */
    @Setter
    @Getter
    static class DataScopeResponse {
        private String dataScope;
        private List<String> deptIds;
    }

    /**
     * 数据范围权限请求类
     */
    @Setter
    @Getter
    static class DataScopeRequest {
        private String dataScope;
        private List<String> deptIds;
    }
}
