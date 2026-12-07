package com.cmdadmin.system.entity;

import com.cmdadmin.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典项实体类
 * 存储具体的字典数据
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_dict_item")
public class SysDictItem extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 字典类型ID
     */
    @Column(name = "dict_type_id", nullable = false, length = 36)
    private String dictTypeId;

    /**
     * 字典标签
     */
    @Column(name = "dict_label", nullable = false, length = 100)
    private String dictLabel;

    /**
     * 字典值
     */
    @Column(name = "dict_value", nullable = false, length = 100)
    private String dictValue;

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

    /**
     * 样式属性（其他样式扩展）
     */
    @Column(name = "css_class", length = 100)
    private String cssClass;

    /**
     * 是否默认：Y-是，N-否
     */
    @Column(name = "is_default", length = 1)
    private String isDefault;

}
