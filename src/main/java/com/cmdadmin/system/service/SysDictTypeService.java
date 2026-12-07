package com.cmdadmin.system.service;

import com.cmdadmin.system.entity.SysDictType;
import com.cmdadmin.system.repository.SysDictItemRepository;
import com.cmdadmin.system.repository.SysDictTypeRepository;
import com.cmdadmin.common.utils.RedisUtils;
import com.alibaba.fastjson2.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import jakarta.persistence.criteria.Predicate;

/**
 * 字典类型业务逻辑层
 * 实现字典类型相关的业务功能
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Service
public class SysDictTypeService {

    @Autowired
    private SysDictTypeRepository sysDictTypeRepository;

    @Autowired
    private SysDictItemRepository sysDictItemRepository;

    @Autowired
    private RedisUtils redisUtils;

    // 缓存键前缀
    private static final String DICT_TYPE_CACHE_PREFIX = "dict:type:";
    private static final String DICT_ITEM_CACHE_PREFIX = "dict:item:";
    private static final String DICT_ALL_TYPES_CACHE_KEY = "dict:all_types";

    /**
     * 获取所有字典类型列表
     *
     * @return 字典类型列表
     */
    public List<SysDictType> getAllDictTypes() {
        // 先从缓存获取
        try {
            String cachedData = (String) redisUtils.get(DICT_ALL_TYPES_CACHE_KEY);
            if (cachedData != null) {
                return JSON.parseArray(cachedData, SysDictType.class);
            }
        } catch (Exception e) {
            // 缓存读取失败，从数据库获取
            System.err.println("获取字典类型缓存失败: " + e.getMessage());
        }
        
        // 从数据库获取
        List<SysDictType> dictTypes = sysDictTypeRepository.findAll();
        
        // 存入缓存（永不过期）
        try {
            redisUtils.set(DICT_ALL_TYPES_CACHE_KEY, JSON.toJSONString(dictTypes));
        } catch (Exception e) {
            System.err.println("设置字典类型缓存失败: " + e.getMessage());
        }
        
        return dictTypes;
    }

    /**
     * 获取字典类型列表（分页）
     *
     * @param pageable 分页参数
     * @param dictName 字典名称搜索条件
     * @param dictType 字典编码搜索条件
     * @param status 状态搜索条件
     * @return 分页字典类型列表
     */
    public Page<SysDictType> getDictTypesPage(Pageable pageable, String dictName, String dictType, String status) {
        // 构建查询条件
        Specification<SysDictType> spec = (root, query, cb) -> {
            ArrayList<Predicate> predicates = new ArrayList<>();
            
            // 字典名称搜索
            if (dictName != null && !dictName.isEmpty()) {
                predicates.add(cb.like(root.get("dictName"), "%" + dictName + "%"));
            }
            
            // 字典编码搜索
            if (dictType != null && !dictType.isEmpty()) {
                predicates.add(cb.like(root.get("dictType"), "%" + dictType + "%"));
            }
            
            // 状态搜索
            if (status != null && !status.isEmpty()) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        
        return sysDictTypeRepository.findAll(spec, pageable);
    }

    /**
     * 根据字典类型ID获取字典类型信息
     *
     * @param dictTypeId 字典类型ID
     * @return 字典类型对象
     */
    public SysDictType getDictTypeById(String dictTypeId) {
        return sysDictTypeRepository.findById(dictTypeId).orElse(null);
    }

    /**
     * 根据字典类型编码获取字典类型信息
     *
     * @param dictType 字典类型编码
     * @return 字典类型对象
     */
    public SysDictType getDictTypeByType(String dictType) {
        return sysDictTypeRepository.findByDictType(dictType);
    }

    /**
     * 保存字典类型信息
     * 对于修改操作，只更新非null的字段
     *
     * @param dictType 字典类型对象
     * @return 保存后的字典类型对象
     */
    public SysDictType saveDictType(SysDictType dictType) {
        // 检查字典类型编码是否已存在
        if (dictType.getId() == null || dictType.getId().isEmpty()) {
            // 新增操作，检查编码唯一性
            if (sysDictTypeRepository.existsByDictType(dictType.getDictType())) {
                throw new IllegalArgumentException("字典类型编码已存在");
            }
            SysDictType savedDictType = sysDictTypeRepository.save(dictType);
            // 清除缓存
            clearDictCache();
            return savedDictType;
        } else {
            // 更新操作，检查编码唯一性（排除当前ID）
            if (sysDictTypeRepository.existsByDictTypeAndIdNot(dictType.getDictType(), dictType.getId())) {
                throw new IllegalArgumentException("字典类型编码已存在");
            }
            
            // 对于修改操作，只更新非null的字段
            SysDictType savedDictType = sysDictTypeRepository.findById(dictType.getId())
                .map(existingDictType -> {
                    // 使用 Optional 和方法引用来简化字段更新
                    Optional.ofNullable(dictType.getDictName())
                        .filter(name -> !name.isEmpty())
                        .ifPresent(existingDictType::setDictName);
                    
                    Optional.ofNullable(dictType.getDictType())
                        .filter(type -> !type.isEmpty())
                        .ifPresent(existingDictType::setDictType);
                    
                    Optional.ofNullable(dictType.getRemark())
                        .filter(remark -> !remark.isEmpty())
                        .ifPresent(existingDictType::setRemark);
                    
                    Optional.ofNullable(dictType.getStatus())
                        .filter(status -> !status.isEmpty())
                        .ifPresent(existingDictType::setStatus);
                    
                    return sysDictTypeRepository.save(existingDictType);
                })
                .orElseThrow(() -> new IllegalArgumentException("字典类型不存在"));
            
            // 清除缓存
            clearDictCache();
            return savedDictType;
        }
    }

    /**
     * 删除字典类型信息
     *
     * @param dictTypeId 字典类型ID
     */
    public void deleteDictType(String dictTypeId) {
        // 先删除关联的字典项
        sysDictItemRepository.deleteByDictTypeId(dictTypeId);
        // 再删除字典类型
        sysDictTypeRepository.deleteById(dictTypeId);
        // 清除缓存
        clearDictCache();
    }

    /**
     * 清除字典缓存
     */
    public void clearDictCache() {
        // 清除所有字典缓存
        redisUtils.delete(DICT_ALL_TYPES_CACHE_KEY);
        // 可以在这里添加清除所有字典项缓存的逻辑
        // 由于Redis没有批量删除前缀的API，实际项目中可能需要使用Redis的SCAN命令
    }

    /**
     * 刷新字典缓存
     */
    public void refreshDictCache() {
        // 清除旧缓存
        clearDictCache();
        // 加载所有字典类型到缓存
        getAllDictTypes();
    }

    /**
     * 检查字典类型编码是否存在
     *
     * @param dictType 字典类型编码
     * @return 是否存在
     */
    public boolean existsByDictType(String dictType) {
        return sysDictTypeRepository.existsByDictType(dictType);
    }

    /**
     * 检查字典类型编码是否存在（排除指定ID）
     *
     * @param dictType 字典类型编码
     * @param id 排除的ID
     * @return 是否存在
     */
    public boolean existsByDictTypeAndIdNot(String dictType, String id) {
        return sysDictTypeRepository.existsByDictTypeAndIdNot(dictType, id);
    }
}
