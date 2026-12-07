package com.cmdadmin.system.service;

import com.cmdadmin.system.entity.SysExceptionLog;
import com.cmdadmin.system.repository.SysExceptionLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 异常日志业务逻辑层
 * 实现异常日志相关的业务功能
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Service
public class SysExceptionLogService {

    @Autowired
    private SysExceptionLogRepository sysExceptionLogRepository;

    /**
     * 记录异常日志
     *
     * @param exceptionLog 异常日志对象
     * @return 保存后的异常日志对象
     */
    public SysExceptionLog recordExceptionLog(SysExceptionLog exceptionLog) {
        exceptionLog.setExceptionTime(LocalDateTime.now());
        return sysExceptionLogRepository.save(exceptionLog);
    }

    /**
     * 分页获取异常日志
     *
     * @param pageable 分页参数
     * @return 异常日志分页结果
     */
    public Page<SysExceptionLog> getExceptionLogPage(Pageable pageable) {
        return sysExceptionLogRepository.findAllByOrderByExceptionTimeDesc(pageable);
    }

    /**
     * 批量删除异常日志
     *
     * @param ids 异常日志ID列表
     */
    public void deleteExceptionLogs(List<String> ids) {
        sysExceptionLogRepository.deleteAllById(ids);
    }

    /**
     * 删除指定时间之前的异常日志
     * 用于日志清理
     *
     * @param beforeTime 指定时间
     */
    public void deleteExceptionLogsBeforeTime(LocalDateTime beforeTime) {
        sysExceptionLogRepository.deleteByExceptionTimeBefore(beforeTime);
    }

}
