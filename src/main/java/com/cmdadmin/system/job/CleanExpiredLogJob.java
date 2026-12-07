package com.cmdadmin.system.job;

import com.cmdadmin.system.service.SysExceptionLogService;
import com.cmdadmin.system.service.SysLoginLogService;
import com.cmdadmin.system.service.SysOperLogService;
import org.quartz.JobExecutionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 清理过期日志任务
 * 每天凌晨3点清理30天前的系统日志
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Component
public class CleanExpiredLogJob extends QuartzJobBase {

    @Autowired
    private SysLoginLogService sysLoginLogService;

    @Autowired
    private SysOperLogService sysOperLogService;

    @Autowired
    private SysExceptionLogService sysExceptionLogService;

    @Override
    protected String doExecute(JobExecutionContext context) throws Exception {
        StringBuilder result = new StringBuilder();

        // 计算30天前的时间
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);

        result.append("开始清理30天前的过期日志...\n");
        result.append("清理时间阈值: ").append(thirtyDaysAgo).append("\n\n");

        try {
            // 清理登录日志
            sysLoginLogService.deleteLoginLogsBeforeTime(thirtyDaysAgo);
            result.append("✓ 登录日志清理完成\n");
        } catch (Exception e) {
            result.append("✗ 登录日志清理失败: ").append(e.getMessage()).append("\n");
        }

        try {
            // 清理操作日志
            sysOperLogService.deleteOperLogsBeforeTime(thirtyDaysAgo);
            result.append("✓ 操作日志清理完成\n");
        } catch (Exception e) {
            result.append("✗ 操作日志清理失败: ").append(e.getMessage()).append("\n");
        }

        try {
            // 清理异常日志
            sysExceptionLogService.deleteExceptionLogsBeforeTime(thirtyDaysAgo);
            result.append("✓ 异常日志清理完成\n");
        } catch (Exception e) {
            result.append("✗ 异常日志清理失败: ").append(e.getMessage()).append("\n");
        }

        result.append("\n过期日志清理任务执行完成");
        return result.toString();
    }

}
