package com.cmdadmin.system.repository;

import com.cmdadmin.system.entity.SysUserPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 用户岗位关联数据访问层
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Repository
public interface SysUserPostRepository extends JpaRepository<SysUserPost, String> {

    /**
     * 根据用户ID删除关联
     *
     * @param userId 用户ID
     */
    @Modifying
    @Query("DELETE FROM SysUserPost up WHERE up.userId = :userId")
    void deleteByUserId(@Param("userId") String userId);

    /**
     * 根据用户ID查询关联列表
     *
     * @param userId 用户ID
     * @return 关联列表
     */
    List<SysUserPost> findByUserId(String userId);
}
