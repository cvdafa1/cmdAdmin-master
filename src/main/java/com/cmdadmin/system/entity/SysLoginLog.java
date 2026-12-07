package com.cmdadmin.system.entity;

import com.cmdadmin.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

/**
 * 登录日志实体类
 * 记录用户登录信息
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
@Table(name = "sys_login_log")
public class SysLoginLog extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @Column(name = "user_id", length = 36)
    private String userId;

    /**
     * 用户名
     */
    @Column(name = "user_name", length = 100)
    private String userName;

    /**
     * 登录IP
     */
    @Column(name = "login_ip", length = 128)
    private String loginIp;

    /**
     * 登录地点
     */
    @Column(name = "login_location", length = 255)
    private String loginLocation;

    /**
     * 浏览器类型
     */
    @Column(name = "browser", length = 100)
    private String browser;

    /**
     * 操作系统
     */
    @Column(name = "os", length = 100)
    private String os;

    /**
     * 登录状态：0-成功，1-失败
     */
    @Column(name = "status", nullable = false, length = 1)
    private String status;

    /**
     * 登录消息
     */
    @Column(name = "msg", length = 500)
    private String msg;

    /**
     * 登录时间
     */
    @Column(name = "login_time")
    private java.time.LocalDateTime loginTime;

}
