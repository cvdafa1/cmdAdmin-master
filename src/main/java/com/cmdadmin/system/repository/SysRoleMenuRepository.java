package com.cmdadmin.system.repository;

import com.cmdadmin.system.entity.SysRoleMenu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 角色菜单关联数据访问层
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Repository
public interface SysRoleMenuRepository extends JpaRepository<SysRoleMenu, String> {

    /**
     * 根据角色ID删除关联
     *
     * @param roleId 角色ID
     */
    @Modifying
    @Query("DELETE FROM SysRoleMenu rm WHERE rm.roleId = :roleId")
    void deleteByRoleId(@Param("roleId") String roleId);

    /**
     * 根据角色ID查询关联列表
     *
     * @param roleId 角色ID
     * @return 关联列表
     */
    List<SysRoleMenu> findByRoleId(String roleId);
}
