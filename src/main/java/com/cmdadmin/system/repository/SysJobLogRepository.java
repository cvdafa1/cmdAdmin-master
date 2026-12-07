package com.cmdadmin.system.repository;

import com.cmdadmin.system.entity.SysJobLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * 定时任务日志数据访问接口
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
public interface SysJobLogRepository extends JpaRepository<SysJobLog, String>, JpaSpecificationExecutor<SysJobLog> {

}
