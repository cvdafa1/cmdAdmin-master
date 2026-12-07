package com.cmdadmin.system.controller;

import com.cmdadmin.common.response.Result;
import com.cmdadmin.system.entity.SysOperLog;
import com.cmdadmin.system.service.SysOperLogService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 操作日志控制器
 * 实现操作日志相关的API接口
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@RestController
@RequestMapping("/system/log/oper")
public class SysOperLogController {

    @Autowired
    private SysOperLogService sysOperLogService;

    /**
     * 获取操作日志列表
     *
     * @param pageable 分页参数
     * @return 操作日志分页列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:log:oper:list')")
    public Result<Page<SysOperLog>> getOperLogList(@PageableDefault(size = 10) Pageable pageable) {
        Page<SysOperLog> operLogs = sysOperLogService.getOperLogPage(pageable);
        return Result.success(operLogs);
    }

    /**
     * 批量删除操作日志
     *
     * @param ids 操作日志ID列表
     * @return 删除结果
     */
    @DeleteMapping("/batchDelete")
    @PreAuthorize("hasAuthority('system:log:oper:batchDelete')")
    public Result<Void> batchDeleteOperLogs(@RequestBody List<String> ids) {
        sysOperLogService.deleteOperLogs(ids);
        return Result.success(null, "批量删除成功");
    }

}
