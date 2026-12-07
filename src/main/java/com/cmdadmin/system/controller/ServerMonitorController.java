package com.cmdadmin.system.controller;

import com.cmdadmin.common.annotation.OperLog;
import com.cmdadmin.common.constants.BusinessType;
import com.cmdadmin.common.response.Result;
import com.cmdadmin.system.service.ServerMonitorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 服务器监控控制器
 * 用于暴露服务器负载监控的API接口
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@RestController
@RequestMapping("/system/monitor")
public class ServerMonitorController {

    @Autowired
    private ServerMonitorService serverMonitorService;

    /**
     * 获取服务器基本信息
     *
     * @return 服务器基本信息
     */
    @GetMapping("/info")
    @PreAuthorize("hasAuthority('system:monitor:info')")
    @OperLog(title = "服务器监控", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<ServerMonitorService.ServerInfo> getServerInfo() {
        ServerMonitorService.ServerInfo serverInfo = serverMonitorService.getServerInfo();
        return Result.success(serverInfo);
    }

    /**
     * 获取服务器负载信息
     *
     * @return 服务器负载信息
     */
    @GetMapping("/load")
    @PreAuthorize("hasAuthority('system:monitor:load')")
    @OperLog(title = "服务器监控", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<ServerMonitorService.ServerLoad> getServerLoad() {
        ServerMonitorService.ServerLoad serverLoad = serverMonitorService.getServerLoad();
        return Result.success(serverLoad);
    }

    /**
     * 获取服务器CPU负载信息
     *
     * @return CPU负载信息
     */
    @GetMapping("/load/cpu")
    @PreAuthorize("hasAuthority('system:monitor:load')")
    @OperLog(title = "服务器监控", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<ServerMonitorService.CpuLoad> getCpuLoad() {
        ServerMonitorService.ServerLoad serverLoad = serverMonitorService.getServerLoad();
        return Result.success(serverLoad.getCpuLoad());
    }

    /**
     * 获取服务器内存负载信息
     *
     * @return 内存负载信息
     */
    @GetMapping("/load/memory")
    @PreAuthorize("hasAuthority('system:monitor:load')")
    @OperLog(title = "服务器监控", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<ServerMonitorService.MemoryLoad> getMemoryLoad() {
        ServerMonitorService.ServerLoad serverLoad = serverMonitorService.getServerLoad();
        return Result.success(serverLoad.getMemoryLoad());
    }

    /**
     * 获取服务器磁盘负载信息
     *
     * @return 磁盘负载信息
     */
    @GetMapping("/load/disk")
    @PreAuthorize("hasAuthority('system:monitor:load')")
    @OperLog(title = "服务器监控", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<ServerMonitorService.DiskLoad> getDiskLoad() {
        ServerMonitorService.ServerLoad serverLoad = serverMonitorService.getServerLoad();
        return Result.success(serverLoad.getDiskLoad());
    }
}
