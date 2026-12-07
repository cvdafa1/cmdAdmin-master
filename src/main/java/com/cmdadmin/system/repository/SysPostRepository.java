package com.cmdadmin.system.repository;

import com.cmdadmin.system.entity.SysPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 岗位数据访问层
 * 提供岗位相关的数据库操作
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
public interface SysPostRepository extends JpaRepository<SysPost, String>, JpaSpecificationExecutor<SysPost> {

    /**
     * 根据用户ID查询岗位列表
     *
     * @param userId 用户ID
     * @return 岗位列表
     */
    @Query(value = "SELECT p.* FROM sys_post p " +
            "INNER JOIN sys_user_post up ON p.id = up.post_id " +
            "WHERE up.user_id = :userId AND p.status = '0' AND p.del_flag = '0'", nativeQuery = true)
    List<SysPost> findPostsByUserId(@Param("userId") String userId);

    /**
     * 根据岗位名称查询岗位
     *
     * @param postName 岗位名称
     * @return 岗位对象
     */
    SysPost findByPostName(String postName);

    /**
     * 根据岗位编码查询岗位
     *
     * @param postCode 岗位编码
     * @return 岗位对象
     */
    SysPost findByPostCode(String postCode);

    /**
     * 查询所有可用岗位（状态正常且未删除）
     *
     * @return 岗位列表
     */
    List<SysPost> findByStatusAndDelFlag(String status, String delFlag);

    /**
     * 根据岗位ID更新状态
     * 使用原生SQL更新，避免加载整个实体对象
     *
     * @param postId 岗位ID
     * @param status 岗位状态
     */
    @Modifying
    @Query("UPDATE SysPost p SET p.status = :status WHERE p.id = :postId")
    void updateStatusById(@Param("postId") String postId, @Param("status") String status);

}
