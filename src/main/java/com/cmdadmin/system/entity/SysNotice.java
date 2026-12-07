package com.cmdadmin.system.entity;

import com.cmdadmin.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 通知公告实体类
 * 用于存储系统通知公告信息
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_notice")
public class SysNotice extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 公告标题
     */
    @Column(name = "notice_title", nullable = false, length = 200)
    private String noticeTitle;

    /**
     * 公告内容
     */
    @Column(name = "notice_content", nullable = false, columnDefinition = "TEXT")
    private String noticeContent;

    /**
     * 公告类型：0-通知，1-公告
     */
    @Column(name = "notice_type", length = 10)
    private String noticeType;

    /**
     * 状态：0-正常，1-停用
     */
    @Column(name = "status", length = 10)
    private String status;

    /**
     * 发布人
     */
    @Column(name = "publisher", length = 50)
    private String publisher;

    /**
     * 发布时间
     */
    @Column(name = "publish_time")
    private LocalDateTime publishTime;

    /**
     * 开始时间
     */
    @Column(name = "start_time")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @Column(name = "end_time")
    private LocalDateTime endTime;

    /**
     * 阅读量
     */
    @Column(name = "read_count")
    private Integer readCount;

}
