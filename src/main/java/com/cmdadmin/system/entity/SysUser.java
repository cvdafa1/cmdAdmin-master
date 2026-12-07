package com.cmdadmin.system.entity;

import com.cmdadmin.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户实体类
 * 系统核心实体，包含用户基本信息和权限关联
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "sys_user")
public class SysUser extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 部门ID
     */
    @Column(name = "dept_id", length = 36)
    private String deptId;

    /**
     * 用户名
     */
    @Column(name = "user_name", nullable = false, length = 50, unique = true)
    private String userName;

    /**
     * 昵称
     */
    @Column(name = "nick_name", nullable = false, length = 100)
    private String nickName;

    /**
     * 用户类型：00-系统用户
     */
    @Column(name = "user_type", length = 20)
    private String userType;

    /**
     * 邮箱
     */
    @Column(name = "email", length = 100)
    private String email;

    /**
     * 手机号码
     */
    @Column(name = "phonenumber", length = 11)
    private String phonenumber;

    /**
     * 用户性别：0-男，1-女，2-未知
     */
    @Column(name = "sex", length = 1)
    private String sex;

    /**
     * 头像路径
     */
    @Column(name = "avatar", length = 255)
    private String avatar;

    /**
     * 密码
     */
    @Column(name = "password", nullable = false, length = 255)
    private String password;

    /**
     * 帐号状态：0-正常，1-停用
     */
    @Column(name = "status", length = 10)
    private String status;

    /**
     * 删除标志：0-存在，2-删除
     */
    @Column(name = "del_flag", length = 1)
    private String delFlag;

    /**
     * 最后登录IP
     */
    @Column(name = "login_ip", length = 128)
    private String loginIp;

    /**
     * 最后登录时间
     */
    @Column(name = "login_date")
    private java.time.LocalDateTime loginDate;
    
    /**
     * 岗位ID
     * 用于前端传递岗位信息
     */
    @Transient
    private String postId;

    /**
     * 用户角色关联列表
     */
    @Transient
    private List<SysRole> roles = new ArrayList<>();

    /**
     * 用户拥有的菜单列表
     * 用于动态路由生成
     */
    @Transient
    private List<SysMenu> menus = new ArrayList<>();

    /**
     * 用户拥有的权限标识列表
     */
    @Transient
    private List<String> permissions = new ArrayList<>();

    /**
     * 用户岗位关联列表
     */
    @Transient
    private List<SysPost> posts = new ArrayList<>();

}