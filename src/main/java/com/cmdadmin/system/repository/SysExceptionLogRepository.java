package com.cmdadmin.system.repository;

import com.cmdadmin.system.entity.SysExceptionLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

/**
 * 异常日志数据访问层
 * 提供异常日志相关的数据库操作
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
public interface SysExceptionLogRepository extends JpaRepository<SysExceptionLog, String> {

    /**
     * 分页查询所有异常日志，按时间倒序
     *
     * @param pageable 分页参数
     * @return 异常日志分页结果
     */
    Page<SysExceptionLog> findAllByOrderByExceptionTimeDesc(Pageable pageable);

    /**
     * 删除指定时间之前的异常日志
     * 用于日志清理
     *
     * @param exceptionTime 异常时间
     */
    void deleteByExceptionTimeBefore(LocalDateTime exceptionTime);

}
