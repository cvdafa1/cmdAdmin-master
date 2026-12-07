package com.cmdadmin.system.service.impl;

import com.cmdadmin.system.entity.SysJob;
import com.cmdadmin.system.repository.SysJobRepository;
import com.cmdadmin.system.service.SysJobService;
import jakarta.persistence.criteria.Predicate;
import org.quartz.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 定时任务服务实现类
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Service
public class SysJobServiceImpl implements SysJobService {

    @Autowired
    private SysJobRepository sysJobRepository;

    @Autowired
    private Scheduler scheduler;

    @Override
    public Page<SysJob> getJobList(String jobName, String jobGroup, String status, Pageable pageable) {
        Specification<SysJob> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            if (StringUtils.hasText(jobName)) {
                predicates.add(cb.like(root.get("jobName"), "%" + jobName + "%"));
            }
            if (StringUtils.hasText(jobGroup)) {
                predicates.add(cb.equal(root.get("jobGroup"), jobGroup));
            }
            if (StringUtils.hasText(status)) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        
        return sysJobRepository.findAll(spec, pageable);
    }

    @Override
    public SysJob getJobById(String id) {
        return sysJobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("任务不存在"));
    }

    @Override
    @Transactional
    public SysJob addJob(SysJob job) {
        // 检查任务名称是否唯一
        if (sysJobRepository.existsByJobNameAndJobGroup(job.getJobName(), job.getJobGroup())) {
            throw new RuntimeException("任务名称和组已存在");
        }
        
        SysJob savedJob = sysJobRepository.save(job);
        
        // 创建Quartz任务
        try {
            createQuartzJob(savedJob);
        } catch (Exception e) {
            throw new RuntimeException("创建定时任务失败: " + e.getMessage());
        }
        
        return savedJob;
    }

    @Override
    @Transactional
    public SysJob updateJob(SysJob job) {
        SysJob existingJob = getJobById(job.getId());
        
        // 如果任务名称或组改变了，需要检查唯一性
        if (!existingJob.getJobName().equals(job.getJobName()) || 
            !existingJob.getJobGroup().equals(job.getJobGroup())) {
            if (sysJobRepository.existsByJobNameAndJobGroup(job.getJobName(), job.getJobGroup())) {
                throw new RuntimeException("任务名称和组已存在");
            }
        }
        
        // 先删除旧的Quartz任务
        try {
            deleteQuartzJob(existingJob);
        } catch (Exception e) {
            // 忽略删除失败的错误
        }
        
        SysJob updatedJob = sysJobRepository.save(job);
        
        // 创建新的Quartz任务
        try {
            createQuartzJob(updatedJob);
        } catch (Exception e) {
            throw new RuntimeException("更新定时任务失败: " + e.getMessage());
        }
        
        return updatedJob;
    }

    @Override
    @Transactional
    public void deleteJob(String id) {
        SysJob job = getJobById(id);
        
        // 删除Quartz任务
        try {
            deleteQuartzJob(job);
        } catch (Exception e) {
            // 忽略删除失败的错误
        }
        
        sysJobRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteJobs(List<String> ids) {
        for (String id : ids) {
            deleteJob(id);
        }
    }

    @Override
    @Transactional
    public void pauseJob(String id) {
        SysJob job = getJobById(id);
        job.setStatus("1");
        sysJobRepository.save(job);
        
        try {
            scheduler.pauseJob(JobKey.jobKey(job.getJobName(), job.getJobGroup()));
        } catch (SchedulerException e) {
            throw new RuntimeException("暂停任务失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void resumeJob(String id) {
        SysJob job = getJobById(id);
        job.setStatus("0");
        sysJobRepository.save(job);
        
        try {
            scheduler.resumeJob(JobKey.jobKey(job.getJobName(), job.getJobGroup()));
        } catch (SchedulerException e) {
            throw new RuntimeException("恢复任务失败: " + e.getMessage());
        }
    }

    @Override
    public void runJob(String id) {
        SysJob job = getJobById(id);
        
        try {
            scheduler.triggerJob(JobKey.jobKey(job.getJobName(), job.getJobGroup()));
        } catch (SchedulerException e) {
            throw new RuntimeException("执行任务失败: " + e.getMessage());
        }
    }

    @Override
    public boolean checkJobNameUnique(String jobName, String jobGroup) {
        return !sysJobRepository.existsByJobNameAndJobGroup(jobName, jobGroup);
    }

    /**
     * 创建Quartz定时任务
     */
    private void createQuartzJob(SysJob job) throws Exception {
        // 这里需要根据invokeTarget动态创建Job类
        // 简化处理，使用通用的Job类
        Class<? extends Job> jobClass = getJobClass(job.getInvokeTarget());
        
        JobDetail jobDetail = JobBuilder.newJob(jobClass)
                .withIdentity(job.getJobName(), job.getJobGroup())
                .withDescription(job.getRemark())
                .usingJobData("jobParams", job.getInvokeTarget())
                .storeDurably()
                .build();
        
        CronScheduleBuilder cronScheduleBuilder = CronScheduleBuilder.cronSchedule(job.getCronExpression());
        
        // 设置misfire策略
        if ("1".equals(job.getMisfirePolicy())) {
            cronScheduleBuilder.withMisfireHandlingInstructionFireAndProceed();
        } else if ("2".equals(job.getMisfirePolicy())) {
            cronScheduleBuilder.withMisfireHandlingInstructionIgnoreMisfires();
        } else {
            cronScheduleBuilder.withMisfireHandlingInstructionDoNothing();
        }
        
        CronTrigger trigger = TriggerBuilder.newTrigger()
                .forJob(jobDetail)
                .withIdentity(job.getJobName() + "Trigger", job.getJobGroup())
                .withSchedule(cronScheduleBuilder)
                .build();
        
        scheduler.scheduleJob(jobDetail, trigger);
        
        // 如果状态为暂停，则暂停任务
        if ("1".equals(job.getStatus())) {
            scheduler.pauseJob(JobKey.jobKey(job.getJobName(), job.getJobGroup()));
        }
    }

    /**
     * 删除Quartz定时任务
     */
    private void deleteQuartzJob(SysJob job) throws Exception {
        scheduler.deleteJob(JobKey.jobKey(job.getJobName(), job.getJobGroup()));
    }

    /**
     * 根据调用目标获取Job类
     * 根据invokeTarget动态加载对应的Job类
     */
    private Class<? extends Job> getJobClass(String invokeTarget) throws ClassNotFoundException {
        // 根据invokeTarget返回对应的Job类
        // 约定：invokeTarget是Job类的简单类名（首字母小写）
        String className = "com.cmdadmin.system.job." + capitalize(invokeTarget);
        return (Class<? extends Job>) Class.forName(className);
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

}
