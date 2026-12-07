package com.cmdadmin.system.controller;

import com.cmdadmin.common.annotation.OperLog;
import com.cmdadmin.common.constants.BusinessType;
import com.cmdadmin.common.response.Result;
import com.cmdadmin.system.entity.SysDictItem;
import com.cmdadmin.system.service.SysDictItemService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 字典项控制器
 * 实现字典项相关的API接口
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@RestController
@RequestMapping("/system/dict/item")
public class SysDictItemController {

    @Autowired
    private SysDictItemService sysDictItemService;

    /**
     * 根据字典类型ID获取字典项列表
     *
     * @param dictTypeId 字典类型ID
     * @return 字典项列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:dict:item:list')")
    @OperLog(title = "字典项管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<List<SysDictItem>> getDictItemList(@RequestParam String dictTypeId) {
        List<SysDictItem> dictItems = sysDictItemService.getDictItemsByDictTypeId(dictTypeId);
        return Result.success(dictItems);
    }

    /**
     * 根据字典类型编码获取字典项列表
     * 用于前端直接根据字典类型编码获取字典项
     *
     * @param dictType 字典类型编码
     * @return 字典项列表
     */
    @GetMapping("/listByType")
    @OperLog(title = "字典项管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<List<SysDictItem>> getDictItemListByDictType(@RequestParam String dictType) {
        List<SysDictItem> dictItems = sysDictItemService.getDictItemsByDictType(dictType);
        return Result.success(dictItems);
    }

    /**
     * 根据字典类型编码和状态获取字典项列表
     * 用于前端获取有效字典项
     *
     * @param dictType 字典类型编码
     * @param status 状态（0-正常，1-停用）
     * @return 字典项列表
     */
    @GetMapping("/listByTypeAndStatus")
    @OperLog(title = "字典项管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<List<SysDictItem>> getDictItemListByDictTypeAndStatus(@RequestParam String dictType, @RequestParam String status) {
        List<SysDictItem> dictItems = sysDictItemService.getDictItemsByDictTypeAndStatus(dictType, status);
        return Result.success(dictItems);
    }

    /**
     * 根据字典项ID获取字典项信息
     *
     * @param dictItemId 字典项ID
     * @return 字典项信息
     */
    @GetMapping("/info")
    @PreAuthorize("hasAuthority('system:dict:item:info')")
    @OperLog(title = "字典项管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<SysDictItem> getDictItemById(@RequestParam String dictItemId) {
        SysDictItem dictItem = sysDictItemService.getDictItemById(dictItemId);
        if (dictItem == null) {
            return Result.error("字典项不存在");
        }
        return Result.success(dictItem);
    }

    /**
     * 保存字典项信息
     *
     * @param dictItem 字典项对象
     * @return 保存结果
     */
    @PostMapping("/save")
    @PreAuthorize("hasAuthority('system:dict:item:save')")
    @OperLog(title = "字典项管理", businessType = BusinessType.INSERT, businessTypeName = "新增/修改", operatorType = "0")
    public Result<SysDictItem> saveDictItem(@RequestBody SysDictItem dictItem) {
        SysDictItem savedDictItem = sysDictItemService.saveDictItem(dictItem);
        return Result.success(savedDictItem, "保存成功");
    }

    /**
     * 删除字典项信息
     *
     * @param dictItemId 字典项ID
     * @return 删除结果
     */
    @DeleteMapping("/delete")
    @PreAuthorize("hasAuthority('system:dict:item:delete')")
    @OperLog(title = "字典项管理", businessType = BusinessType.DELETE, businessTypeName = "删除", operatorType = "0")
    public Result<Void> deleteDictItem(@RequestParam String dictItemId) {
        sysDictItemService.deleteDictItem(dictItemId);
        return Result.success(null, "删除成功");
    }

    /**
     * 批量删除字典项信息
     *
     * @param dictItemIds 字典项ID列表
     * @return 删除结果
     */
    @DeleteMapping("/batchDelete")
    @PreAuthorize("hasAuthority('system:dict:item:batchDelete')")
    @OperLog(title = "字典项管理", businessType = BusinessType.DELETE, businessTypeName = "删除", operatorType = "0")
    public Result<Void> batchDeleteDictItems(@RequestBody List<String> dictItemIds) {
        sysDictItemService.deleteDictItems(dictItemIds);
        return Result.success(null, "批量删除成功");
    }

    /**
     * 根据字典类型编码和字典值获取字典标签
     * 用于前端根据字典值获取字典标签
     *
     * @param dictType 字典类型编码
     * @param dictValue 字典值
     * @return 字典标签
     */
    @GetMapping("/getLabel")
    @OperLog(title = "字典项管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<String> getDictLabel(@RequestParam String dictType, @RequestParam String dictValue) {
        String dictLabel = sysDictItemService.getDictLabelByDictTypeAndDictValue(dictType, dictValue);
        return Result.success(dictLabel);
    }

    /**
     * 刷新字典项缓存
     *
     * @param dictType 字典类型编码
     * @return 刷新结果
     */
    @PostMapping("/refreshCache")
    @PreAuthorize("hasAuthority('system:dict:item:refresh')")
    @OperLog(title = "字典项管理", businessType = BusinessType.OTHER, businessTypeName = "刷新缓存", operatorType = "0")
    public Result<Void> refreshDictItemCache(@RequestParam String dictType) {
        sysDictItemService.refreshDictItemCache(dictType);
        return Result.success(null, "字典项缓存刷新成功");
    }
}
