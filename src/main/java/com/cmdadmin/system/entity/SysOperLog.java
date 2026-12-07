package com.cmdadmin.system.entity;

import com.cmdadmin.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 操作日志实体类
 * 记录用户操作信息
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_oper_log")
public class SysOperLog extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 操作模块
     */
    @Column(name = "title", nullable = false, length = 100)
    private String title;

    /**
     * 业务类型：0-其他，1-新增，2-修改，3-删除，4-查询，5-导出，6-导入
     */
    @Column(name = "business_type", nullable = false, length = 2)
    private String businessType;

    /**
     * 业务类型名称
     */
    @Column(name = "business_type_name", length = 50)
    private String businessTypeName;

    /**
     * 方法名称
     */
    @Column(name = "method", length = 255)
    private String method;

    /**
     * 请求方式
     */
    @Column(name = "request_method", length = 10)
    private String requestMethod;

    /**
     * 操作类别：0-后台用户，1-手机端用户
     */
    @Column(name = "operator_type", length = 1)
    private String operatorType;

    /**
     * 操作人员ID
     */
    @Column(name = "oper_id", length = 36)
    private String operId;

    /**
     * 操作人员名称
     */
    @Column(name = "oper_name", length = 100)
    private String operName;

    /**
     * 部门名称
     */
    @Column(name = "dept_name", length = 100)
    private String deptName;

    /**
     * 请求URL
     */
    @Column(name = "oper_url", length = 255)
    private String operUrl;

    /**
     * 操作地址
     */
    @Column(name = "oper_ip", length = 128)
    private String operIp;

    /**
     * 操作地点
     */
    @Column(name = "oper_location", length = 255)
    private String operLocation;

    /**
     * 请求参数
     */
    @Column(name = "oper_param", columnDefinition = "text")
    private String operParam;

    /**
     * 返回参数
     */
    @Column(name = "json_result", columnDefinition = "text")
    private String jsonResult;

    /**
     * 操作状态：0-正常，1-异常
     */
    @Column(name = "status", nullable = false, length = 1)
    private String status;

    /**
     * 错误消息
     */
    @Column(name = "error_msg", columnDefinition = "text")
    private String errorMsg;

    /**
     * 操作时间
     */
    @Column(name = "oper_time")
    private java.time.LocalDateTime operTime;

    /**
     * 消耗时间（毫秒）
     */
    @Column(name = "cost_time")
    private Long costTime;

}
