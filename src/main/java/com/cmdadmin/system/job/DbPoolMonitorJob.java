package com.cmdadmin.system.job;

import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import org.quartz.JobExecutionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

/**
 * 数据库连接池监控任务
 * 每10分钟检查数据库连接池状态
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Component
public class DbPoolMonitorJob extends QuartzJobBase {

    @Autowired
    private DataSource dataSource;

    @Override
    protected String doExecute(JobExecutionContext context) throws Exception {
        StringBuilder result = new StringBuilder();

        if (dataSource instanceof HikariDataSource) {
            HikariDataSource hikariDataSource = (HikariDataSource) dataSource;
            HikariPoolMXBean poolMXBean = hikariDataSource.getHikariPoolMXBean();

            result.append("数据库连接池监控信息:\n");
            result.append("连接池名称: ").append(hikariDataSource.getPoolName()).append("\n");
            result.append("JDBC URL: ").append(hikariDataSource.getJdbcUrl()).append("\n");
            result.append("驱动类: ").append(hikariDataSource.getDriverClassName()).append("\n");
            result.append("\n连接池配置:\n");
            result.append("最大连接数: ").append(hikariDataSource.getMaximumPoolSize()).append("\n");
            result.append("最小空闲连接: ").append(hikariDataSource.getMinimumIdle()).append("\n");
            result.append("连接超时时间: ").append(hikariDataSource.getConnectionTimeout()).append("ms\n");
            result.append("空闲超时时间: ").append(hikariDataSource.getIdleTimeout()).append("ms\n");

            if (poolMXBean != null) {
                result.append("\n连接池状态:\n");
                result.append("活动连接数: ").append(poolMXBean.getActiveConnections()).append("\n");
                result.append("空闲连接数: ").append(poolMXBean.getIdleConnections()).append("\n");
                result.append("总连接数: ").append(poolMXBean.getTotalConnections()).append("\n");
                result.append("等待线程数: ").append(poolMXBean.getThreadsAwaitingConnection()).append("\n");
            }
        } else {
            result.append("当前数据源不是HikariCP连接池，无法获取详细监控信息\n");
            result.append("数据源类型: ").append(dataSource.getClass().getName()).append("\n");
        }

        return result.toString();
    }

}
