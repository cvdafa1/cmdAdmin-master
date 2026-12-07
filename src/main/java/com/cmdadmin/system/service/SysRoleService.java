package com.cmdadmin.system.service;

import com.cmdadmin.common.response.Result;
import com.cmdadmin.system.entity.SysMenu;
import com.cmdadmin.system.entity.SysRole;
import com.cmdadmin.system.entity.SysRoleMenu;
import com.cmdadmin.system.entity.SysRoleDept;
import com.cmdadmin.system.entity.SysUserRole;
import com.cmdadmin.system.repository.SysRoleRepository;
import com.cmdadmin.system.repository.SysRoleMenuRepository;
import com.cmdadmin.system.repository.SysRoleDeptRepository;
import com.cmdadmin.system.repository.SysUserRoleRepository;
import com.cmdadmin.system.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import jakarta.persistence.criteria.Predicate;

/**
 * 角色业务逻辑层
 * 实现角色相关的业务功能
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Service
public class SysRoleService {

    @Autowired
    private SysRoleRepository sysRoleRepository;

    @Autowired
    private SysMenuService sysMenuService;

    @Autowired
    private SysRoleMenuRepository sysRoleMenuRepository;

    @Autowired
    private SysUserRoleRepository sysUserRoleRepository;

    @Autowired
    private SysRoleDeptRepository sysRoleDeptRepository;

    /**
     * 根据角色ID获取角色信息
     *
     * @param roleId 角色ID
     * @return 角色对象
     */
    public SysRole getRoleById(String roleId) {
        return sysRoleRepository.findById(roleId).orElse(null);
    }

    /**
     * 根据用户ID获取角色列表
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    public List<SysRole> getRolesByUserId(String userId) {
        return sysRoleRepository.findRolesByUserId(userId);
    }

    /**
     * 获取所有角色列表
     *
     * @return 角色列表
     */
    public List<SysRole> getAllRoles() {
        return sysRoleRepository.findByStatus("0");
    }

    /**
     * 获取所有角色列表（带搜索条件）
     *
     * @param roleName 角色名称搜索条件
     * @param roleKey 角色编码搜索条件
     * @param status 状态搜索条件
     * @return 角色列表
     */
    public List<SysRole> getAllRoles(String roleName, String roleKey, String status) {
        // 构建查询条件
        Specification<SysRole> spec = (root, query, cb) -> {
            ArrayList<Predicate> predicates = new ArrayList<>();

            // 角色名称搜索
            if (roleName != null && !roleName.isEmpty()) {
                predicates.add(cb.like(root.get("roleName"), "%" + roleName + "%"));
            }

            // 角色编码搜索
            if (roleKey != null && !roleKey.isEmpty()) {
                predicates.add(cb.like(root.get("roleKey"), "%" + roleKey + "%"));
            }

            // 状态搜索
            if (status != null && !status.isEmpty()) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return sysRoleRepository.findAll(spec);
    }

    /**
     * 获取角色列表（分页）
     *
     * @param pageable 分页参数
     * @param roleName 角色名称搜索条件
     * @param roleKey 角色编码搜索条件
     * @param status 状态搜索条件
     * @return 分页角色列表
     */
    public Page<SysRole> getRolesPage(Pageable pageable, String roleName, String roleKey, String status) {
        // 构建查询条件
        Specification<SysRole> spec = (root, query, cb) -> {
            ArrayList<Predicate> predicates = new ArrayList<>();
            
            // 角色名称搜索
            if (roleName != null && !roleName.isEmpty()) {
                predicates.add(cb.like(root.get("roleName"), "%" + roleName + "%"));
            }
            
            // 角色编码搜索
            if (roleKey != null && !roleKey.isEmpty()) {
                predicates.add(cb.like(root.get("roleKey"), "%" + roleKey + "%"));
            }
            
            // 状态搜索
            if (status != null && !status.isEmpty()) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        
        return sysRoleRepository.findAll(spec, pageable);
    }

    /**
     * 保存角色信息
     *
     * @param role 角色对象
     * @return 保存后的角色对象
     */
    public SysRole saveRole(SysRole role) {
        return sysRoleRepository.save(role);
    }

    /**
     * 删除角色信息
     * 如果角色正在被用户使用，则不允许删除
     *
     * @param roleId 角色ID
     * @return 删除结果，如果角色正在被使用返回业务错误
     */
    public Result<Void> deleteRole(String roleId) {
        // 检查是否有用户正在使用该角色
        List<SysUserRole> userRoles = sysUserRoleRepository.findByRoleId(roleId);
        if (!userRoles.isEmpty()) {
            return Result.error("该角色正在被用户使用，无法删除");
        }
        sysRoleRepository.deleteById(roleId);
        return Result.success(null, "删除成功");
    }

    /**
     * 根据角色名称获取角色信息
     *
     * @param roleName 角色名称
     * @return 角色对象
     */
    public SysRole getRoleByRoleName(String roleName) {
        return sysRoleRepository.findByRoleName(roleName);
    }

    /**
     * 根据角色权限字符串获取角色信息
     *
     * @param roleKey 角色权限字符串
     * @return 角色对象
     */
    public SysRole getRoleByRoleKey(String roleKey) {
        return sysRoleRepository.findByRoleKey(roleKey);
    }

    /**
     * 获取角色菜单权限
     * 用于角色权限分配页面
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    public List<String> getRoleMenuIds(String roleId) {
        return sysMenuService.getMenuIdsByRoleId(roleId);
    }

    /**
     * 获取角色菜单权限（树形结构）
     * 用于角色权限分配页面
     *
     * @param roleId 角色ID
     * @return 菜单树
     */
    public List<SysMenu> getRoleMenus(String roleId) {
        return sysMenuService.getMenusByRoleId(roleId);
    }

    /**
     * 分配角色菜单权限
     * 用于角色权限分配
     *
     * @param roleId 角色ID
     * @param menuIds 菜单ID列表
     */
    @Transactional
    public void assignRoleMenu(String roleId, List<String> menuIds) {
        // 删除旧的角色菜单关联
        sysRoleMenuRepository.deleteByRoleId(roleId);

        // 添加新的角色菜单关联
        if (menuIds != null && !menuIds.isEmpty()) {
            for (String menuId : menuIds) {
                SysRoleMenu roleMenu = new SysRoleMenu();
                roleMenu.setId(UUID.randomUUID().toString());
                roleMenu.setRoleId(roleId);
                roleMenu.setMenuId(menuId);
                sysRoleMenuRepository.save(roleMenu);
            }
        }
    }

    /**
     * 分配用户角色关联
     * 用于用户角色分配
     *
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     */
    @Transactional
    public void assignUserRole(String userId, List<String> roleIds) {
        // 删除旧的用户角色关联
        sysUserRoleRepository.deleteByUserId(userId);

        // 添加新的用户角色关联
        if (roleIds != null && !roleIds.isEmpty()) {
            for (String roleId : roleIds) {
                SysUserRole userRole = new SysUserRole();
                userRole.setId(UUID.randomUUID().toString());
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                sysUserRoleRepository.save(userRole);
            }
        }
    }

    /**
     * 获取角色数据范围权限
     * 用于角色权限分配页面
     *
     * @param roleId 角色ID
     * @return 部门ID列表
     */
    public List<String> getRoleDataScope(String roleId) {
        return sysRoleDeptRepository.findByRoleId(roleId).stream()
                .map(SysRoleDept::getDeptId)
                .toList();
    }

    /**
     * 分配角色数据范围权限
     * 用于角色数据权限分配
     *
     * @param roleId 角色ID
     * @param dataScope 数据范围类型
     * @param deptIds 部门ID列表（当dataScope为2时使用）
     */
    @Transactional
    public void assignRoleDataScope(String roleId, String dataScope, List<String> deptIds) {
        // 更新角色的数据范围类型
        SysRole role = sysRoleRepository.findById(roleId).orElse(null);
        if (role != null) {
            role.setDataScope(dataScope);
            sysRoleRepository.save(role);
        }

        // 删除旧的角色部门关联
        sysRoleDeptRepository.deleteByRoleId(roleId);

        // 如果是自定义数据权限，添加新的角色部门关联
        if ("2".equals(dataScope) && deptIds != null && !deptIds.isEmpty()) {
            for (String deptId : deptIds) {
                SysRoleDept roleDept = new SysRoleDept();
                roleDept.setId(UUID.randomUUID().toString());
                roleDept.setRoleId(roleId);
                roleDept.setDeptId(deptId);
                sysRoleDeptRepository.save(roleDept);
            }
        }
    }

}