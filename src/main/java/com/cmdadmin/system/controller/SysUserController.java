package com.cmdadmin.system.controller;

import com.cmdadmin.common.annotation.OperLog;
import com.cmdadmin.common.constants.BusinessType;
import com.cmdadmin.common.response.Result;
import com.cmdadmin.system.entity.SysUser;
import com.cmdadmin.system.service.SysUserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户控制器
 * 实现用户相关的RESTful API接口
 * 用于用户管理功能
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@RestController
@RequestMapping("/system/users")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    /**
     * 获取用户列表（分页）
     * 用于用户管理页面
     *
     * @param pageable 分页参数
     * @param userName 用户名搜索条件
     * @param nickName 昵称搜索条件
     * @param status 状态搜索条件
     * @param deptId 部门ID搜索条件
     * @return 分页用户列表
     */
    @GetMapping
    @PreAuthorize("hasAuthority('system:user:list')")
    @OperLog(title = "用户管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<Page<SysUser>> getUsersPage(
            @PageableDefault(size = 10, sort = "id") Pageable pageable,
            @RequestParam(value = "userName", required = false) String userName,
            @RequestParam(value = "nickName", required = false) String nickName,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "deptId", required = false) String deptId) {
        Page<SysUser> users = sysUserService.getUsersPage(pageable, userName, nickName, status, deptId);
        return Result.success(users);
    }

    /**
     * 根据用户ID获取用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    @GetMapping("/{userId}")
    @PreAuthorize("hasAuthority('system:user:info')")
    @OperLog(title = "用户管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<SysUser> getUserById(@PathVariable String userId) {
        SysUser user = sysUserService.getUserInfo(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(user);
    }

    /**
     * 创建用户
     *
     * @param user 用户对象
     * @return 创建结果
     */
    @PostMapping
    @PreAuthorize("hasAuthority('system:user:save')")
    @OperLog(title = "用户管理", businessType = BusinessType.INSERT, businessTypeName = "新增", operatorType = "0")
    public Result<SysUser> createUser(@RequestBody SysUser user) {
        SysUser savedUser = sysUserService.saveUser(user);
        return Result.success(savedUser, "创建成功");
    }

    /**
     * 更新用户信息
     *
     * @param userId 用户ID
     * @param user 用户对象
     * @return 更新结果
     */
    @PutMapping("/{userId}")
    @PreAuthorize("hasAuthority('system:user:save')")
    @OperLog(title = "用户管理", businessType = BusinessType.UPDATE, businessTypeName = "修改", operatorType = "0")
    public Result<SysUser> updateUser(@PathVariable String userId, @RequestBody SysUser user) {
        user.setId(userId);
        SysUser savedUser = sysUserService.saveUser(user);
        return Result.success(savedUser, "更新成功");
    }

    /**
     * 删除用户信息
     *
     * @param userId 用户ID
     * @return 删除结果
     */
    @DeleteMapping("/{userId}")
    @PreAuthorize("hasAuthority('system:user:delete')")
    @OperLog(title = "用户管理", businessType = BusinessType.DELETE, businessTypeName = "删除", operatorType = "0")
    public Result<Void> deleteUser(@PathVariable String userId) {
        sysUserService.deleteUser(userId);
        return Result.success(null, "删除成功");
    }

    /**
     * 批量删除用户
     *
     * @param userIds 用户ID列表
     * @return 删除结果
     */
    @DeleteMapping
    @PreAuthorize("hasAuthority('system:user:delete')")
    @OperLog(title = "用户管理", businessType = BusinessType.DELETE, businessTypeName = "批量删除", operatorType = "0")
    public Result<Void> deleteUsers(@RequestBody List<String> userIds) {
        sysUserService.deleteUsers(userIds);
        return Result.success(null, "批量删除成功");
    }

    /**
     * 更新用户状态
     *
     * @param userId 用户ID
     * @param status 用户状态
     * @return 更新结果
     */
    @PatchMapping("/{userId}/status")
    @PreAuthorize("hasAuthority('system:user:status')")
    @OperLog(title = "用户管理", businessType = BusinessType.UPDATE, businessTypeName = "修改状态", operatorType = "0")
    public Result<Void> updateUserStatus(@PathVariable String userId, @RequestBody String status) {
        sysUserService.updateUserStatus(userId, status);
        return Result.success(null, "状态更新成功");
    }

    /**
     * 根据角色ID获取用户列表（分页）
     * 用于角色管理页面查看该角色下的用户
     *
     * @param roleId 角色ID
     * @param pageable 分页参数
     * @return 分页用户列表
     */
    @GetMapping(params = "roleId")
    @PreAuthorize("hasAuthority('system:user:list')")
    @OperLog(title = "用户管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<Page<SysUser>> getUsersByRoleId(
            @RequestParam String roleId,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        Page<SysUser> users = sysUserService.getUsersByRoleId(roleId, pageable);
        return Result.success(users);
    }

    /**
     * 移除用户的角色
     * 用于角色管理页面将用户从角色中移除
     *
     * @param userId 用户ID
     * @param roleId 角色ID
     * @return 操作结果
     */
    @DeleteMapping("/{userId}/roles/{roleId}")
    @PreAuthorize("hasAuthority('system:user:save')")
    @OperLog(title = "用户管理", businessType = BusinessType.DELETE, businessTypeName = "移除角色", operatorType = "0")
    public Result<Void> removeUserRole(@PathVariable String userId, @PathVariable String roleId) {
        sysUserService.removeUserRole(userId, roleId);
        return Result.success(null, "移除成功");
    }
}
