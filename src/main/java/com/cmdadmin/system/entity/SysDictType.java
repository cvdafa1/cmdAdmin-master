package com.cmdadmin.system.entity;

import com.cmdadmin.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典类型实体类
 * 用于分类和管理字典项
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_dict_type")
public class SysDictType extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 字典类型编码
     * 唯一标识，用于系统中引用
     */
    @Column(name = "dict_type", nullable = false, length = 100, unique = true)
    private String dictType;

    /**
     * 字典类型名称
     */
    @Column(name = "dict_name", nullable = false, length = 100)
    private String dictName;

    /**
     * 状态：0-正常，1-停用
     */
    @Column(name = "status", nullable = false, length = 1)
    private String status;

    /**
     * 排序号
     */
    @Column(name = "sort_order")
    private Integer sortOrder;

}
