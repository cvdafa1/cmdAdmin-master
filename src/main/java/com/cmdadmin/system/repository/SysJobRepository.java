package com.cmdadmin.system.repository;

import com.cmdadmin.system.entity.SysJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 定时任务数据访问层
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Repository
public interface SysJobRepository extends JpaRepository<SysJob, String>, JpaSpecificationExecutor<SysJob> {

    /**
     * 根据任务名称和任务组查询任务
     *
     * @param jobName  任务名称
     * @param jobGroup 任务组
     * @return 任务信息
     */
    Optional<SysJob> findByJobNameAndJobGroup(String jobName, String jobGroup);

    /**
     * 检查任务名称和组是否已存在
     *
     * @param jobName  任务名称
     * @param jobGroup 任务组
     * @return 是否存在
     */
    boolean existsByJobNameAndJobGroup(String jobName, String jobGroup);

    /**
     * 根据状态查询任务列表
     *
     * @param status 状态：0-正常，1-暂停
     * @return 任务列表
     */
    List<SysJob> findByStatus(String status);

}
