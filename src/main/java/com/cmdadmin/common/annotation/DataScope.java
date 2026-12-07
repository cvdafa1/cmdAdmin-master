package com.cmdadmin.common.annotation;

import java.lang.annotation.*;

/**
 * 数据权限过滤注解
 * 用于方法级别，自动根据当前用户的角色数据范围过滤数据
 *
 * 使用示例：
 * <pre>
 * @DataScope(deptAlias = "d", userAlias = "u")
 * public List<Order> getOrderList() {
 *     // 方法内部通过 DataScopeContext 获取过滤条件
 *     return orderMapper.selectList(DataScopeContext.get());
 * }
 * </pre>
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataScope {

    /**
     * 部门表的别名
     * 如果为空，则使用 dept_id 字段名
     */
    String deptAlias() default "";

    /**
     * 部门字段名
     * 默认为 dept_id
     */
    String deptField() default "dept_id";

    /**
     * 用户表的别名
     * 如果为空，则使用 create_by 字段名
     */
    String userAlias() default "";

    /**
     * 用户字段名
     * 默认为 create_by
     */
    String userField() default "create_by";
}
