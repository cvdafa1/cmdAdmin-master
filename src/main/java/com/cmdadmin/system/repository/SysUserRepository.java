package com.cmdadmin.system.repository;

import com.cmdadmin.system.entity.SysUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 用户数据访问层
 * 提供用户相关的数据库操作
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
public interface SysUserRepository extends JpaRepository<SysUser, String>, JpaSpecificationExecutor<SysUser> {

    /**
     * 根据用户名查询用户
     * 用于登录验证
     *
     * @param userName 用户名
     * @return 用户对象
     */
    SysUser findByUserName(String userName);

    /**
     * 根据用户ID列表查询用户（分页）
     *
     * @param userIds 用户ID列表
     * @param pageable 分页参数
     * @return 分页用户列表
     */
    Page<SysUser> findByIdIn(List<String> userIds, Pageable pageable);

    /**
     * 根据用户ID更新状态
     * 使用原生SQL更新，避免加载整个实体对象
     *
     * @param userId 用户ID
     * @param status 用户状态
     */
    @Modifying
    @Query("UPDATE SysUser u SET u.status = :status WHERE u.id = :userId")
    void updateStatusById(@Param("userId") String userId, @Param("status") String status);

}