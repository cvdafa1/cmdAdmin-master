package com.cmdadmin.system.controller;

import com.cmdadmin.common.annotation.OperLog;
import com.cmdadmin.common.constants.BusinessType;
import com.cmdadmin.common.response.Result;
import com.cmdadmin.system.entity.SysDept;
import com.cmdadmin.system.service.SysDeptService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 部门控制器
 * 实现部门相关的RESTful API接口
 * 用于组织架构管理
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@RestController
@RequestMapping("/system/depts")
public class SysDeptController {

    @Autowired
    private SysDeptService sysDeptService;

    /**
     * 获取部门树
     * 用于组织架构管理页面
     *
     * @return 部门树
     */
    @GetMapping
    @PreAuthorize("hasAuthority('system:dept:list')")
    @OperLog(title = "部门管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<List<SysDept>> getDeptTree() {
        List<SysDept> deptTree = sysDeptService.getDeptTree();
        return Result.success(deptTree);
    }

    /**
     * 根据部门ID获取部门信息
     *
     * @param deptId 部门ID
     * @return 部门信息
     */
    @GetMapping("/{deptId}")
    @PreAuthorize("hasAuthority('system:dept:info')")
    @OperLog(title = "部门管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<SysDept> getDeptById(@PathVariable String deptId) {
        SysDept dept = sysDeptService.getDeptById(deptId);
        if (dept == null) {
            return Result.error("部门不存在");
        }
        return Result.success(dept);
    }

    /**
     * 创建部门
     *
     * @param dept 部门对象
     * @return 创建结果
     */
    @PostMapping
    @PreAuthorize("hasAuthority('system:dept:save')")
    @OperLog(title = "部门管理", businessType = BusinessType.INSERT, businessTypeName = "新增", operatorType = "0")
    public Result<SysDept> createDept(@RequestBody SysDept dept) {
        SysDept savedDept = sysDeptService.saveDept(dept);
        return Result.success(savedDept, "创建成功");
    }

    /**
     * 更新部门信息
     *
     * @param deptId 部门ID
     * @param dept 部门对象
     * @return 更新结果
     */
    @PutMapping("/{deptId}")
    @PreAuthorize("hasAuthority('system:dept:save')")
    @OperLog(title = "部门管理", businessType = BusinessType.UPDATE, businessTypeName = "修改", operatorType = "0")
    public Result<SysDept> updateDept(@PathVariable String deptId, @RequestBody SysDept dept) {
        dept.setId(deptId);
        SysDept savedDept = sysDeptService.saveDept(dept);
        return Result.success(savedDept, "更新成功");
    }

    /**
     * 删除部门信息
     *
     * @param deptId 部门ID
     * @return 删除结果
     */
    @DeleteMapping("/{deptId}")
    @PreAuthorize("hasAuthority('system:dept:delete')")
    @OperLog(title = "部门管理", businessType = BusinessType.DELETE, businessTypeName = "删除", operatorType = "0")
    public Result<Void> deleteDept(@PathVariable String deptId) {
        sysDeptService.deleteDept(deptId);
        return Result.success(null, "删除成功");
    }

    /**
     * 批量删除部门
     *
     * @param deptIds 部门ID列表
     * @return 删除结果
     */
    @DeleteMapping
    @PreAuthorize("hasAuthority('system:dept:delete')")
    @OperLog(title = "部门管理", businessType = BusinessType.DELETE, businessTypeName = "批量删除", operatorType = "0")
    public Result<Void> deleteDepts(@RequestBody List<String> deptIds) {
        for (String deptId : deptIds) {
            sysDeptService.deleteDept(deptId);
        }
        return Result.success(null, "批量删除成功");
    }
}
