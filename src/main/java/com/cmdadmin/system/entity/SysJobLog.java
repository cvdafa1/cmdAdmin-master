package com.cmdadmin.system.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 定时任务日志实体
 * 用于记录定时任务的运行情况
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Entity
@Table(name = "sys_job_log")
@Getter
@Setter
public class SysJobLog {

    /**
     * 日志ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * 任务名称
     */
    @Column(name = "job_name", nullable = false)
    private String jobName;

    /**
     * 任务组
     */
    @Column(name = "job_group")
    private String jobGroup;

    /**
     * 任务参数
     */
    @Column(name = "job_params", columnDefinition = "text")
    private String jobParams;

    /**
     * 执行状态：0-成功，1-失败
     */
    @Column(name = "status", nullable = false, length = 1)
    private String status;

    /**
     * 执行结果
     */
    @Column(name = "result", columnDefinition = "text")
    private String result;

    /**
     * 执行开始时间
     */
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    /**
     * 执行结束时间
     */
    @Column(name = "end_time")
    private LocalDateTime endTime;

    /**
     * 执行时长（毫秒）
     */
    @Column(name = "execute_time")
    private Long executeTime;

    /**
     * 异常信息
     */
    @Column(name = "error_msg", columnDefinition = "text")
    private String errorMsg;

    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime;

}
