package com.cmdadmin.common.aspect;

import com.cmdadmin.common.annotation.DataScope;
import com.cmdadmin.common.utils.SecurityUtils;
import com.cmdadmin.system.entity.SysDept;
import com.cmdadmin.system.entity.SysRole;
import com.cmdadmin.system.entity.SysUser;
import com.cmdadmin.system.service.SysDeptService;
import com.cmdadmin.system.service.SysRoleService;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据范围AOP切面
 * 用于拦截带有@DataScope注解的方法，自动拼接数据权限SQL条件
 * 使用方式：
 * 1. 在Service方法上添加 @DataScope 注解
 * 2. 通过 DataScopeContext.getSql() 获取SQL条件
 * 3. 将SQL条件拼接到查询中
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Aspect
@Component
public class DataScopeAspect {

    @Autowired
    private SysRoleService sysRoleService;

    @Autowired
    private SysDeptService sysDeptService;

    /**
     * 前置通知，用于数据权限过滤
     * 在方法执行前，根据当前用户的角色数据范围拼接SQL条件
     *
     * @param joinPoint 连接点
     * @param dataScope 数据范围注解
     */
    @Before("@annotation(dataScope)")
    public void before(JoinPoint joinPoint, DataScope dataScope) {
        // 清除之前的上下文
        DataScopeContext.clear();

        // 获取当前登录用户
        SysUser user = SecurityUtils.getCurrentUserInfo();
        if (user == null) {
            return;
        }

        // 如果是超级管理员，不添加任何条件（全部数据权限）
        if (SecurityUtils.isAdmin()) {
            return;
        }

        // 获取用户的角色列表
        List<SysRole> roles = sysRoleService.getRolesByUserId(user.getId());
        if (roles == null || roles.isEmpty()) {
            // 没有角色，默认仅本人数据
            String sql = buildSelfSql(dataScope, user.getId());
            DataScopeContext.setSql(sql);
            return;
        }

        // 处理数据范围，拼接SQL条件
        String sql = buildDataScopeSql(dataScope, user, roles);
        if (!sql.isEmpty()) {
            DataScopeContext.setSql(sql);
        }
    }

    /**
     * 后置通知，清除数据权限上下文
     */
    @After("@annotation(com.cmdadmin.common.annotation.DataScope)")
    public void after() {
        DataScopeContext.clear();
    }

    /**
     * 构建数据权限SQL条件
     *
     * @param dataScope 数据范围注解
     * @param user      当前用户
     * @param roles     用户角色列表
     * @return SQL条件字符串
     */
    private String buildDataScopeSql(DataScope dataScope, SysUser user, List<SysRole> roles) {
        StringBuilder sql = new StringBuilder();
        boolean hasAllScope = false;

        for (SysRole role : roles) {
            String dataScopeType = role.getDataScope();
            if (dataScopeType == null) {
                continue;
            }

            // 如果包含全部数据权限，直接返回空（不添加任何条件）
            if ("1".equals(dataScopeType)) {
                hasAllScope = true;
                break;
            }

            // 拼接OR条件
            if (!sql.isEmpty()) {
                sql.append(" OR ");
            }

            switch (dataScopeType) {
                case "2": // 自定义数据权限
                    List<String> deptIds = getCustomDeptIds(roles);
                    if (!deptIds.isEmpty()) {
                        sql.append(buildDeptInSql(dataScope, deptIds));
                    }
                    break;

                case "3": // 本部门数据权限
                    sql.append(buildDeptSql(dataScope, user.getDeptId()));
                    break;

                case "4": // 本部门及以下数据权限
                    List<String> childDeptIds = getChildDeptIds(user.getDeptId());
                    if (!childDeptIds.isEmpty()) {
                        sql.append(buildDeptInSql(dataScope, childDeptIds));
                    } else {
                        sql.append(buildDeptSql(dataScope, user.getDeptId()));
                    }
                    break;

                case "5": // 仅本人数据权限
                    sql.append(buildSelfSql(dataScope, user.getId()));
                    break;

                default:
                    break;
            }
        }

        // 如果有全部数据权限，返回空字符串
        if (hasAllScope) {
            return "";
        }

        // 返回拼接好的SQL条件
        if (!sql.isEmpty()) {
            return " AND (" + sql.toString() + ")";
        }

        // 默认仅本人数据
        return " AND (" + buildSelfSql(dataScope, user.getId()) + ")";
    }

    /**
     * 构建部门IN条件
     */
    private String buildDeptInSql(DataScope dataScope, List<String> deptIds) {
        String deptField = getFullDeptField(dataScope);
        return deptField + " IN ('" +
                String.join("','", deptIds) +
                "')";
    }

    /**
     * 构建部门等于条件
     */
    private String buildDeptSql(DataScope dataScope, String deptId) {
        String deptField = getFullDeptField(dataScope);
        return deptField + " = '" + deptId + "'";
    }

    /**
     * 构建本人数据条件
     */
    private String buildSelfSql(DataScope dataScope, String userId) {
        String userField = getFullUserField(dataScope);
        return userField + " = '" + userId + "'";
    }

    /**
     * 获取完整的部门字段名（带别名）
     */
    private String getFullDeptField(DataScope dataScope) {
        String alias = dataScope.deptAlias();
        String field = dataScope.deptField();
        return alias.isEmpty() ? field : alias + "." + field;
    }

    /**
     * 获取完整的用户字段名（带别名）
     */
    private String getFullUserField(DataScope dataScope) {
        String alias = dataScope.userAlias();
        String field = dataScope.userField();
        return alias.isEmpty() ? field : alias + "." + field;
    }

    /**
     * 获取自定义数据权限的部门ID列表
     */
    private List<String> getCustomDeptIds(List<SysRole> roles) {
        List<String> deptIds = new ArrayList<>();
        for (SysRole role : roles) {
            if ("2".equals(role.getDataScope())) {
                List<String> ids = sysRoleService.getRoleDataScope(role.getId());
                if (ids != null) {
                    deptIds.addAll(ids);
                }
            }
        }
        return deptIds;
    }

    /**
     * 获取部门及其所有子部门的ID列表
     *
     * @param deptId 部门ID
     * @return 部门ID列表（包含当前部门及其所有子部门）
     */
    private List<String> getChildDeptIds(String deptId) {
        List<String> deptIds = new ArrayList<>();
        deptIds.add(deptId); // 添加当前部门

        // 获取所有部门
        List<SysDept> allDepts = sysDeptService.getAllDepts();

        // 递归获取子部门
        collectChildDeptIds(deptId, allDepts, deptIds);

        return deptIds;
    }

    /**
     * 递归收集子部门ID
     */
    private void collectChildDeptIds(String parentId, List<SysDept> allDepts, List<String> result) {
        for (SysDept dept : allDepts) {
            if (parentId.equals(dept.getParentId())) {
                result.add(dept.getId());
                // 递归获取子部门的子部门
                collectChildDeptIds(dept.getId(), allDepts, result);
            }
        }
    }
}
