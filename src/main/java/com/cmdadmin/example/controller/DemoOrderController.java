package com.cmdadmin.example.controller;

import com.cmdadmin.common.annotation.OperLog;
import com.cmdadmin.common.constants.BusinessType;
import com.cmdadmin.common.response.Result;
import com.cmdadmin.common.utils.SecurityUtils;
import com.cmdadmin.example.entity.DemoOrder;
import com.cmdadmin.example.service.DemoOrderService;
import com.cmdadmin.system.entity.SysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 示例订单控制器
 * 演示 @DataScope 注解的使用
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@RestController
@RequestMapping("/example/demo-order")
public class DemoOrderController {

    @Autowired
    private DemoOrderService demoOrderService;

    /**
     * 分页查询订单列表
     * 使用 @DataScope 注解自动处理数据权限
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('example:demo-order:list')")
    @OperLog(title = "数据权限示例", businessType = BusinessType.SELECT, businessTypeName = "查询订单列表")
    public Result<Page<DemoOrder>> list(
            @PageableDefault(size = 10, sort = "createTime") Pageable pageable,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String customerName) {

        SysUser user = SecurityUtils.getCurrentUserInfo();
        if (user == null) {
            return Result.error("用户未登录");
        }

        Page<DemoOrder> page = demoOrderService.findList(pageable, orderNo, customerName);
        return Result.success(page);
    }
}
