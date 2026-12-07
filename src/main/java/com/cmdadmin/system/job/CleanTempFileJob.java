package com.cmdadmin.system.job;

import org.quartz.JobExecutionContext;
import org.springframework.stereotype.Component;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 清理临时文件任务
 * 每天凌晨4点清理系统临时文件
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Component
public class CleanTempFileJob extends QuartzJobBase {

    @Override
    protected String doExecute(JobExecutionContext context) throws Exception {
        StringBuilder result = new StringBuilder();

        result.append("开始清理系统临时文件...\n");
        result.append("清理时间: ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date())).append("\n\n");

        long totalDeletedSize = 0;
        int totalDeletedFiles = 0;
        int totalDeletedDirs = 0;

        // 1. 清理系统临时目录
        String tempDir = System.getProperty("java.io.tmpdir");
        result.append("1. 清理系统临时目录: ").append(tempDir).append("\n");
        CleanResult tempResult = cleanDirectory(new File(tempDir), 7); // 清理7天前的文件
        totalDeletedSize += tempResult.deletedSize;
        totalDeletedFiles += tempResult.deletedFiles;
        totalDeletedDirs += tempResult.deletedDirs;
        result.append("   删除文件: ").append(tempResult.deletedFiles).append(" 个\n");
        result.append("   删除目录: ").append(tempResult.deletedDirs).append(" 个\n");
        result.append("   释放空间: ").append(formatFileSize(tempResult.deletedSize)).append("\n\n");

        // 2. 清理应用临时目录
        String appTempDir = System.getProperty("user.dir") + File.separator + "temp";
        File appTempFile = new File(appTempDir);
        if (appTempFile.exists()) {
            result.append("2. 清理应用临时目录: ").append(appTempDir).append("\n");
            CleanResult appResult = cleanDirectory(appTempFile, 7);
            totalDeletedSize += appResult.deletedSize;
            totalDeletedFiles += appResult.deletedFiles;
            totalDeletedDirs += appResult.deletedDirs;
            result.append("   删除文件: ").append(appResult.deletedFiles).append(" 个\n");
            result.append("   删除目录: ").append(appResult.deletedDirs).append(" 个\n");
            result.append("   释放空间: ").append(formatFileSize(appResult.deletedSize)).append("\n\n");
        }

        // 3. 清理上传临时目录
        String uploadTempDir = System.getProperty("user.dir") + File.separator + "upload" + File.separator + "temp";
        File uploadTempFile = new File(uploadTempDir);
        if (uploadTempFile.exists()) {
            result.append("3. 清理上传临时目录: ").append(uploadTempDir).append("\n");
            CleanResult uploadResult = cleanDirectory(uploadTempFile, 1); // 清理1天前的文件
            totalDeletedSize += uploadResult.deletedSize;
            totalDeletedFiles += uploadResult.deletedFiles;
            totalDeletedDirs += uploadResult.deletedDirs;
            result.append("   删除文件: ").append(uploadResult.deletedFiles).append(" 个\n");
            result.append("   删除目录: ").append(uploadResult.deletedDirs).append(" 个\n");
            result.append("   释放空间: ").append(formatFileSize(uploadResult.deletedSize)).append("\n\n");
        }

        // 汇总
        result.append("========================================\n");
        result.append("清理完成汇总:\n");
        result.append("总删除文件: ").append(totalDeletedFiles).append(" 个\n");
        result.append("总删除目录: ").append(totalDeletedDirs).append(" 个\n");
        result.append("总释放空间: ").append(formatFileSize(totalDeletedSize)).append("\n");

        return result.toString();
    }

    private CleanResult cleanDirectory(File dir, int daysOld) {
        CleanResult result = new CleanResult();
        if (!dir.exists() || !dir.isDirectory()) {
            return result;
        }

        File[] files = dir.listFiles();
        if (files == null) {
            return result;
        }

        long cutoffTime = System.currentTimeMillis() - (daysOld * 24 * 60 * 60 * 1000L);

        for (File file : files) {
            if (file.isDirectory()) {
                // 递归清理子目录
                CleanResult subResult = cleanDirectory(file, daysOld);
                result.deletedSize += subResult.deletedSize;
                result.deletedFiles += subResult.deletedFiles;
                result.deletedDirs += subResult.deletedDirs;

                // 如果目录为空，删除目录
                if (file.list() == null || file.list().length == 0) {
                    if (file.lastModified() < cutoffTime) {
                        if (file.delete()) {
                            result.deletedDirs++;
                        }
                    }
                }
            } else {
                // 删除过期文件
                if (file.lastModified() < cutoffTime) {
                    long fileSize = file.length();
                    if (file.delete()) {
                        result.deletedFiles++;
                        result.deletedSize += fileSize;
                    }
                }
            }
        }

        return result;
    }

    private String formatFileSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", size / (1024.0 * 1024));
        } else {
            return String.format("%.2f GB", size / (1024.0 * 1024 * 1024));
        }
    }

    private static class CleanResult {
        long deletedSize = 0;
        int deletedFiles = 0;
        int deletedDirs = 0;
    }

}
