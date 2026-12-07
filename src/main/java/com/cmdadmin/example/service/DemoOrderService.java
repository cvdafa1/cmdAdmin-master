package com.cmdadmin.example.service;

import com.cmdadmin.common.annotation.DataScope;
import com.cmdadmin.example.entity.DemoOrder;
import com.cmdadmin.example.repository.DemoOrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

/**
 * 示例订单服务类
 * 演示 @DataScope 注解的使用
 *
 * 使用方式：
 * 1. 在Service方法上添加 @DataScope 注解
 * 2. 正常写JPA查询，数据权限自动生效！
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Service
public class DemoOrderService {

    @Autowired
    private DemoOrderRepository demoOrderRepository;

    /**
     * 分页查询订单列表
     * 使用 @DataScope 注解自动处理数据权限
     *
     * 只需添加 @DataScope 注解，数据权限自动生效！
     * 无需关心数据权限的具体实现，完全无感知！
     *
     * @param pageable     分页参数
     * @param orderNo      订单编号搜索
     * @param customerName 客户名称搜索
     * @return 分页订单列表
     */
    @DataScope(deptAlias = "o", deptField = "dept_id", userField = "create_by")
    public Page<DemoOrder> findList(Pageable pageable, String orderNo, String customerName) {
        // 正常写JPA查询逻辑
        Specification<DemoOrder> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 订单编号搜索
            if (orderNo != null && !orderNo.isEmpty()) {
                predicates.add(cb.like(root.get("orderNo"), "%" + orderNo + "%"));
            }

            // 客户名称搜索
            if (customerName != null && !customerName.isEmpty()) {
                predicates.add(cb.like(root.get("customerName"), "%" + customerName + "%"));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        // 调用标准的JPA方法，数据权限自动生效！
        // 因为 DataScopeRepositoryImpl 会自动添加数据权限条件
        return demoOrderRepository.findAll(spec, pageable);
    }
}
