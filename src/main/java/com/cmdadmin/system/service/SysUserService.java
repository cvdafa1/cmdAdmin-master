package com.cmdadmin.system.service;

import com.cmdadmin.common.entity.BaseEntity;
import com.cmdadmin.system.entity.SysUser;
import com.cmdadmin.system.entity.SysUserRole;
import com.cmdadmin.system.repository.SysUserRepository;
import com.cmdadmin.system.repository.SysUserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.persistence.criteria.Predicate;

/**
 * 用户业务逻辑层
 * 实现用户相关的业务功能
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class SysUserService {

    private final SysUserRepository sysUserRepository;
    private final SysUserRoleRepository sysUserRoleRepository;
    private final SysMenuService sysMenuService;
    private final SysRoleService sysRoleService;
    private final SysPostService sysPostService;
    private final BCryptPasswordEncoder passwordEncoder;

    /**
     * 根据用户名获取用户信息
     *
     * @param userName 用户名
     * @return 用户对象
     */
    public SysUser getUserByUserName(String userName) {
        return sysUserRepository.findByUserName(userName);
    }

    /**
     * 根据用户ID获取用户信息
     *
     * @param userId 用户ID
     * @return 用户对象
     */
    public SysUser getUserById(String userId) {
        return sysUserRepository.findById(userId).orElse(null);
    }

    /**
     * 获取用户信息，包括角色、权限和岗位
     * 用于登录后返回用户基本信息，不包含菜单
     *
     * @param userId 用户ID
     * @return 用户对象
     */
    public SysUser getUserInfo(String userId) {
        SysUser user = sysUserRepository.findById(userId).orElse(null);
        if (user != null) {
            // 获取用户角色
            user.setRoles(sysRoleService.getRolesByUserId(userId));
            // 获取用户权限列表（不包含菜单，只包含权限标识）
            user.setPermissions(sysMenuService.getPermissionsByUserId(userId));
            // 获取用户岗位
            user.setPosts(sysPostService.getPostsByUserId(userId));
            // 菜单数据通过单独的接口获取
            user.setMenus(new ArrayList<>());
        }
        return user;
    }

    /**
     * 保存用户信息
     * 包含用户基本信息、角色关联、岗位关联的保存
     *
     * @param user 用户对象
     * @return 保存后的用户对象
     */
    @Transactional(rollbackFor = Exception.class)
    public SysUser saveUser(SysUser user) {
        // 如果是新增用户，加密密码
        if (user.getId() == null || user.getId().isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            // 如果是更新用户，且密码为null或空，保持原密码不变
            SysUser existingUser = sysUserRepository.findById(user.getId()).orElse(null);
            if (existingUser != null && (user.getPassword() == null || user.getPassword().isEmpty())) {
                user.setPassword(existingUser.getPassword());
            } else if (user.getPassword() != null && !user.getPassword().isEmpty()) {
                // 如果提供了新密码，加密后保存
                user.setPassword(passwordEncoder.encode(user.getPassword()));
            }
        }
        
        // 保存用户基本信息
        SysUser savedUser = sysUserRepository.save(user);
        
        // 保存用户角色关联
        if (user.getRoles() != null) {
            // 提取角色ID列表
            List<String> roleIds = user.getRoles().stream()
                .map(BaseEntity::getId)
                .toList();
            // 使用角色服务来分配用户角色（会自动清空旧的关联）
            sysRoleService.assignUserRole(savedUser.getId(), roleIds);
        }
        
        // 保存用户岗位关联
        if (user.getPosts() != null) {
            // 提取岗位ID列表
            List<String> postIds = user.getPosts().stream()
                .map(BaseEntity::getId)
                .toList();
            // 使用岗位服务来分配用户岗位（会自动清空旧的关联）
            sysPostService.assignUserPost(savedUser.getId(), postIds);
        }
        
        return savedUser;
    }

    /**
     * 删除用户信息
     *
     * @param userId 用户ID
     */
    public void deleteUser(String userId) {
        sysUserRepository.deleteById(userId);
    }

    /**
     * 批量删除用户
     *
     * @param userIds 用户ID列表
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteUsers(List<String> userIds) {
        sysUserRepository.deleteAllById(userIds);
    }

    /**
     * 验证密码
     *
     * @param rawPassword 原始密码
     * @param encodedPassword 加密后的密码
     * @return 是否匹配
     */
    public boolean verifyPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    /**
     * 获取所有用户列表
     *
     * @return 用户列表
     */
    public List<SysUser> getAllUsers() {
        return sysUserRepository.findAll();
    }

    /**
     * 获取用户列表（分页）
     *
     * @param pageable 分页参数
     * @param userName 用户名搜索条件
     * @param nickName 昵称搜索条件
     * @param status 状态搜索条件
     * @param deptId 部门ID搜索条件
     * @return 分页用户列表
     */
    public Page<SysUser> getUsersPage(Pageable pageable, String userName, String nickName, String status, String deptId) {
        // 构建查询条件
        Specification<SysUser> spec = (root, query, cb) -> {
            ArrayList<Predicate> predicates = new ArrayList<>();
            
            // 用户名搜索
            if (userName != null && !userName.isEmpty()) {
                predicates.add(cb.like(root.get("userName"), "%" + userName + "%"));
            }
            
            // 昵称搜索
            if (nickName != null && !nickName.isEmpty()) {
                predicates.add(cb.like(root.get("nickName"), "%" + nickName + "%"));
            }
            
            // 状态搜索
            if (status != null && !status.isEmpty()) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            
            // 部门ID搜索
            if (deptId != null && !deptId.isEmpty()) {
                predicates.add(cb.equal(root.get("deptId"), deptId));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return sysUserRepository.findAll(spec, pageable);
    }

    /**
     * 更新用户登录信息
     *
     * @param userId 用户ID
     * @param loginIp 登录IP
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateLoginInfo(String userId, String loginIp) {
        SysUser user = sysUserRepository.findById(userId).orElse(null);
        if (user != null) {
            user.setLoginIp(loginIp);
            user.setLoginDate(LocalDateTime.now());
            sysUserRepository.save(user);
        }
    }

    /**
     * 根据角色ID获取用户列表（分页）
     *
     * @param roleId 角色ID
     * @param pageable 分页参数
     * @return 分页用户列表
     */
    public Page<SysUser> getUsersByRoleId(String roleId, Pageable pageable) {
        // 获取该角色下的所有用户角色关联
        List<SysUserRole> userRoles = sysUserRoleRepository.findByRoleId(roleId);
        
        // 提取用户ID列表
        List<String> userIds = userRoles.stream()
                .map(SysUserRole::getUserId)
                .collect(Collectors.toList());
        
        // 如果没有用户，返回空分页
        if (userIds.isEmpty()) {
            return Page.empty(pageable);
        }
        
        // 查询用户信息（分页）
        Page<SysUser> users = sysUserRepository.findByIdIn(userIds, pageable);
        
        return users;
    }

    /**
     * 移除用户的角色
     *
     * @param userId 用户ID
     * @param roleId 角色ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void removeUserRole(String userId, String roleId) {
        sysUserRoleRepository.deleteByUserIdAndRoleId(userId, roleId);
    }

    /**
     * 更新用户状态
     * 使用原生SQL更新，避免加载整个实体对象
     *
     * @param userId 用户ID
     * @param status 用户状态
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateUserStatus(String userId, String status) {
        sysUserRepository.updateStatusById(userId, status);
    }

}
