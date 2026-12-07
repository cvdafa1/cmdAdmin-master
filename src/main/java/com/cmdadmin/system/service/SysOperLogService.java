package com.cmdadmin.system.service;

import com.cmdadmin.system.entity.SysOperLog;
import com.cmdadmin.system.repository.SysOperLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 操作日志业务逻辑层
 * 实现操作日志相关的业务功能
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Service
public class SysOperLogService {

    @Autowired
    private SysOperLogRepository sysOperLogRepository;

    /**
     * 记录操作日志
     *
     * @param operLog 操作日志对象
     * @return 保存后的操作日志对象
     */
    public SysOperLog recordOperLog(SysOperLog operLog) {
        operLog.setOperTime(LocalDateTime.now());
        return sysOperLogRepository.save(operLog);
    }

    /**
     * 分页获取操作日志
     *
     * @param pageable 分页参数
     * @return 操作日志分页结果
     */
    public Page<SysOperLog> getOperLogPage(Pageable pageable) {
        return sysOperLogRepository.findAllByOrderByOperTimeDesc(pageable);
    }

    /**
     * 批量删除操作日志
     *
     * @param ids 操作日志ID列表
     */
    public void deleteOperLogs(List<String> ids) {
        sysOperLogRepository.deleteAllById(ids);
    }

    /**
     * 删除指定时间之前的操作日志
     * 用于日志清理
     *
     * @param beforeTime 指定时间
     */
    public void deleteOperLogsBeforeTime(LocalDateTime beforeTime) {
        sysOperLogRepository.deleteByOperTimeBefore(beforeTime);
    }

}
