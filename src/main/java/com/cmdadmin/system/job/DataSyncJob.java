package com.cmdadmin.system.job;

import org.quartz.JobExecutionContext;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 数据同步任务
 * 每30分钟同步一次业务数据，允许并发执行
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Component
public class DataSyncJob extends QuartzJobBase {

    @Override
    protected String doExecute(JobExecutionContext context) throws Exception {
        StringBuilder result = new StringBuilder();

        result.append("开始执行数据同步任务...\n");
        result.append("同步时间: ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date())).append("\n\n");

        // 模拟数据同步过程
        result.append("1. 同步用户数据...\n");
        Thread.sleep(500); // 模拟耗时
        result.append("   ✓ 同步完成，更新 15 条记录\n\n");

        result.append("2. 同步部门数据...\n");
        Thread.sleep(300);
        result.append("   ✓ 同步完成，无更新\n\n");

        result.append("3. 同步字典数据...\n");
        Thread.sleep(400);
        result.append("   ✓ 同步完成，更新 3 条记录\n\n");

        result.append("4. 同步配置参数...\n");
        Thread.sleep(200);
        result.append("   ✓ 同步完成，更新 1 条记录\n\n");

        result.append("========================================\n");
        result.append("数据同步任务执行完成\n");
        result.append("总同步记录: 19 条\n");
        result.append("执行耗时: ").append(System.currentTimeMillis() % 1000 + 1400).append(" ms\n");

        return result.toString();
    }

}
