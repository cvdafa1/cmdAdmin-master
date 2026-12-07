package com.cmdadmin.system.controller;

import com.cmdadmin.common.annotation.OperLog;
import com.cmdadmin.common.constants.BusinessType;
import com.cmdadmin.common.response.Result;
import com.cmdadmin.system.entity.SysParam;
import com.cmdadmin.system.service.SysParamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 参数管理控制器
 * 提供参数的CRUD操作
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@RestController
@RequestMapping("/system/param")
public class SysParamController {

    @Autowired
    private SysParamService sysParamService;

    /**
     * 获取参数列表
     *
     * @param paramName 参数名称
     * @param paramKey 参数键
     * @param status 状态
     * @param page 页码
     * @param size 每页大小
     * @return 参数列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:param:list')")
    @OperLog(title = "参数管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<Page<SysParam>> getParamList(
            @RequestParam(required = false) String paramName,
            @RequestParam(required = false) String paramKey,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<SysParam> paramsPage = sysParamService.getParamsPage(paramName, paramKey, status, pageable);
        return Result.success(paramsPage);
    }

    /**
     * 保存参数
     *
     * @param param 参数对象
     * @return 保存结果
     */
    @PostMapping("/save")
    @PreAuthorize("hasAuthority('system:param:save')")
    @OperLog(title = "参数管理", businessType = BusinessType.INSERT, businessTypeName = "新增/修改", operatorType = "0")
    public Result<SysParam> saveParam(@RequestBody SysParam param) {
        SysParam savedParam = sysParamService.saveParam(param);
        return Result.success(savedParam, "保存成功");
    }

    /**
     * 删除参数
     *
     * @param paramId 参数ID
     * @return 删除结果
     */
    @DeleteMapping("/delete")
    @PreAuthorize("hasAuthority('system:param:delete')")
    @OperLog(title = "参数管理", businessType = BusinessType.DELETE, businessTypeName = "删除", operatorType = "0")
    public Result<Void> deleteParam(@RequestParam String paramId) {
        sysParamService.deleteParam(paramId);
        return Result.success(null, "删除成功");
    }

    /**
     * 根据参数键获取参数值（公开接口，无需权限校验）
     * 支持Redis缓存，先查Redis，没有再查数据库
     *
     * @param paramKey 参数键
     * @return 参数值
     */
    @GetMapping("/value")
    public Result<String> getParamValue(@RequestParam String paramKey) {
        String value = sysParamService.getParamValue(paramKey);
        return Result.success(value);
    }

    /**
     * 批量获取参数值（公开接口，无需权限校验）
     * 支持Redis缓存
     *
     * @param paramKeys 参数键列表，逗号分隔
     * @return 参数键值对
     */
    @GetMapping("/values")
    public Result<java.util.Map<String, String>> getParamValues(@RequestParam String paramKeys) {
        List<String> keys = java.util.Arrays.asList(paramKeys.split(","));
        java.util.Map<String, String> values = sysParamService.getParamValues(keys);
        return Result.success(values);
    }

}
