package com.cmdadmin.system.controller;

import com.cmdadmin.common.annotation.OperLog;
import com.cmdadmin.common.constants.BusinessType;
import com.cmdadmin.common.response.Result;
import com.cmdadmin.system.entity.SysDictType;
import com.cmdadmin.system.service.SysDictTypeService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 字典类型控制器
 * 实现字典类型相关的API接口
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@RestController
@RequestMapping("/system/dict/type")
public class SysDictTypeController {

    @Autowired
    private SysDictTypeService sysDictTypeService;

    /**
     * 获取字典类型列表（分页）
     *
     * @param pageable 分页参数
     * @param dictName 字典名称搜索条件
     * @param dictType 字典编码搜索条件
     * @param status 状态搜索条件
     * @return 分页字典类型列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:dict:type:list')")
    @OperLog(title = "字典类型管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<Page<SysDictType>> getDictTypesPage(
            @PageableDefault(size = 10, sort = "id") Pageable pageable,
            @RequestParam(value = "dictName", required = false) String dictName,
            @RequestParam(value = "dictType", required = false) String dictType,
            @RequestParam(value = "status", required = false) String status) {
        Page<SysDictType> dictTypes = sysDictTypeService.getDictTypesPage(pageable, dictName, dictType, status);
        return Result.success(dictTypes);
    }

    /**
     * 根据字典类型ID获取字典类型信息
     *
     * @param dictTypeId 字典类型ID
     * @return 字典类型信息
     */
    @GetMapping("/info")
    @PreAuthorize("hasAuthority('system:dict:type:info')")
    @OperLog(title = "字典类型管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<SysDictType> getDictTypeById(@RequestParam String dictTypeId) {
        SysDictType dictType = sysDictTypeService.getDictTypeById(dictTypeId);
        if (dictType == null) {
            return Result.error("字典类型不存在");
        }
        return Result.success(dictType);
    }

    /**
     * 保存字典类型信息
     *
     * @param dictType 字典类型对象
     * @return 保存结果
     */
    @PostMapping("/save")
    @PreAuthorize("hasAuthority('system:dict:type:save')")
    @OperLog(title = "字典类型管理", businessType = BusinessType.INSERT, businessTypeName = "新增/修改", operatorType = "0")
    public Result<SysDictType> saveDictType(@RequestBody SysDictType dictType) {
        try {
            SysDictType savedDictType = sysDictTypeService.saveDictType(dictType);
            return Result.success(savedDictType, "保存成功");
        } catch (IllegalArgumentException e) {
            return Result.error(400, e.getMessage());
        }
    }

    /**
     * 删除字典类型信息
     *
     * @param dictTypeId 字典类型ID
     * @return 删除结果
     */
    @DeleteMapping("/delete")
    @PreAuthorize("hasAuthority('system:dict:type:delete')")
    @OperLog(title = "字典类型管理", businessType = BusinessType.DELETE, businessTypeName = "删除", operatorType = "0")
    public Result<Void> deleteDictType(@RequestParam String dictTypeId) {
        sysDictTypeService.deleteDictType(dictTypeId);
        return Result.success(null, "删除成功");
    }

    /**
     * 检查字典类型编码是否存在
     *
     * @param dictType 字典类型编码
     * @param id 排除的ID（更新时使用）
     * @return 检查结果
     */
    @GetMapping("/check")
    @OperLog(title = "字典类型管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<Boolean> checkDictTypeUnique(@RequestParam String dictType, @RequestParam(required = false) String id) {
        boolean exists = id == null || id.isEmpty() ? 
                sysDictTypeService.existsByDictType(dictType) : 
                sysDictTypeService.existsByDictTypeAndIdNot(dictType, id);
        return Result.success(!exists, exists ? "字典类型编码已存在" : "字典类型编码可用");
    }

    /**
     * 刷新字典缓存
     *
     * @return 刷新结果
     */
    @PostMapping("/refreshCache")
    @PreAuthorize("hasAuthority('system:dict:type:refresh')")
    @OperLog(title = "字典类型管理", businessType = BusinessType.OTHER, businessTypeName = "刷新缓存", operatorType = "0")
    public Result<Void> refreshDictCache() {
        sysDictTypeService.refreshDictCache();
        return Result.success(null, "字典缓存刷新成功");
    }
}
