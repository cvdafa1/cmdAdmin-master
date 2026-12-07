package com.cmdadmin.system.controller;

import com.cmdadmin.common.annotation.OperLog;
import com.cmdadmin.common.constants.BusinessType;
import com.cmdadmin.common.response.Result;
import com.cmdadmin.common.utils.RedisUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 缓存监控控制器
 * 提供缓存查询、删除、清空等操作
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@RestController
@RequestMapping("/system/cache")
public class SysCacheController {

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 获取缓存列表
     *
     * @param pattern 键模式，默认为 "*"
     * @return 缓存列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:cache:list')")
    @OperLog(title = "缓存监控", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<List<Map<String, Object>>> getCacheList(@RequestParam(defaultValue = "*") String pattern) {
        Set<String> keys = redisTemplate.keys(pattern);
        if (keys == null || keys.isEmpty()) {
            return Result.success(Collections.emptyList());
        }

        List<Map<String, Object>> cacheList = new ArrayList<>(keys.size());
        for (String key : keys) {
            if (key == null || key.isEmpty()) {
                continue;
            }
            cacheList.add(buildCacheInfo(key));
        }

        return Result.success(cacheList);
    }

    /**
     * 构建缓存信息
     *
     * @param key 缓存键
     * @return 缓存信息
     */
    private Map<String, Object> buildCacheInfo(String key) {
        Map<String, Object> cacheInfo = new HashMap<>(4);
        cacheInfo.put("key", key);

        try {
            Object value = redisUtils.get(key);
            cacheInfo.put("value", value);
            cacheInfo.put("type", getValueType(value));
        } catch (Exception e) {
            cacheInfo.put("value", "[无法反序列化]");
            cacheInfo.put("type", "未知(反序列化失败)");
        }

        cacheInfo.put("expire", redisUtils.getExpire(key, TimeUnit.SECONDS));
        return cacheInfo;
    }

    /**
     * 获取缓存详情
     *
     * @param key 缓存键
     * @return 缓存详情
     */
    @GetMapping("/info")
    @PreAuthorize("hasAuthority('system:cache:info')")
    @OperLog(title = "缓存监控", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<Map<String, Object>> getCacheInfo(@RequestParam String key) {
        if (!redisUtils.hasKey(key)) {
            return Result.error("缓存不存在");
        }
        return Result.success(buildCacheInfo(key));
    }

    /**
     * 删除缓存
     *
     * @param key 缓存键
     * @return 删除结果
     */
    @DeleteMapping("/delete")
    @PreAuthorize("hasAuthority('system:cache:delete')")
    @OperLog(title = "缓存监控", businessType = BusinessType.DELETE, businessTypeName = "删除", operatorType = "0")
    public Result<Void> deleteCache(@RequestParam String key) {
        if (!redisUtils.hasKey(key)) {
            return Result.error("缓存不存在");
        }

        redisUtils.delete(key);
        return Result.success(null, "删除成功");
    }

    /**
     * 批量删除缓存
     *
     * @param keys 缓存键列表
     * @return 删除结果
     */
    @DeleteMapping("/batchDelete")
    @PreAuthorize("hasAuthority('system:cache:batchDelete')")
    @OperLog(title = "缓存监控", businessType = BusinessType.DELETE, businessTypeName = "批量删除", operatorType = "0")
    public Result<Void> batchDeleteCache(@RequestBody List<String> keys) {
        if (keys == null || keys.isEmpty()) {
            return Result.error("请选择要删除的缓存");
        }

        for (String key : keys) {
            if (redisUtils.hasKey(key)) {
                redisUtils.delete(key);
            }
        }

        return Result.success(null, "删除成功");
    }

    /**
     * 清空所有缓存
     *
     * @return 清空结果
     */
    @DeleteMapping("/clear")
    @PreAuthorize("hasAuthority('system:cache:clear')")
    @OperLog(title = "缓存监控", businessType = BusinessType.DELETE, businessTypeName = "清空", operatorType = "0")
    public Result<Void> clearCache() {
        Set<String> keys = redisTemplate.keys("*");
        if (keys != null && !keys.isEmpty()) {
            for (String key : keys) {
                redisUtils.delete(key);
            }
        }

        return Result.success(null, "清空成功");
    }

    /**
     * 获取值的类型
     *
     * @param value 值
     * @return 类型
     */
    private String getValueType(Object value) {
        if (value == null) {
            return "null";
        }
        return value.getClass().getSimpleName();
    }

}
