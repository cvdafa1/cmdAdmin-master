package com.cmdadmin.example.repository;

import com.cmdadmin.example.entity.DemoOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 示例订单数据访问层
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Repository
public interface DemoOrderRepository extends JpaRepository<DemoOrder, String>, JpaSpecificationExecutor<DemoOrder> {

    /**
     * 根据部门ID查询订单
     */
    List<DemoOrder> findByDeptId(String deptId);

    /**
     * 根据部门ID列表查询订单（用于自定义数据权限）
     */
    List<DemoOrder> findByDeptIdIn(List<String> deptIds);

    /**
     * 根据创建人查询订单（用于仅本人数据权限）
     */
    List<DemoOrder> findByCreateBy(String createBy);
}
