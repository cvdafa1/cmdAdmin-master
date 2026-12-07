package com.cmdadmin.common.config;

import com.cmdadmin.system.entity.SysJob;
import com.cmdadmin.system.repository.SysJobRepository;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 定时任务初始化器
 * 系统启动时从数据库加载定时任务到Quartz调度器
 *
 * 【功能说明】
 * 实现ApplicationRunner接口，在Spring Boot应用启动完成后自动执行
 * 从sys_job表中读取状态为0（正常）的任务，加载到Quartz调度器中
 *
 * 【执行时机】
 * - 在Spring上下文初始化完成后执行
 * - 在QuartzConfig配置完成之后执行
 * - 每次系统启动时自动执行
 *
 * 【任务加载流程】
 * 1. 查询数据库中状态为0的任务
 * 2. 遍历每个任务，调用createQuartzJob创建Quartz任务
 * 3. 如果任务已存在（如重启前未删除），先删除再重新创建
 * 4. 打印加载日志，方便排查问题
 *
 * 【注意事项】
 * - 只加载状态为0（正常）的任务，状态为1（暂停）的任务不加载
 * - 如果任务类不存在或加载失败，会打印错误日志但不会影响其他任务
 * - 任务使用RAMJobStore存储，重启后必须通过此初始化器重新加载
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Slf4j
@Component
public class JobInitializer implements ApplicationRunner {

    @Autowired
    private SysJobRepository sysJobRepository;

    @Autowired
    private Scheduler scheduler;

    /**
     * 系统启动时执行的初始化方法
     *
     * 【执行步骤】
     * 1. 查询所有状态正常的任务（status = 0）
     * 2. 遍历任务列表，逐个加载到Quartz
     * 3. 记录加载成功和失败的任务数量
     *
     * @param args 应用启动参数
     * @throws Exception 初始化异常
     */
    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.info("========================================");
        log.info("正在初始化定时任务...");
        log.info("========================================");

        // 查询所有状态正常的任务（status = 0表示正常，1表示暂停）
        List<SysJob> jobs = sysJobRepository.findByStatus("0");
        log.info("数据库中共有 {} 个正常状态的任务待加载", jobs.size());

        int successCount = 0;
        int failCount = 0;

        for (SysJob job : jobs) {
            try {
                createQuartzJob(job);
                log.info("✓ 任务已加载: {} [{}]", job.getJobName(), job.getJobGroup());
                log.info("  Cron表达式: {}", job.getCronExpression());
                log.info("  调用目标: {}", job.getInvokeTarget());
                successCount++;
            } catch (Exception e) {
                log.error("✗ 加载任务失败: {}, 错误: {}", job.getJobName(), e.getMessage());
                failCount++;
            }
        }

        log.info("========================================");
        log.info("定时任务初始化完成");
        log.info("成功: {} 个，失败: {} 个", successCount, failCount);
        log.info("========================================");
    }

    /**
     * 创建Quartz定时任务
     *
     * 【创建流程】
     * 1. 根据invokeTarget获取Job类
     * 2. 创建JobDetail（任务详情）
     * 3. 创建CronTrigger（触发器）
     * 4. 设置Misfire策略（错过触发后的处理策略）
     * 5. 如果任务已存在，先删除旧任务
     * 6. 调度任务到Quartz
     *
     * 【Misfire策略说明】
     * - 1: 立即触发执行（FireAndProceed）- 错过后立即执行一次
     * - 2: 忽略所有错过的触发（IgnoreMisfires）- 立即执行所有错过的
     * - 3: 不做任何处理（DoNothing）- 等待下一次正常触发
     *
     * @param job 数据库中的任务配置
     * @throws Exception 创建任务失败时抛出异常
     */
    private void createQuartzJob(SysJob job) throws Exception {
        // 根据invokeTarget获取Job类，约定：invokeTarget是Job类的简单类名（首字母小写）
        // 例如：invokeTarget = "serverLoadMonitorJob" -> 类名 = "ServerLoadMonitorJob"
        Class<? extends Job> jobClass = getJobClass(job.getInvokeTarget());

        // 创建JobDetail，存储任务的元数据
        JobDetail jobDetail = JobBuilder.newJob(jobClass)
                .withIdentity(job.getJobName(), job.getJobGroup()) // 任务的唯一标识
                .withDescription(job.getRemark()) // 任务描述
                .usingJobData("invokeTarget", job.getInvokeTarget()) // 传递调用目标到Job执行上下文
                .storeDurably() // 即使没有触发器也持久化存储
                .build();

        // 创建Cron表达式调度器
        CronScheduleBuilder cronScheduleBuilder = CronScheduleBuilder.cronSchedule(job.getCronExpression());

        // 根据misfirePolicy设置错过触发后的处理策略
        if ("1".equals(job.getMisfirePolicy())) {
            // 策略1：立即触发执行一次，然后恢复正常调度
            cronScheduleBuilder.withMisfireHandlingInstructionFireAndProceed();
        } else if ("2".equals(job.getMisfirePolicy())) {
            // 策略2：立即执行所有错过的触发，然后恢复正常调度
            cronScheduleBuilder.withMisfireHandlingInstructionIgnoreMisfires();
        } else {
            // 策略3（默认）：不做任何处理，等待下一次正常触发
            cronScheduleBuilder.withMisfireHandlingInstructionDoNothing();
        }

        // 创建CronTrigger触发器
        CronTrigger trigger = TriggerBuilder.newTrigger()
                .forJob(jobDetail) // 关联到JobDetail
                .withIdentity(job.getJobName() + "Trigger", job.getJobGroup()) // 触发器的唯一标识
                .withSchedule(cronScheduleBuilder) // 设置调度策略
                .build();

        // 如果任务已存在（如重启前未清理），先删除旧任务
        JobKey jobKey = JobKey.jobKey(job.getJobName(), job.getJobGroup());
        if (scheduler.checkExists(jobKey)) {
            scheduler.deleteJob(jobKey);
            log.info("  已删除旧任务: {}", job.getJobName());
        }

        // 将任务和触发器注册到Quartz调度器
        scheduler.scheduleJob(jobDetail, trigger);
    }

    /**
     * 根据调用目标获取Job类
     *
     * 【命名约定】
     * - invokeTarget使用小驼峰命名，如：serverLoadMonitorJob
     * - 对应的类名为大驼峰命名，如：ServerLoadMonitorJob
     * - 类必须位于 com.cmdadmin.system.job 包下
     *
     * 【示例映射】
     * - serverLoadMonitorJob -> com.cmdadmin.system.job.ServerLoadMonitorJob
     * - dbPoolMonitorJob -> com.cmdadmin.system.job.DbPoolMonitorJob
     * - cleanExpiredLogJob -> com.cmdadmin.system.job.CleanExpiredLogJob
     *
     * @param invokeTarget 调用目标（Job类的小驼峰名称）
     * @return Job类的Class对象
     * @throws ClassNotFoundException 如果类不存在则抛出异常
     */
    private Class<? extends Job> getJobClass(String invokeTarget) throws ClassNotFoundException {
        String className = "com.cmdadmin.system.job." + capitalize(invokeTarget);
        return (Class<? extends Job>) Class.forName(className);
    }

    /**
     * 将字符串首字母大写
     *
     * 【转换规则】
     * - serverLoadMonitorJob -> ServerLoadMonitorJob
     * - dbPoolMonitorJob -> DbPoolMonitorJob
     *
     * @param str 小驼峰命名的字符串
     * @return 大驼峰命名的字符串
     */
    private String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

}
