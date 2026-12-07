package com.cmdadmin.system.service;

import com.cmdadmin.system.entity.SysParam;
import com.cmdadmin.system.repository.SysParamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 参数管理服务类
 * 实现参数相关的业务逻辑，支持Redis缓存
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Service
public class SysParamService {

    @Autowired
    private SysParamRepository sysParamRepository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String PARAM_CACHE_PREFIX = "sys:param:";
    private static final long CACHE_EXPIRE_DAYS = 7;

    /**
     * 获取缓存Key
     */
    private String getCacheKey(String paramKey) {
        return PARAM_CACHE_PREFIX + paramKey;
    }

    /**
     * 保存参数信息
     * 对于修改操作，只更新非null的字段，同时更新Redis缓存
     *
     * @param param 参数对象
     * @return 保存后的参数对象
     */
    public SysParam saveParam(SysParam param) {
        // 检查参数对象是否有ID
        if (param.getId() == null || param.getId().isEmpty()) {
            // 新增操作，直接保存
            SysParam savedParam = sysParamRepository.save(param);
            // 更新缓存
            updateCache(savedParam);
            return savedParam;
        } else {
            // 更新操作，只更新非null的字段
            return sysParamRepository.findById(param.getId())
                .map(existingParam -> {
                    Optional.ofNullable(param.getParamName())
                        .ifPresent(existingParam::setParamName);
                    
                    Optional.ofNullable(param.getParamKey())
                        .ifPresent(existingParam::setParamKey);
                    
                    Optional.ofNullable(param.getParamValue())
                        .ifPresent(existingParam::setParamValue);
                    
                    Optional.ofNullable(param.getStatus())
                        .ifPresent(existingParam::setStatus);
                    
                    Optional.ofNullable(param.getRemark())
                        .ifPresent(existingParam::setRemark);
                    
                    SysParam savedParam = sysParamRepository.save(existingParam);
                    // 更新缓存
                    updateCache(savedParam);
                    return savedParam;
                })
                .orElseThrow(() -> new IllegalArgumentException("参数不存在"));
        }
    }

    /**
     * 更新Redis缓存
     */
    private void updateCache(SysParam param) {
        if (param.getParamKey() != null && param.getParamValue() != null) {
            String cacheKey = getCacheKey(param.getParamKey());
            redisTemplate.opsForValue().set(cacheKey, param.getParamValue(), CACHE_EXPIRE_DAYS, TimeUnit.DAYS);
        }
    }

    /**
     * 删除缓存
     */
    private void deleteCache(String paramKey) {
        String cacheKey = getCacheKey(paramKey);
        redisTemplate.delete(cacheKey);
    }

    /**
     * 根据参数ID获取参数信息
     *
     * @param paramId 参数ID
     * @return 参数对象
     */
    public SysParam getParamById(String paramId) {
        return sysParamRepository.findById(paramId).orElse(null);
    }

    /**
     * 根据参数键获取参数信息
     *
     * @param paramKey 参数键
     * @return 参数对象
     */
    public SysParam getParamByKey(String paramKey) {
        return sysParamRepository.findByParamKey(paramKey);
    }

    /**
     * 根据参数键获取参数值（带缓存）
     * 先查Redis，没有再查数据库并写入Redis
     *
     * @param paramKey 参数键
     * @return 参数值
     */
    public String getParamValue(String paramKey) {
        // 1. 先查Redis
        String cacheKey = getCacheKey(paramKey);
        Object cachedValue = redisTemplate.opsForValue().get(cacheKey);
        if (cachedValue != null) {
            return cachedValue.toString();
        }

        // 2. Redis没有，查数据库
        SysParam param = sysParamRepository.findByParamKey(paramKey);
        if (param != null && param.getParamValue() != null) {
            // 3. 写入Redis缓存
            redisTemplate.opsForValue().set(cacheKey, param.getParamValue(), CACHE_EXPIRE_DAYS, TimeUnit.DAYS);
            return param.getParamValue();
        }

        return null;
    }

    /**
     * 批量获取参数值
     *
     * @param paramKeys 参数键列表
     * @return 参数键值对
     */
    public java.util.Map<String, String> getParamValues(List<String> paramKeys) {
        java.util.Map<String, String> result = new java.util.HashMap<>();
        for (String key : paramKeys) {
            result.put(key, getParamValue(key));
        }
        return result;
    }

    /**
     * 获取所有参数列表
     *
     * @return 参数列表
     */
    public List<SysParam> getAllParams() {
        return sysParamRepository.findAll();
    }

    /**
     * 根据参数类型获取参数列表
     *
     * @param paramType 参数类型
     * @return 参数列表
     */
    public List<SysParam> getParamsByType(String paramType) {
        return sysParamRepository.findByParamType(paramType);
    }

    /**
     * 获取启用的参数列表
     *
     * @return 参数列表
     */
    public List<SysParam> getEnabledParams() {
        return sysParamRepository.findByStatus("0");
    }

    /**
     * 删除参数
     *
     * @param paramId 参数ID
     */
    public void deleteParam(String paramId) {
        SysParam param = sysParamRepository.findById(paramId).orElse(null);
        if (param != null) {
            // 删除缓存
            deleteCache(param.getParamKey());
            sysParamRepository.deleteById(paramId);
        }
    }

    /**
     * 更新参数状态
     *
     * @param paramId 参数ID
     * @param status 状态
     */
    public void updateParamStatus(String paramId, String status) {
        SysParam param = sysParamRepository.findById(paramId).orElse(null);
        if (param != null) {
            param.setStatus(status);
            sysParamRepository.save(param);
            // 更新缓存
            updateCache(param);
        }
    }

    /**
     * 分页获取参数列表
     *
     * @param paramName 参数名称
     * @param paramKey 参数键
     * @param status 状态
     * @param pageable 分页参数
     * @return 分页参数列表
     */
    public Page<SysParam> getParamsPage(String paramName, String paramKey, String status, Pageable pageable) {
        Specification<SysParam> specification = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (paramName != null && !paramName.isEmpty()) {
                predicates.add(criteriaBuilder.like(root.get("paramName"), "%" + paramName + "%"));
            }

            if (paramKey != null && !paramKey.isEmpty()) {
                predicates.add(criteriaBuilder.like(root.get("paramKey"), "%" + paramKey + "%"));
            }

            if (status != null && !status.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        return sysParamRepository.findAll(specification, pageable);
    }

}
