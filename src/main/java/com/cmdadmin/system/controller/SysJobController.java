package com.cmdadmin.system.controller;

import com.cmdadmin.common.annotation.OperLog;
import com.cmdadmin.common.constants.BusinessType;
import com.cmdadmin.common.response.Result;
import com.cmdadmin.system.entity.SysJob;
import com.cmdadmin.system.service.SysJobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 定时任务管理控制器
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@RestController
@RequestMapping("/system/job")
public class SysJobController {

    @Autowired
    private SysJobService sysJobService;

    /**
     * 分页查询定时任务列表
     *
     * @param pageable 分页参数
     * @param jobName  任务名称
     * @param jobGroup 任务组
     * @param status   状态
     * @return 任务列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:job:list')")
    @OperLog(title = "定时任务管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<Page<SysJob>> getJobList(
            @PageableDefault(size = 10, sort = "createTime") Pageable pageable,
            @RequestParam(required = false) String jobName,
            @RequestParam(required = false) String jobGroup,
            @RequestParam(required = false) String status) {
        Page<SysJob> page = sysJobService.getJobList(jobName, jobGroup, status, pageable);
        return Result.success(page);
    }

    /**
     * 根据ID查询任务
     *
     * @param id 任务ID
     * @return 任务信息
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:job:query')")
    @OperLog(title = "定时任务管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<SysJob> getJobById(@PathVariable String id) {
        SysJob job = sysJobService.getJobById(id);
        return Result.success(job);
    }

    /**
     * 新增定时任务
     *
     * @param job 任务信息
     * @return 新增结果
     */
    @PostMapping("/add")
    @PreAuthorize("hasAuthority('system:job:add')")
    @OperLog(title = "定时任务管理", businessType = BusinessType.INSERT, businessTypeName = "新增", operatorType = "0")
    public Result<SysJob> addJob(@RequestBody SysJob job) {
        SysJob savedJob = sysJobService.addJob(job);
        return Result.success(savedJob, "新增成功");
    }

    /**
     * 修改定时任务
     *
     * @param job 任务信息
     * @return 修改结果
     */
    @PostMapping("/update")
    @PreAuthorize("hasAuthority('system:job:edit')")
    @OperLog(title = "定时任务管理", businessType = BusinessType.UPDATE, businessTypeName = "修改", operatorType = "0")
    public Result<SysJob> updateJob(@RequestBody SysJob job) {
        SysJob updatedJob = sysJobService.updateJob(job);
        return Result.success(updatedJob, "修改成功");
    }

    /**
     * 删除定时任务
     *
     * @param id 任务ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('system:job:remove')")
    @OperLog(title = "定时任务管理", businessType = BusinessType.DELETE, businessTypeName = "删除", operatorType = "0")
    public Result<Void> deleteJob(@PathVariable String id) {
        sysJobService.deleteJob(id);
        return Result.success(null, "删除成功");
    }

    /**
     * 暂停任务
     *
     * @param id 任务ID
     * @return 操作结果
     */
    @PostMapping("/pause/{id}")
    @PreAuthorize("hasAuthority('system:job:edit')")
    @OperLog(title = "定时任务管理", businessType = BusinessType.UPDATE, businessTypeName = "暂停任务", operatorType = "0")
    public Result<Void> pauseJob(@PathVariable String id) {
        sysJobService.pauseJob(id);
        return Result.success(null, "暂停成功");
    }

    /**
     * 恢复任务
     *
     * @param id 任务ID
     * @return 操作结果
     */
    @PostMapping("/resume/{id}")
    @PreAuthorize("hasAuthority('system:job:edit')")
    @OperLog(title = "定时任务管理", businessType = BusinessType.UPDATE, businessTypeName = "恢复任务", operatorType = "0")
    public Result<Void> resumeJob(@PathVariable String id) {
        sysJobService.resumeJob(id);
        return Result.success(null, "恢复成功");
    }

    /**
     * 立即执行一次任务
     *
     * @param id 任务ID
     * @return 操作结果
     */
    @PostMapping("/run/{id}")
    @PreAuthorize("hasAuthority('system:job:run')")
    @OperLog(title = "定时任务管理", businessType = BusinessType.OTHER, businessTypeName = "执行任务", operatorType = "0")
    public Result<Void> runJob(@PathVariable String id) {
        sysJobService.runJob(id);
        return Result.success(null, "执行成功");
    }

    /**
     * 检查任务名称是否唯一
     *
     * @param jobName  任务名称
     * @param jobGroup 任务组
     * @return 是否唯一
     */
    @GetMapping("/checkUnique")
    @PreAuthorize("hasAuthority('system:job:query')")
    public Result<Boolean> checkJobNameUnique(
            @RequestParam String jobName,
            @RequestParam String jobGroup) {
        boolean unique = sysJobService.checkJobNameUnique(jobName, jobGroup);
        return Result.success(unique);
    }

}
