package com.cmdadmin.system.job;

import com.cmdadmin.system.entity.SysJobLog;
import com.cmdadmin.system.service.SysJobLogService;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Quartz任务基类
 * 统一处理任务的执行和日志记录
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Component
@DisallowConcurrentExecution
public abstract class QuartzJobBase implements Job {

    @Autowired
    private SysJobLogService sysJobLogService;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        String jobName = context.getJobDetail().getKey().getName();
        String jobGroup = context.getJobDetail().getKey().getGroup();
        String jobParams = context.getMergedJobDataMap().getString("jobParams");

        SysJobLog jobLog = new SysJobLog();
        jobLog.setJobName(jobName);
        jobLog.setJobGroup(jobGroup);
        jobLog.setJobParams(jobParams);
        jobLog.setStartTime(LocalDateTime.now());

        try {
            // 执行具体任务
            String result = doExecute(context);
            jobLog.setStatus("0"); // 成功
            jobLog.setResult(result);
        } catch (Exception e) {
            jobLog.setStatus("1"); // 失败
            jobLog.setResult("任务执行失败");
            jobLog.setErrorMsg(e.getMessage());
            throw new JobExecutionException(e);
        } finally {
            jobLog.setEndTime(LocalDateTime.now());
            jobLog.setExecuteTime(java.time.Duration.between(jobLog.getStartTime(), jobLog.getEndTime()).toMillis());
            sysJobLogService.saveJobLog(jobLog);
        }
    }

    /**
     * 具体任务执行方法
     * 子类需要实现此方法
     *
     * @param context 任务执行上下文
     * @return 执行结果
     * @throws Exception 执行异常
     */
    protected abstract String doExecute(JobExecutionContext context) throws Exception;

}
