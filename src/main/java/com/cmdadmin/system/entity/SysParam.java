package com.cmdadmin.system.entity;

import com.cmdadmin.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 参数管理实体类
 * 用于存储系统动态配置参数
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_param")
public class SysParam extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 参数键
     */
    @Column(name = "param_key", nullable = false, length = 100, unique = true)
    private String paramKey;

    /**
     * 参数值
     */
    @Column(name = "param_value", nullable = false, length = 500)
    private String paramValue;

    /**
     * 参数名称
     */
    @Column(name = "param_name", nullable = false, length = 100)
    private String paramName;

    /**
     * 参数类型：0-系统参数，1-业务参数
     */
    @Column(name = "param_type", length = 10)
    private String paramType;

    /**
     * 参数描述
     */
    @Column(name = "description", length = 500)
    private String description;

    /**
     * 状态：0-启用，1-禁用
     */
    @Column(name = "status", length = 10)
    private String status;

    /**
     * 排序号
     */
    @Column(name = "sort_order")
    private Integer sortOrder;

}
