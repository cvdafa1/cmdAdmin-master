package com.cmdadmin.system.repository;

import com.cmdadmin.system.entity.SysParam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

/**
 * 参数管理数据访问层
 * 提供参数相关的数据库操作
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
public interface SysParamRepository extends JpaRepository<SysParam, String>, JpaSpecificationExecutor<SysParam> {

    /**
     * 根据参数键查询参数
     *
     * @param paramKey 参数键
     * @return 参数对象
     */
    SysParam findByParamKey(String paramKey);

    /**
     * 根据参数类型查询参数列表
     *
     * @param paramType 参数类型
     * @return 参数列表
     */
    List<SysParam> findByParamType(String paramType);

    /**
     * 根据状态查询参数列表
     *
     * @param status 状态
     * @return 参数列表
     */
    List<SysParam> findByStatus(String status);

    /**
     * 根据参数类型和状态查询参数列表
     *
     * @param paramType 参数类型
     * @param status 状态
     * @return 参数列表
     */
    List<SysParam> findByParamTypeAndStatus(String paramType, String status);

}
