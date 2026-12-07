package com.cmdadmin.system.repository;

import com.cmdadmin.system.entity.SysDept;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 部门数据访问层
 * 提供部门相关的数据库操作
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
public interface SysDeptRepository extends JpaRepository<SysDept, String> {

    /**
     * 查询所有可用部门（状态正常且未删除）
     *
     * @return 部门列表
     */
    List<SysDept> findByDelFlagOrderByOrderNumAsc(String delFlag);

    /**
     * 根据父部门ID查询子部门列表
     *
     * @param parentId 父部门ID
     * @return 子部门列表
     */
    List<SysDept> findByParentIdOrderByOrderNumAsc(String parentId);

    /**
     * 根据部门名称查询部门
     *
     * @param deptName 部门名称
     * @return 部门对象
     */
    SysDept findByDeptName(String deptName);

}