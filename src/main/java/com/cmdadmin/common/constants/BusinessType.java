package com.cmdadmin.common.constants;

/**
 * 业务类型常量类
 * 用于统一管理操作日志的业务类型
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
public class BusinessType {

    /**
     * 其他
     */
    public static final String OTHER = "0";

    /**
     * 新增
     */
    public static final String INSERT = "1";

    /**
     * 修改
     */
    public static final String UPDATE = "2";

    /**
     * 删除
     */
    public static final String DELETE = "3";

    /**
     * 查询
     */
    public static final String SELECT = "4";

    /**
     * 导出
     */
    public static final String EXPORT = "5";

    /**
     * 导入
     */
    public static final String IMPORT = "6";

    /**
     * 新增/修改（综合操作）
     */
    public static final String INSERT_UPDATE = "1";
}
