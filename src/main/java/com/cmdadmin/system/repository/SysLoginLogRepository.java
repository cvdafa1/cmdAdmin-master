package com.cmdadmin.system.repository;

import com.cmdadmin.system.entity.SysLoginLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

/**
 * 登录日志数据访问层
 * 提供登录日志相关的数据库操作
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
public interface SysLoginLogRepository extends JpaRepository<SysLoginLog, String> {

    /**
     * 分页查询所有登录日志，按时间倒序
     *
     * @param pageable 分页参数
     * @return 登录日志分页结果
     */
    Page<SysLoginLog> findAllByOrderByLoginTimeDesc(Pageable pageable);

    /**
     * 删除指定时间之前的登录日志
     * 用于日志清理
     *
     * @param loginTime 登录时间
     */
    void deleteByLoginTimeBefore(LocalDateTime loginTime);

}
