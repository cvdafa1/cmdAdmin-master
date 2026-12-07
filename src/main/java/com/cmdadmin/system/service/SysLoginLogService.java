package com.cmdadmin.system.service;

import com.cmdadmin.system.entity.SysLoginLog;
import com.cmdadmin.system.repository.SysLoginLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 登录日志业务逻辑层
 * 实现登录日志相关的业务功能
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Service
public class SysLoginLogService {

    @Autowired
    private SysLoginLogRepository sysLoginLogRepository;

    /**
     * 记录登录日志
     *
     * @param loginLog 登录日志对象
     * @return 保存后的登录日志对象
     */
    public SysLoginLog recordLoginLog(SysLoginLog loginLog) {
        loginLog.setLoginTime(LocalDateTime.now());
        return sysLoginLogRepository.save(loginLog);
    }

    /**
     * 分页获取登录日志
     *
     * @param pageable 分页参数
     * @return 登录日志分页结果
     */
    public Page<SysLoginLog> getLoginLogPage(Pageable pageable) {
        return sysLoginLogRepository.findAllByOrderByLoginTimeDesc(pageable);
    }

    /**
     * 批量删除登录日志
     *
     * @param ids 登录日志ID列表
     */
    public void deleteLoginLogs(List<String> ids) {
        sysLoginLogRepository.deleteAllById(ids);
    }

    /**
     * 删除指定时间之前的登录日志
     * 用于日志清理
     *
     * @param beforeTime 指定时间
     */
    public void deleteLoginLogsBeforeTime(LocalDateTime beforeTime) {
        sysLoginLogRepository.deleteByLoginTimeBefore(beforeTime);
    }

}
