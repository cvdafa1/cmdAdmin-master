package com.cmdadmin.system.controller;

import com.cmdadmin.common.annotation.OperLog;
import com.cmdadmin.common.constants.BusinessType;
import com.cmdadmin.common.response.Result;
import com.cmdadmin.system.entity.SysJobLog;
import com.cmdadmin.system.service.SysJobLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 定时任务日志控制器
 * 用于管理定时任务日志和查看服务器负载监控结果
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@RestController
@RequestMapping("/system/job/log")
public class SysJobLogController {

    @Autowired
    private SysJobLogService sysJobLogService;

    /**
     * 分页获取任务日志列表
     *
     * @param pageable 分页参数
     * @param jobName  任务名称
     * @param status   执行状态
     * @return 任务日志分页列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:job:log:query')")
    @OperLog(title = "任务日志管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<Page<SysJobLog>> getJobLogList(
            @PageableDefault(size = 10, sort = "createTime") Pageable pageable,
            @RequestParam(required = false) String jobName,
            @RequestParam(required = false) String status) {
        Page<SysJobLog> page = sysJobLogService.getJobLogList(pageable, jobName, status);
        return Result.success(page);
    }

    /**
     * 删除任务日志
     *
     * @param logId 日志ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{logId}")
    @PreAuthorize("hasAuthority('system:job:log:remove')")
    @OperLog(title = "任务日志管理", businessType = BusinessType.DELETE, businessTypeName = "删除", operatorType = "0")
    public Result<Void> deleteJobLog(@PathVariable String logId) {
        sysJobLogService.deleteJobLog(logId);
        return Result.success(null, "删除成功");
    }

    /**
     * 批量删除任务日志
     *
     * @param logIds 日志ID列表
     * @return 删除结果
     */
    @DeleteMapping("/batchDelete")
    @PreAuthorize("hasAuthority('system:job:log:remove')")
    @OperLog(title = "任务日志管理", businessType = BusinessType.DELETE, businessTypeName = "批量删除", operatorType = "0")
    public Result<Void> batchDeleteJobLogs(@RequestBody List<String> logIds) {
        sysJobLogService.deleteJobLogs(logIds);
        return Result.success(null, "批量删除成功");
    }

    /**
     * 清理过期日志
     *
     * @param days 保留天数
     * @return 清理结果
     */
    @PostMapping("/clean")
    @PreAuthorize("hasAuthority('system:job:log:clean')")
    @OperLog(title = "任务日志管理", businessType = BusinessType.DELETE, businessTypeName = "清理", operatorType = "0")
    public Result<Void> cleanExpiredLogs(@RequestParam int days) {
        sysJobLogService.cleanExpiredLogs(days);
        return Result.success(null, "清理成功");
    }

}
