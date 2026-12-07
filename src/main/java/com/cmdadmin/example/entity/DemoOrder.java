package com.cmdadmin.example.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 示例订单实体类
 * 演示数据权限的使用
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Entity
@Table(name = "example_sales_order")
// 定义数据权限过滤器
@FilterDef(name = "dataScopeCustom", parameters = @ParamDef(name = "deptIds", type = String.class))
@FilterDef(name = "dataScopeDept", parameters = @ParamDef(name = "deptId", type = String.class))
@FilterDef(name = "dataScopeSelf", parameters = @ParamDef(name = "userId", type = String.class))
// 应用数据权限过滤器
@Filter(name = "dataScopeCustom", condition = "dept_id IN (:deptIds)")
@Filter(name = "dataScopeDept", condition = "dept_id = :deptId")
@Filter(name = "dataScopeSelf", condition = "create_by = :userId")
public class DemoOrder {

    @Id
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "order_no", length = 50, unique = true)
    private String orderNo;

    @Column(name = "customer_name", length = 100)
    private String customerName;

    @Column(name = "amount", precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "dept_id", length = 36)
    private String deptId;

    @Column(name = "dept_name", length = 50)
    private String deptName;

    @Column(name = "create_by", length = 36)
    private String createBy;

    @Column(name = "create_by_name", length = 50)
    private String createByName;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "remark", length = 500)
    private String remark;

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getDeptId() {
        return deptId;
    }

    public void setDeptId(String deptId) {
        this.deptId = deptId;
    }

    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }

    public String getCreateBy() {
        return createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    public String getCreateByName() {
        return createByName;
    }

    public void setCreateByName(String createByName) {
        this.createByName = createByName;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
