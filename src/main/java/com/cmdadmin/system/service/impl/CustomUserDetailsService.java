package com.cmdadmin.system.service.impl;

import com.cmdadmin.system.entity.SysUser;
import com.cmdadmin.system.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 自定义UserDetailsService实现
 * 用于从数据库中获取用户信息
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private SysUserService sysUserService;

    @Override
    public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {
        // 根据用户ID查询用户信息
        SysUser user = sysUserService.getUserInfo(userId);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + userId);
        }

        // 构建用户权限列表
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        // 从用户的角色和权限中构建权限列表
        if (user.getPermissions() != null && !user.getPermissions().isEmpty()) {
            user.getPermissions().forEach(permission -> {
                authorities.add(new SimpleGrantedAuthority(permission));
            });
        }

        // 构建并返回UserDetails对象
        return new User(user.getId(), user.getPassword(), authorities);
    }
}
