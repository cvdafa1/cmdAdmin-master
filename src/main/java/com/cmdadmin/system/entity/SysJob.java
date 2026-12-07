package com.cmdadmin.system.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 定时任务调度实体
 * 用于管理定时任务的基本信息
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Entity
@Table(name = "sys_job")
@Getter
@Setter
public class SysJob {

    /**
     * 任务ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * 任务名称
     */
    @Column(name = "job_name", nullable = false, length = 100)
    private String jobName;

    /**
     * 任务组名
     */
    @Column(name = "job_group", nullable = false, length = 100)
    private String jobGroup = "DEFAULT";

    /**
     * 调用目标字符串
     */
    @Column(name = "invoke_target", nullable = false, length = 500)
    private String invokeTarget;

    /**
     * cron执行表达式
     */
    @Column(name = "cron_expression", nullable = false, length = 255)
    private String cronExpression;

    /**
     * 计划执行错误策略（1立即执行 2执行一次 3放弃执行）
     */
    @Column(name = "misfire_policy", length = 20)
    private String misfirePolicy = "3";

    /**
     * 是否并发执行（0允许 1禁止）
     */
    @Column(name = "concurrent", length = 1)
    private String concurrent = "1";

    /**
     * 状态（0正常 1暂停）
     */
    @Column(name = "status", length = 1)
    private String status = "0";

    /**
     * 备注信息
     */
    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 创建者
     */
    @Column(name = "create_by", length = 64)
    private String createBy;

    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime;

    /**
     * 更新者
     */
    @Column(name = "update_by", length = 64)
    private String updateBy;

    /**
     * 更新时间
     */
    @UpdateTimestamp
    @Column(name = "update_time")
    private LocalDateTime updateTime;

}
