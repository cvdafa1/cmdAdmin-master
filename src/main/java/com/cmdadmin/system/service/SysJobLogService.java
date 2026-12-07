package com.cmdadmin.system.service;

import com.cmdadmin.system.entity.SysJobLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 定时任务日志服务接口
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
public interface SysJobLogService {

    /**
     * 保存任务日志
     *
     * @param jobLog 任务日志对象
     * @return 保存后的任务日志
     */
    SysJobLog saveJobLog(SysJobLog jobLog);

    /**
     * 分页获取任务日志列表
     *
     * @param pageable 分页参数
     * @param jobName  任务名称
     * @param status   执行状态
     * @return 任务日志分页列表
     */
    Page<SysJobLog> getJobLogList(Pageable pageable, String jobName, String status);

    /**
     * 根据任务名称获取日志
     *
     * @param pageable 分页参数
     * @param jobName  任务名称
     * @return 任务日志分页列表
     */
    Page<SysJobLog> getJobLogsByJobName(Pageable pageable, String jobName);

    /**
     * 根据执行状态获取日志
     *
     * @param pageable 分页参数
     * @param status   执行状态
     * @return 任务日志分页列表
     */
    Page<SysJobLog> getJobLogsByStatus(Pageable pageable, String status);

    /**
     * 删除任务日志
     *
     * @param logId 日志ID
     */
    void deleteJobLog(String logId);

    /**
     * 批量删除任务日志
     *
     * @param logIds 日志ID列表
     */
    void deleteJobLogs(List<String> logIds);

    /**
     * 清理过期日志
     *
     * @param days 保留天数
     */
    void cleanExpiredLogs(int days);
}
