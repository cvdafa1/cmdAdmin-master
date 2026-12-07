package com.cmdadmin.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 基础实体类
 * 包含所有实体共有的字段
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Data
@MappedSuperclass
@EntityListeners(EntityAuditListener.class)
public abstract class BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(generator = "uuid2")
    @Column(name = "id", nullable = false, updatable = false, columnDefinition = "uuid")
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private String id;

    /**
     * 创建者
     */
    @Column(name = "create_by", length = 50,updatable = false)
    private String createBy;

    /**
     * 创建时间
     */
    @Column(name = "create_time",updatable = false)
    private LocalDateTime createTime;

    /**
     * 更新者
     */
    @Column(name = "update_by", length = 50)
    private String updateBy;

    /**
     * 更新时间
     */
    @Column(name = "update_time")
    private LocalDateTime updateTime;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

}