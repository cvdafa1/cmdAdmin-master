package com.cmdadmin.system.entity;

import com.cmdadmin.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

/**
 * 异常日志实体类
 * 记录系统异常信息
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
@Table(name = "sys_exception_log")
public class SysExceptionLog extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 异常类型
     */
    @Column(name = "exception_type", length = 255)
    private String exceptionType;

    /**
     * 异常消息
     */
    @Column(name = "exception_msg", columnDefinition = "text")
    private String exceptionMsg;

    /**
     * 异常堆栈
     */
    @Column(name = "exception_stack", columnDefinition = "text")
    private String exceptionStack;

    /**
     * 方法名称
     */
    @Column(name = "method", length = 255)
    private String method;

    /**
     * 请求URL
     */
    @Column(name = "request_url", length = 255)
    private String requestUrl;

    /**
     * 请求方式
     */
    @Column(name = "request_method", length = 10)
    private String requestMethod;

    /**
     * 操作地址
     */
    @Column(name = "oper_ip", length = 128)
    private String operIp;

    /**
     * 操作人员ID
     */
    @Column(name = "oper_id", length = 36)
    private String operId;

    /**
     * 操作人员名称
     */
    @Column(name = "oper_name", length = 100)
    private String operName;

    /**
     * 请求参数
     */
    @Column(name = "request_param", columnDefinition = "text")
    private String requestParam;

    /**
     * 用户代理
     */
    @Column(name = "user_agent", columnDefinition = "text")
    private String userAgent;

    /**
     * 异常时间
     */
    @Column(name = "exception_time")
    private java.time.LocalDateTime exceptionTime;

}
