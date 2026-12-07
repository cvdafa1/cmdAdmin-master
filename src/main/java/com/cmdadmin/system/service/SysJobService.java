package com.cmdadmin.system.service;

import com.cmdadmin.system.entity.SysJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 定时任务服务接口
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
public interface SysJobService {

    /**
     * 分页查询定时任务列表
     *
     * @param jobName   任务名称
     * @param jobGroup  任务组
     * @param status    状态
     * @param pageable  分页参数
     * @return 任务列表
     */
    Page<SysJob> getJobList(String jobName, String jobGroup, String status, Pageable pageable);

    /**
     * 根据ID查询任务
     *
     * @param id 任务ID
     * @return 任务信息
     */
    SysJob getJobById(String id);

    /**
     * 新增定时任务
     *
     * @param job 任务信息
     * @return 新增的任务
     */
    SysJob addJob(SysJob job);

    /**
     * 修改定时任务
     *
     * @param job 任务信息
     * @return 修改后的任务
     */
    SysJob updateJob(SysJob job);

    /**
     * 删除定时任务
     *
     * @param id 任务ID
     */
    void deleteJob(String id);

    /**
     * 批量删除定时任务
     *
     * @param ids 任务ID列表
     */
    void deleteJobs(List<String> ids);

    /**
     * 暂停任务
     *
     * @param id 任务ID
     */
    void pauseJob(String id);

    /**
     * 恢复任务
     *
     * @param id 任务ID
     */
    void resumeJob(String id);

    /**
     * 立即执行一次任务
     *
     * @param id 任务ID
     */
    void runJob(String id);

    /**
     * 检查任务名称是否唯一
     *
     * @param jobName  任务名称
     * @param jobGroup 任务组
     * @return 是否唯一
     */
    boolean checkJobNameUnique(String jobName, String jobGroup);

}
