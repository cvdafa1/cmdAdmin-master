package com.cmdadmin.system.repository;

import com.cmdadmin.system.entity.SysMenu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 菜单数据访问层
 * 提供菜单相关的数据库操作
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
public interface SysMenuRepository extends JpaRepository<SysMenu, String> {

    /**
     * 根据用户ID查询菜单列表
     * 用于动态路由生成
     *
     * @param userId 用户ID
     * @return 菜单列表
     */
    @Query(value = "SELECT DISTINCT m.* FROM sys_menu m " +
            "INNER JOIN sys_role_menu rm ON m.id = rm.menu_id " +
            "INNER JOIN sys_user_role ur ON rm.role_id = ur.role_id " +
            "INNER JOIN sys_user u ON ur.user_id = u.id " +
            "WHERE u.id = :userId AND m.status = '0' AND m.visible = '0' " +
            "ORDER BY m.order_num ASC", nativeQuery = true)
    List<SysMenu> findMenusByUserId(@Param("userId") String userId);

    /**
     * 根据角色ID查询菜单ID列表
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    @Query(value = "SELECT menu_id FROM sys_role_menu WHERE role_id = :roleId", nativeQuery = true)
    List<String> findMenuIdsByRoleId(@Param("roleId") String roleId);

    /**
     * 根据角色ID查询菜单列表
     *
     * @param roleId 角色ID
     * @return 菜单列表
     */
    @Query(value = "SELECT DISTINCT m.* FROM sys_menu m " +
            "INNER JOIN sys_role_menu rm ON m.id = rm.menu_id " +
            "WHERE rm.role_id = :roleId AND m.status = '0' AND m.visible = '0' " +
            "ORDER BY m.order_num ASC", nativeQuery = true)
    List<SysMenu> findMenusByRoleId(@Param("roleId") String roleId);

    /**
     * 查询所有可用的菜单（状态正常且显示）
     *
     * @return 菜单列表
     */
    List<SysMenu> findByStatusAndVisibleOrderByOrderNumAsc(String status, String visible);

    /**
     * 根据菜单类型查询菜单列表
     *
     * @param menuTypes 菜单类型列表
     * @return 菜单列表
     */
    List<SysMenu> findByMenuTypeInOrderByOrderNumAsc(List<String> menuTypes);

}