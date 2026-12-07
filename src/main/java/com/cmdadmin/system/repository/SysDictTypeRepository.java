package com.cmdadmin.system.repository;

import com.cmdadmin.system.entity.SysDictType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * 字典类型数据访问层
 * 提供字典类型相关的数据库操作
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
public interface SysDictTypeRepository extends JpaRepository<SysDictType, String>, JpaSpecificationExecutor<SysDictType> {

    /**
     * 根据字典类型编码查询字典类型
     *
     * @param dictType 字典类型编码
     * @return 字典类型对象
     */
    SysDictType findByDictType(String dictType);

    /**
     * 检查字典类型编码是否存在
     *
     * @param dictType 字典类型编码
     * @return 是否存在
     */
    boolean existsByDictType(String dictType);

    /**
     * 检查字典类型编码是否存在（排除指定ID）
     * 用于更新时检查编码唯一性
     *
     * @param dictType 字典类型编码
     * @param id 排除的ID
     * @return 是否存在
     */
    boolean existsByDictTypeAndIdNot(String dictType, String id);

}
