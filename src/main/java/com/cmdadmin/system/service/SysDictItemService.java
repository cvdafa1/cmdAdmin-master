package com.cmdadmin.system.service;

import com.cmdadmin.system.entity.SysDictItem;
import com.cmdadmin.system.repository.SysDictItemRepository;
import com.cmdadmin.common.utils.RedisUtils;
import com.alibaba.fastjson2.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 字典项业务逻辑层
 * 实现字典项相关的业务功能
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Service
public class SysDictItemService {

    @Autowired
    private SysDictItemRepository sysDictItemRepository;

    @Autowired
    private RedisUtils redisUtils;

    // 缓存键前缀
    private static final String DICT_ITEM_CACHE_PREFIX = "dict:item:";

    /**
     * 根据字典类型ID获取字典项列表
     *
     * @param dictTypeId 字典类型ID
     * @return 字典项列表
     */
    public List<SysDictItem> getDictItemsByDictTypeId(String dictTypeId) {
        return sysDictItemRepository.findByDictTypeIdOrderBySortOrderAsc(dictTypeId);
    }

    /**
     * 根据字典类型ID和状态获取字典项列表
     *
     * @param dictTypeId 字典类型ID
     * @param status 状态（0-正常，1-停用）
     * @return 字典项列表
     */
    public List<SysDictItem> getDictItemsByDictTypeIdAndStatus(String dictTypeId, String status) {
        return sysDictItemRepository.findByDictTypeIdAndStatusOrderBySortOrderAsc(dictTypeId, status);
    }

    /**
     * 根据字典类型编码获取字典项列表
     *
     * @param dictType 字典类型编码
     * @return 字典项列表
     */
    public List<SysDictItem> getDictItemsByDictType(String dictType) {
        // 缓存键
        String cacheKey = DICT_ITEM_CACHE_PREFIX + dictType;
        
        // 先从缓存获取
        try {
            String cachedData = (String) redisUtils.get(cacheKey);
            if (cachedData != null) {
                return JSON.parseArray(cachedData, SysDictItem.class);
            }
        } catch (Exception e) {
            // 缓存读取失败，从数据库获取
            System.err.println("获取字典项缓存失败: " + e.getMessage());
        }
        
        // 从数据库获取
        List<SysDictItem> dictItems = sysDictItemRepository.findByDictType(dictType);
        
        // 存入缓存（永不过期）
        try {
            redisUtils.set(cacheKey, JSON.toJSONString(dictItems));
        } catch (Exception e) {
            System.err.println("设置字典项缓存失败: " + e.getMessage());
        }
        
        return dictItems;
    }

    /**
     * 根据字典类型编码和状态获取字典项列表
     *
     * @param dictType 字典类型编码
     * @param status 状态（0-正常，1-停用）
     * @return 字典项列表
     */
    public List<SysDictItem> getDictItemsByDictTypeAndStatus(String dictType, String status) {
        return sysDictItemRepository.findByDictTypeAndStatus(dictType, status);
    }

    /**
     * 根据字典项ID获取字典项信息
     *
     * @param dictItemId 字典项ID
     * @return 字典项对象
     */
    public SysDictItem getDictItemById(String dictItemId) {
        return sysDictItemRepository.findById(dictItemId).orElse(null);
    }

    /**
     * 保存字典项信息
     *
     * @param dictItem 字典项对象
     * @return 保存后的字典项对象
     */
    public SysDictItem saveDictItem(SysDictItem dictItem) {
        SysDictItem savedDictItem = sysDictItemRepository.save(dictItem);
        // 由于SysDictItem没有dictType字段，这里不清除缓存
        // 实际项目中可以通过dictTypeId查询到对应的dictType，然后清除缓存
        return savedDictItem;
    }

    /**
     * 删除字典项信息
     *
     * @param dictItemId 字典项ID
     */
    public void deleteDictItem(String dictItemId) {
        sysDictItemRepository.deleteById(dictItemId);
        // 由于SysDictItem没有dictType字段，这里不清除缓存
        // 实际项目中可以通过dictTypeId查询到对应的dictType，然后清除缓存
    }

    /**
     * 批量删除字典项信息
     *
     * @param dictItemIds 字典项ID列表
     */
    public void deleteDictItems(List<String> dictItemIds) {
        // 这里简化处理，实际项目中可能需要获取所有字典项的dictType并清除对应缓存
        sysDictItemRepository.deleteAllById(dictItemIds);
        // 由于无法确定具体的字典类型，这里不清除缓存
        // 实际项目中可以考虑清除所有字典项缓存
    }

    /**
     * 清除字典项缓存
     *
     * @param dictType 字典类型编码
     */
    public void clearDictItemCache(String dictType) {
        redisUtils.delete(DICT_ITEM_CACHE_PREFIX + dictType);
    }

    /**
     * 刷新字典项缓存
     *
     * @param dictType 字典类型编码
     */
    public void refreshDictItemCache(String dictType) {
        // 清除旧缓存
        clearDictItemCache(dictType);
        // 加载新数据到缓存
        getDictItemsByDictType(dictType);
    }

    /**
     * 根据字典类型编码和字典值获取字典项
     *
     * @param dictType 字典类型编码
     * @param dictValue 字典值
     * @return 字典项对象
     */
    public SysDictItem getDictItemByDictTypeAndDictValue(String dictType, String dictValue) {
        return sysDictItemRepository.findByDictTypeAndDictValue(dictType, dictValue);
    }

    /**
     * 根据字典类型编码和字典值获取字典标签
     *
     * @param dictType 字典类型编码
     * @param dictValue 字典值
     * @return 字典标签
     */
    public String getDictLabelByDictTypeAndDictValue(String dictType, String dictValue) {
        SysDictItem dictItem = getDictItemByDictTypeAndDictValue(dictType, dictValue);
        return dictItem != null ? dictItem.getDictLabel() : dictValue;
    }
}
