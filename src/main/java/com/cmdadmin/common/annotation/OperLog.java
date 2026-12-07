package com.cmdadmin.common.annotation;

import java.lang.annotation.*;

/**
 * 操作日志注解
 * 用于标记需要记录操作日志的方法
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperLog {

    /**
     * 操作模块
     *
     * @return 操作模块名称
     */
    String title() default "";

    /**
     * 业务类型：0-其他，1-新增，2-修改，3-删除，4-查询，5-导出，6-导入
     *
     * @return 业务类型
     */
    String businessType() default "0";

    /**
     * 业务类型名称
     *
     * @return 业务类型名称
     */
    String businessTypeName() default "其他";

    /**
     * 操作类别：0-后台用户，1-手机端用户
     *
     * @return 操作类别
     */
    String operatorType() default "0";

    /**
     * 是否保存请求参数
     *
     * @return 是否保存请求参数
     */
    boolean isSaveRequestData() default true;

    /**
     * 是否保存返回参数
     *
     * @return 是否保存返回参数
     */
    boolean isSaveResponseData() default true;

    /**
     * 异常消息
     *
     * @return 异常消息
     */
    String exceptionMsg() default "操作异常";

}
