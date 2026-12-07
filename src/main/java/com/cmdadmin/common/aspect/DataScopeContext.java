package com.cmdadmin.common.aspect;

/**
 * 数据权限上下文
 * 使用 ThreadLocal 存储当前线程的数据权限 SQL 条件
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
public class DataScopeContext {

    /**
     * 存储数据权限 SQL 条件
     */
    private static final ThreadLocal<String> DATA_SCOPE_SQL = ThreadLocal.withInitial(() -> "");

    /**
     * 设置数据权限 SQL 条件
     */
    public static void setSql(String sql) {
        DATA_SCOPE_SQL.set(sql != null ? sql : "");
    }

    /**
     * 获取数据权限 SQL 条件
     */
    public static String getSql() {
        return DATA_SCOPE_SQL.get();
    }

    /**
     * 清除数据权限 SQL 条件
     */
    public static void clear() {
        DATA_SCOPE_SQL.remove();
    }
}
