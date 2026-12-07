package com.cmdadmin.system.controller;

import com.cmdadmin.common.response.Result;
import com.cmdadmin.system.entity.SysExceptionLog;
import com.cmdadmin.system.service.SysExceptionLogService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 异常日志控制器
 * 实现异常日志相关的API接口
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@RestController
@RequestMapping("/system/log/exception")
public class SysExceptionLogController {

    @Autowired
    private SysExceptionLogService sysExceptionLogService;

    /**
     * 获取异常日志列表
     *
     * @param pageable 分页参数
     * @return 异常日志分页列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:log:exception:list')")
    public Result<Page<SysExceptionLog>> getExceptionLogList(@PageableDefault(size = 10) Pageable pageable) {
        Page<SysExceptionLog> exceptionLogs = sysExceptionLogService.getExceptionLogPage(pageable);
        return Result.success(exceptionLogs);
    }

    /**
     * 批量删除异常日志
     *
     * @param ids 异常日志ID列表
     * @return 删除结果
     */
    @DeleteMapping("/batchDelete")
    @PreAuthorize("hasAuthority('system:log:exception:batchDelete')")
    public Result<Void> batchDeleteExceptionLogs(@RequestBody List<String> ids) {
        sysExceptionLogService.deleteExceptionLogs(ids);
        return Result.success(null, "批量删除成功");
    }

}
