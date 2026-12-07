package com.cmdadmin.system.service;

import com.cmdadmin.system.entity.SysDept;
import com.cmdadmin.system.repository.SysDeptRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;

/**
 * 部门业务逻辑层
 * 实现部门相关的业务功能
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Service
public class SysDeptService {

    @Autowired
    private SysDeptRepository sysDeptRepository;

    /**
     * 获取部门树
     *
     * @return 部门树
     */
    public List<SysDept> getDeptTree() {
        List<SysDept> depts = sysDeptRepository.findByDelFlagOrderByOrderNumAsc( "0");
        return buildDeptTree(depts);
    }

    /**
     * 构建部门树
     *
     * @param depts 部门列表
     * @return 部门树
     */
    public List<SysDept> buildDeptTree(List<SysDept> depts) {
        List<SysDept> deptTree = new ArrayList<>();
        for (SysDept dept : depts) {
            if (dept.getParentId() == null || dept.getParentId().isEmpty()) {
                // 根部门
                deptTree.add(dept);
            } else {
                // 查找父部门并添加到子部门列表
                findParentDept(dept, depts);
            }
        }
        return deptTree;
    }

    /**
     * 查找父部门并添加到子部门列表
     *
     * @param dept 当前部门
     * @param depts 部门列表
     */
    private void findParentDept(SysDept dept, List<SysDept> depts) {
        for (SysDept parentDept : depts) {
            if (dept.getParentId().equals(parentDept.getId())) {
                if (parentDept.getChildren() == null) {
                    parentDept.setChildren(new ArrayList<>());
                }
                parentDept.getChildren().add(dept);
                // 子部门按显示顺序排序
                parentDept.getChildren().sort(Comparator.comparingInt(SysDept::getOrderNum));
                break;
            }
        }
    }

    /**
     * 根据部门ID获取部门信息
     *
     * @param deptId 部门ID
     * @return 部门对象
     */
    public SysDept getDeptById(String deptId) {
        return sysDeptRepository.findById(deptId).orElse(null);
    }

    /**
     * 通用实体更新方法
     * 使用函数式编程和方法引用，结合 Optional 来实现更简洁的字段更新
     *
     * @param <T>        实体类型
     * @param existing   现有实体对象
     * @param updateData 更新数据对象
     * @param updaters   字段更新器列表
     * @return 更新后的实体对象
     */
    private <T> T updateEntity(T existing, T updateData, List<BiConsumer<T, T>> updaters) {
        updaters.forEach(updater -> updater.accept(existing, updateData));
        return existing;
    }

    /**
     * 保存部门信息
     * 使用函数式编程和方法引用，实现更简洁、更优雅的代码
     *
     * @param dept 部门对象
     * @return 保存后的部门对象
     */
    public SysDept saveDept(SysDept dept) {
        // 定义字段更新器列表
        List<BiConsumer<SysDept, SysDept>> updaters = new ArrayList<>();
        
        // 部门名称更新器
        updaters.add((existing, update) -> 
            Optional.ofNullable(update.getDeptName())
                .filter(name -> !name.isEmpty())
                .ifPresent(existing::setDeptName)
        );
        
        // 父部门ID更新器
        updaters.add((existing, update) -> 
            Optional.ofNullable(update.getParentId())
                .ifPresent(existing::setParentId)
        );
        
        // 负责人更新器
        updaters.add((existing, update) -> 
            Optional.ofNullable(update.getLeader())
                .filter(leader -> !leader.isEmpty())
                .ifPresent(existing::setLeader)
        );
        
        // 联系电话更新器
        updaters.add((existing, update) -> 
            Optional.ofNullable(update.getPhone())
                .filter(phone -> !phone.isEmpty())
                .ifPresent(existing::setPhone)
        );
        
        // 邮箱更新器
        updaters.add((existing, update) -> 
            Optional.ofNullable(update.getEmail())
                .filter(email -> !email.isEmpty())
                .ifPresent(existing::setEmail)
        );
        
        // 显示顺序更新器
        updaters.add((existing, update) -> 
            Optional.ofNullable(update.getOrderNum())
                .ifPresent(existing::setOrderNum)
        );
        
        // 状态更新器
        updaters.add((existing, update) -> 
            Optional.ofNullable(update.getStatus())
                .filter(status -> !status.isEmpty())
                .ifPresent(existing::setStatus)
        );
        
        // 对于修改操作，使用更新器列表来更新字段
        SysDept deptToSave = sysDeptRepository.findById(dept.getId())
            .map(existingDept -> updateEntity(existingDept, dept, updaters))
            .orElse(dept); // 对于新增操作，直接使用传入的对象
        
        // 保存部门对象
        return sysDeptRepository.save(deptToSave);
    }

    /**
     * 删除部门信息
     *
     * @param deptId 部门ID
     */
    public void deleteDept(String deptId) {
        sysDeptRepository.deleteById(deptId);
    }

    /**
     * 获取所有部门列表
     *
     * @return 部门列表
     */
    public List<SysDept> getAllDepts() {
        return sysDeptRepository.findByDelFlagOrderByOrderNumAsc( "0");
    }

    /**
     * 根据父部门ID获取子部门列表
     *
     * @param parentId 父部门ID
     * @return 子部门列表
     */
    public List<SysDept> getChildDeptsByParentId(String parentId) {
        return sysDeptRepository.findByParentIdOrderByOrderNumAsc(parentId);
    }

}