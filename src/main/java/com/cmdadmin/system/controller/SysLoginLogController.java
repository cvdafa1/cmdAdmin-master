package com.cmdadmin.system.controller;

import com.cmdadmin.common.response.Result;
import com.cmdadmin.system.entity.SysLoginLog;
import com.cmdadmin.system.service.SysLoginLogService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 登录日志控制器
 * 实现登录日志相关的API接口
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@RestController
@RequestMapping("/system/log/login")
public class SysLoginLogController {

    @Autowired
    private SysLoginLogService sysLoginLogService;

    /**
     * 获取登录日志列表
     *
     * @param pageable 分页参数
     * @return 登录日志分页列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:log:login:list')")
    public Result<Page<SysLoginLog>> getLoginLogList(@PageableDefault(size = 10) Pageable pageable) {
        Page<SysLoginLog> loginLogs = sysLoginLogService.getLoginLogPage(pageable);
        return Result.success(loginLogs);
    }

    /**
     * 批量删除登录日志
     *
     * @param ids 登录日志ID列表
     * @return 删除结果
     */
    @DeleteMapping("/batchDelete")
    @PreAuthorize("hasAuthority('system:log:login:batchDelete')")
    public Result<Void> batchDeleteLoginLogs(@RequestBody List<String> ids) {
        sysLoginLogService.deleteLoginLogs(ids);
        return Result.success(null, "批量删除成功");
    }

}
