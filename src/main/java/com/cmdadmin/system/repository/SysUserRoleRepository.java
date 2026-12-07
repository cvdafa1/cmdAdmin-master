package com.cmdadmin.system.repository;

import com.cmdadmin.system.entity.SysUserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 用户角色关联数据访问层
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Repository
public interface SysUserRoleRepository extends JpaRepository<SysUserRole, String> {

    /**
     * 根据用户ID删除关联
     *
     * @param userId 用户ID
     */
    @Modifying
    @Query("DELETE FROM SysUserRole ur WHERE ur.userId = :userId")
    void deleteByUserId(@Param("userId") String userId);

    /**
     * 根据用户ID查询关联列表
     *
     * @param userId 用户ID
     * @return 关联列表
     */
    List<SysUserRole> findByUserId(String userId);

    /**
     * 根据角色ID查询关联列表
     *
     * @param roleId 角色ID
     * @return 关联列表
     */
    List<SysUserRole> findByRoleId(String roleId);

    /**
     * 根据用户ID和角色ID删除关联
     *
     * @param userId 用户ID
     * @param roleId 角色ID
     */
    @Modifying
    @Query("DELETE FROM SysUserRole ur WHERE ur.userId = :userId AND ur.roleId = :roleId")
    void deleteByUserIdAndRoleId(@Param("userId") String userId, @Param("roleId") String roleId);
}
