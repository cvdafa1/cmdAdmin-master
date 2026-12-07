package com.cmdadmin.system.repository;

import com.cmdadmin.system.entity.SysRoleDept;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 角色部门关联数据访问层
 * 用于数据权限管理
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Repository
public interface SysRoleDeptRepository extends JpaRepository<SysRoleDept, String> {

    /**
     * 根据角色ID删除关联
     *
     * @param roleId 角色ID
     */
    @Modifying
    @Query("DELETE FROM SysRoleDept rd WHERE rd.roleId = :roleId")
    void deleteByRoleId(@Param("roleId") String roleId);

    /**
     * 根据角色ID查询关联列表
     *
     * @param roleId 角色ID
     * @return 关联列表
     */
    List<SysRoleDept> findByRoleId(String roleId);

    /**
     * 根据角色ID列表查询部门ID列表
     *
     * @param roleIds 角色ID列表
     * @return 部门ID列表
     */
    @Query("SELECT DISTINCT rd.deptId FROM SysRoleDept rd WHERE rd.roleId IN :roleIds")
    List<String> findDeptIdsByRoleIds(@Param("roleIds") List<String> roleIds);
}
