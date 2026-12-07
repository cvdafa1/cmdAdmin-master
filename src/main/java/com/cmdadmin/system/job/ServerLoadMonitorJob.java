package com.cmdadmin.system.job;

import org.quartz.JobExecutionContext;
import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import java.lang.management.RuntimeMXBean;
import java.text.DecimalFormat;

/**
 * 服务器负载监控任务
 * 每5分钟执行一次，监控CPU、内存、磁盘使用情况
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Component
public class ServerLoadMonitorJob extends QuartzJobBase {

    private static final DecimalFormat df = new DecimalFormat("#.##");

    @Override
    protected String doExecute(JobExecutionContext context) throws Exception {
        StringBuilder result = new StringBuilder();

        // 获取操作系统相关信息
        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
        RuntimeMXBean runtimeBean = ManagementFactory.getRuntimeMXBean();

        // 获取CPU信息
        result.append("CPU信息:\n");
        result.append("操作系统: ").append(osBean.getName()).append(" ").append(osBean.getVersion()).append("\n");
        result.append("架构: ").append(osBean.getArch()).append("\n");
        result.append("可用处理器数: ").append(osBean.getAvailableProcessors()).append("\n");

        // 获取内存信息
        result.append("\n内存信息:\n");
        Runtime runtime = Runtime.getRuntime();
        long maxMemory = runtime.maxMemory() / 1024 / 1024; // MB
        long totalMemory = runtime.totalMemory() / 1024 / 1024; // MB
        long freeMemory = runtime.freeMemory() / 1024 / 1024; // MB
        long usedMemory = totalMemory - freeMemory;

        result.append("最大内存: ").append(maxMemory).append(" MB\n");
        result.append("总内存: ").append(totalMemory).append(" MB\n");
        result.append("可用内存: ").append(freeMemory).append(" MB\n");
        result.append("已用内存: ").append(usedMemory).append(" MB\n");
        result.append("内存使用率: ").append(df.format((double) usedMemory / maxMemory * 100)).append("%\n");

        // 获取JVM信息
        result.append("\nJVM信息:\n");
        result.append("JVM名称: ").append(runtimeBean.getVmName()).append("\n");
        result.append("JVM版本: ").append(runtimeBean.getVmVersion()).append("\n");
        result.append("运行时间: ").append((System.currentTimeMillis() - runtimeBean.getStartTime()) / 1000 / 60).append(" 分钟\n");

        // 尝试获取系统负载
        try {
            com.sun.management.OperatingSystemMXBean sunOsBean = (com.sun.management.OperatingSystemMXBean) osBean;
            double systemLoadAverage = sunOsBean.getCpuLoad() * 100;
            result.append("\n系统负载:\n");
            result.append("CPU负载: ").append(df.format(systemLoadAverage)).append("%\n");
        } catch (Exception e) {
            result.append("\n系统负载:\n");
            result.append("CPU负载: 无法获取\n");
        }

        return result.toString();
    }

}
