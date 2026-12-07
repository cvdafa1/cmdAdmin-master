package com.cmdadmin.system.repository;

import com.cmdadmin.system.entity.SysDictItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 字典项数据访问层
 * 提供字典项相关的数据库操作
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
public interface SysDictItemRepository extends JpaRepository<SysDictItem, String> {

    /**
     * 根据字典类型ID查询字典项列表
     * 用于获取指定字典类型的所有字典项
     *
     * @param dictTypeId 字典类型ID
     * @return 字典项列表
     */
    List<SysDictItem> findByDictTypeIdOrderBySortOrderAsc(String dictTypeId);

    /**
     * 根据字典类型ID和状态查询字典项列表
     * 用于获取指定字典类型的有效字典项
     *
     * @param dictTypeId 字典类型ID
     * @param status 状态（0-正常，1-停用）
     * @return 字典项列表
     */
    List<SysDictItem> findByDictTypeIdAndStatusOrderBySortOrderAsc(String dictTypeId, String status);

    /**
     * 根据字典类型ID删除字典项
     * 用于删除字典类型时级联删除关联的字典项
     *
     * @param dictTypeId 字典类型ID
     */
    void deleteByDictTypeId(String dictTypeId);

    /**
     * 根据字典类型编码和字典值查询字典项
     * 用于根据字典值获取字典标签
     *
     * @param dictType 字典类型编码
     * @param dictValue 字典值
     * @return 字典项对象
     */
    @Query("select di from SysDictItem di where di.dictTypeId in (select dt.id from SysDictType dt where dt.dictType = :dictType) and di.dictValue = :dictValue")
    SysDictItem findByDictTypeAndDictValue(@Param("dictType") String dictType, @Param("dictValue") String dictValue);

    /**
     * 根据字典类型编码查询字典项列表
     * 用于获取指定字典类型编码的所有字典项
     *
     * @param dictType 字典类型编码
     * @return 字典项列表
     */
    @Query("select di from SysDictItem di where di.dictTypeId in (select dt.id from SysDictType dt where dt.dictType = :dictType) order by di.sortOrder asc")
    List<SysDictItem> findByDictType(@Param("dictType") String dictType);

    /**
     * 根据字典类型编码和状态查询字典项列表
     * 用于获取指定字典类型编码的有效字典项
     *
     * @param dictType 字典类型编码
     * @param status 状态（0-正常，1-停用）
     * @return 字典项列表
     */
    @Query("select di from SysDictItem di where di.dictTypeId in (select dt.id from SysDictType dt where dt.dictType = :dictType) and di.status = :status order by di.sortOrder asc")
    List<SysDictItem> findByDictTypeAndStatus(@Param("dictType") String dictType, @Param("status") String status);

}
