package com.cmdadmin.system.service;

import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Service;

import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import java.lang.management.RuntimeMXBean;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Map;

/**
 * 服务器监控服务
 * 用于获取服务器负载信息，包括CPU、内存、磁盘等
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Service
public class ServerMonitorService {

    /**
     * 获取服务器基本信息
     *
     * @return 服务器基本信息
     */
    public ServerInfo getServerInfo() {
        ServerInfo serverInfo = new ServerInfo();
        
        // 获取操作系统信息
        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
        serverInfo.setOsName(osBean.getName());
        serverInfo.setOsVersion(osBean.getVersion());
        serverInfo.setOsArch(osBean.getArch());
        serverInfo.setAvailableProcessors(osBean.getAvailableProcessors());
        
        // 获取JVM信息
        RuntimeMXBean runtimeBean = ManagementFactory.getRuntimeMXBean();
        serverInfo.setJvmName(runtimeBean.getVmName());
        serverInfo.setJvmVersion(runtimeBean.getVmVersion());
        serverInfo.setJvmVendor(runtimeBean.getVmVendor());
        serverInfo.setJvmStartTime(runtimeBean.getStartTime());
        serverInfo.setJvmUptime(runtimeBean.getUptime());
        
        return serverInfo;
    }

    /**
     * 获取服务器负载信息
     *
     * @return 服务器负载信息
     */
    public ServerLoad getServerLoad() {
        ServerLoad serverLoad = new ServerLoad();
        
        // 获取CPU负载
        serverLoad.setCpuLoad(getCpuLoad());
        
        // 获取内存负载
        serverLoad.setMemoryLoad(getMemoryLoad());
        
        // 获取磁盘负载
        serverLoad.setDiskLoad(getDiskLoad());
        
        return serverLoad;
    }

    /**
     * 获取CPU负载
     *
     * @return CPU负载信息
     */
    private CpuLoad getCpuLoad() {
        CpuLoad cpuLoad = new CpuLoad();
        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
        
        try {
            // 获取系统负载平均值
            if (osBean instanceof com.sun.management.OperatingSystemMXBean) {
                com.sun.management.OperatingSystemMXBean sunOsBean = (com.sun.management.OperatingSystemMXBean) osBean;
                cpuLoad.setSystemLoadAverage(sunOsBean.getSystemLoadAverage());
                cpuLoad.setProcessCpuLoad(sunOsBean.getProcessCpuLoad());
                cpuLoad.setSystemCpuLoad(sunOsBean.getSystemCpuLoad());
            }
        } catch (Exception e) {
            // 忽略异常
        }
        
        return cpuLoad;
    }

    /**
     * 获取内存负载
     *
     * @return 内存负载信息
     */
    private MemoryLoad getMemoryLoad() {
        MemoryLoad memoryLoad = new MemoryLoad();
        
        // 获取堆内存使用情况
        Runtime runtime = Runtime.getRuntime();
        memoryLoad.setTotalMemory(runtime.totalMemory());
        memoryLoad.setFreeMemory(runtime.freeMemory());
        memoryLoad.setUsedMemory(runtime.totalMemory() - runtime.freeMemory());
        memoryLoad.setMaxMemory(runtime.maxMemory());
        
        // 计算使用率
        double usedPercent = ((double) memoryLoad.getUsedMemory() / memoryLoad.getMaxMemory()) * 100;
        memoryLoad.setUsedPercent(usedPercent);
        
        return memoryLoad;
    }

    /**
     * 获取磁盘负载
     *
     * @return 磁盘负载信息
     */
    private DiskLoad getDiskLoad() {
        DiskLoad diskLoad = new DiskLoad();
        
        // 获取系统磁盘使用情况
        java.io.File[] roots = java.io.File.listRoots();
        long totalSpace = 0;
        long freeSpace = 0;
        
        for (java.io.File root : roots) {
            totalSpace += root.getTotalSpace();
            freeSpace += root.getFreeSpace();
        }
        
        long usedSpace = totalSpace - freeSpace;
        diskLoad.setTotalSpace(totalSpace);
        diskLoad.setFreeSpace(freeSpace);
        diskLoad.setUsedSpace(usedSpace);
        
        // 计算使用率
        double usedPercent = totalSpace > 0 ? ((double) usedSpace / totalSpace) * 100 : 0;
        diskLoad.setUsedPercent(usedPercent);
        
        return diskLoad;
    }

    /**
     * 服务器基本信息
     */
    @Setter
    @Getter
    public static class ServerInfo {
        private String osName;
        private String osVersion;
        private String osArch;
        private int availableProcessors;
        private String jvmName;
        private String jvmVersion;
        private String jvmVendor;
        private long jvmStartTime;
        private long jvmUptime;
    }

    /**
     * 服务器负载信息
     */
    @Setter
    @Getter
    public static class ServerLoad {
        private CpuLoad cpuLoad;
        private MemoryLoad memoryLoad;
        private DiskLoad diskLoad;
    }

    /**
     * CPU负载信息
     */
    @Setter
    @Getter
    public static class CpuLoad {
        private double systemLoadAverage;
        private double processCpuLoad;
        private double systemCpuLoad;
    }

    /**
     * 内存负载信息
     */
    @Setter
    @Getter
    public static class MemoryLoad {
        private long totalMemory;
        private long freeMemory;
        private long usedMemory;
        private long maxMemory;
        private double usedPercent;
    }

    /**
     * 磁盘负载信息
     */
    @Setter
    @Getter
    public static class DiskLoad {
        private long totalSpace;
        private long freeSpace;
        private long usedSpace;
        private double usedPercent;
    }
}
