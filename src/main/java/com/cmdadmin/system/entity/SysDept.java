package com.cmdadmin.system.entity;

import com.cmdadmin.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * 部门实体类
 * 用于组织架构管理
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_dept")
public class SysDept extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 父部门ID
     */
    @Column(name = "parent_id", length = 36)
    private String parentId;

    /**
     * 部门名称
     */
    @Column(name = "dept_name", nullable = false, length = 100)
    private String deptName;

    /**
     * 显示顺序
     */
    @Column(name = "order_num")
    private Integer orderNum;

    /**
     * 负责人
     */
    @Column(name = "leader", length = 50)
    private String leader;

    /**
     * 联系电话
     */
    @Column(name = "phone", length = 11)
    private String phone;

    /**
     * 邮箱
     */
    @Column(name = "email", length = 100)
    private String email;

    /**
     * 部门状态：0-正常，1-停用
     */
    @Column(name = "status", length = 10)
    private String status;

    /**
     * 删除标志：0-存在，2-删除
     */
    @Column(name = "del_flag", length = 1)
    private String delFlag;

    /**
     * 子部门列表
     * 用于构建部门树
     */
    @Transient
    private List<SysDept> children = new ArrayList<>();

}