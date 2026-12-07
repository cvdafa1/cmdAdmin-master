package com.cmdadmin.system.repository;

import com.cmdadmin.system.entity.SysRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 角色数据访问层
 * 提供角色相关的数据库操作
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
public interface SysRoleRepository extends JpaRepository<SysRole, String>, JpaSpecificationExecutor<SysRole> {

    /**
     * 根据用户ID查询角色列表
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    @Query(value = "SELECT r.* FROM sys_role r " +
            "INNER JOIN sys_user_role ur ON r.id = ur.role_id " +
            "WHERE ur.user_id = :userId AND r.status = '0'", nativeQuery = true)
    List<SysRole> findRolesByUserId(@Param("userId") String userId);

    /**
     * 根据角色名称查询角色
     *
     * @param roleName 角色名称
     * @return 角色对象
     */
    SysRole findByRoleName(String roleName);

    /**
     * 根据角色权限字符串查询角色
     *
     * @param roleKey 角色权限字符串
     * @return 角色对象
     */
    SysRole findByRoleKey(String roleKey);

    /**
     * 查询所有可用角色（状态正常）
     *
     * @param status 状态
     * @return 角色列表
     */
    List<SysRole> findByStatus(String status);

}