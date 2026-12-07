package com.cmdadmin.system.entity;

import com.cmdadmin.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * 岗位实体类
 * 用于岗位管理
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_post")
public class SysPost extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 岗位名称
     */
    @Column(name = "post_name", nullable = false, length = 100)
    private String postName;

    /**
     * 岗位编码
     */
    @Column(name = "post_code", nullable = false, length = 100)
    private String postCode;

    /**
     * 显示顺序
     */
    @Column(name = "post_sort")
    private Integer postSort;

    /**
     * 岗位状态：0-正常，1-停用
     */
    @Column(name = "status", length = 10)
    private String status;

    /**
     * 删除标志：0-存在，2-删除
     */
    @Column(name = "del_flag", length = 1)
    private String delFlag;

    /**
     * 岗位用户关联列表
     */
    @Transient
    private List<SysUser> users = new ArrayList<>();

}
