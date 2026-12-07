package com.cmdadmin.system.service.impl;

import com.cmdadmin.system.entity.SysJobLog;
import com.cmdadmin.system.repository.SysJobLogRepository;
import com.cmdadmin.system.service.SysJobLogService;
import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 定时任务日志服务实现类
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Service
public class SysJobLogServiceImpl implements SysJobLogService {

    @Autowired
    private SysJobLogRepository sysJobLogRepository;

    @Override
    @Transactional
    public SysJobLog saveJobLog(SysJobLog jobLog) {
        return sysJobLogRepository.save(jobLog);
    }

    @Override
    public Page<SysJobLog> getJobLogList(Pageable pageable, String jobName, String status) {
        Specification<SysJobLog> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(jobName)) {
                predicates.add(cb.like(root.get("jobName"), "%" + jobName + "%"));
            }
            if (StringUtils.hasText(status)) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return sysJobLogRepository.findAll(spec, pageable);
    }

    @Override
    public Page<SysJobLog> getJobLogsByJobName(Pageable pageable, String jobName) {
        Specification<SysJobLog> spec = (root, query, cb) ->
                cb.equal(root.get("jobName"), jobName);
        return sysJobLogRepository.findAll(spec, pageable);
    }

    @Override
    public Page<SysJobLog> getJobLogsByStatus(Pageable pageable, String status) {
        Specification<SysJobLog> spec = (root, query, cb) ->
                cb.equal(root.get("status"), status);
        return sysJobLogRepository.findAll(spec, pageable);
    }

    @Override
    @Transactional
    public void deleteJobLog(String logId) {
        sysJobLogRepository.deleteById(logId);
    }

    @Override
    @Transactional
    public void deleteJobLogs(List<String> logIds) {
        sysJobLogRepository.deleteAllById(logIds);
    }

    @Override
    @Transactional
    public void cleanExpiredLogs(int days) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(days);
        // 这里可以使用@Query注解实现更高效的删除
        // 暂时使用findAll然后过滤删除
        List<SysJobLog> expiredLogs = sysJobLogRepository.findAll().stream()
                .filter(log -> log.getCreateTime().isBefore(cutoffDate))
                .toList();
        sysJobLogRepository.deleteAll(expiredLogs);
    }
}
