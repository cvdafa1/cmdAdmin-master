package com.cmdadmin.system.repository;

import com.cmdadmin.system.entity.SysOperLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

/**
 * 操作日志数据访问层
 * 提供操作日志相关的数据库操作
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
public interface SysOperLogRepository extends JpaRepository<SysOperLog, String> {

    /**
     * 分页查询所有操作日志，按时间倒序
     *
     * @param pageable 分页参数
     * @return 操作日志分页结果
     */
    Page<SysOperLog> findAllByOrderByOperTimeDesc(Pageable pageable);

    /**
     * 删除指定时间之前的操作日志
     * 用于日志清理
     *
     * @param operTime 操作时间
     */
    void deleteByOperTimeBefore(LocalDateTime operTime);

}
